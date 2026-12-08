package com.kingpixel.ultrashop.presentation.gui.edit;

import ca.landonjw.gooeylibs2.api.UIManager;
import ca.landonjw.gooeylibs2.api.button.Button;
import ca.landonjw.gooeylibs2.api.button.ButtonAction;
import ca.landonjw.gooeylibs2.api.button.GooeyButton;
import ca.landonjw.gooeylibs2.api.button.linked.LinkType;
import ca.landonjw.gooeylibs2.api.button.linked.LinkedPageButton;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.Model.ItemModel;
import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.cobbleutils.util.AdventureTranslator;
import com.kingpixel.cobbleutils.util.PlayerUtils;
import com.kingpixel.cobbleutils.util.TypeMessage;
import com.kingpixel.ultrashop.ShopContext;
import com.kingpixel.ultrashop.UltraShop;
import com.kingpixel.ultrashop.domain.model.Product;
import com.kingpixel.ultrashop.domain.model.RotationScope;
import com.kingpixel.ultrashop.domain.model.shop.NormalShop;
import com.kingpixel.ultrashop.domain.model.shop.RotationShop;
import com.kingpixel.ultrashop.domain.model.shop.Shop;
import com.kingpixel.ultrashop.domain.scheduler.Scheduler;
import com.kingpixel.ultrashop.infrastructure.config.ConfigLoader;
import com.kingpixel.ultrashop.infrastructure.config.LangConfig;
import com.kingpixel.ultrashop.infrastructure.config.ShopConfig;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class EditorHelpers {

  static final String SEP = "§8─────────────────────";
  public static final String EDITOR_PERMISSION_SUFFIX = ".editor";
  public static final String ADMIN_PERMISSION_SUFFIX = ".admin";
  public static final int EDITOR_OP_LEVEL = 4;

  private EditorHelpers() {
  }

  public static boolean hasEditorPermission(ServerPlayerEntity player, String modId) {
    if (player == null) return false;
    String resolvedModId = (modId != null && !modId.isBlank()) ? modId : UltraShop.MOD_ID;
    return PermissionApi.hasPermission(player, List.of(
      resolvedModId + EDITOR_PERMISSION_SUFFIX,
      resolvedModId + ADMIN_PERMISSION_SUFFIX,
      UltraShop.MOD_ID + EDITOR_PERMISSION_SUFFIX,
      UltraShop.MOD_ID + ADMIN_PERMISSION_SUFFIX
    ), EDITOR_OP_LEVEL);
  }

  public static boolean requireEditorPermission(ServerPlayerEntity player, String modId) {
    if (hasEditorPermission(player, modId)) {
      return true;
    }
    if (player != null) {
      String resolvedModId = (modId != null && !modId.isBlank()) ? modId : UltraShop.MOD_ID;
      UIManager.closeUI(player);
      ChatInputManager.clear(player.getUuid());
      LangConfig lang = ShopContext.get().getLang();
      PlayerUtils.sendMessage(player,
        lang.getEditorNoPermission().replace("%permission%", resolvedModId + EDITOR_PERMISSION_SUFFIX),
        lang.getPrefix(), TypeMessage.CHAT);
      UltraShop.LOGGER.warn("[UltraShop Security] Denied editor access/action for player={} uuid={} modId={}",
        player.getName().getString(), player.getUuidAsString(), resolvedModId);
    }
    return false;
  }

  public static void auditLog(ServerPlayerEntity player, String action, String shopId, String details) {
    String playerName = player != null ? player.getName().getString() : "CONSOLE";
    String uuid = player != null ? player.getUuidAsString() : "N/A";
    UltraShop.LOGGER.info("[UltraShop Audit] player={} uuid={} action={} shop={} {}",
      playerName, uuid, action, shopId != null ? shopId : "N/A", details != null ? details : "");
  }

  static Consumer<ButtonAction> guarded(ServerPlayerEntity player, String modId, Consumer<ButtonAction> onClick) {
    return action -> {
      if (!requireEditorPermission(player, modId)) return;
      onClick.accept(action);
    };
  }

  static boolean validatePrices(ServerPlayerEntity player, BigDecimal buy, BigDecimal sell, ShopConfig config) {
    LangConfig lang = ShopContext.get().getLang();
    BigDecimal resolvedBuy = buy != null ? buy : BigDecimal.ZERO;
    BigDecimal resolvedSell = sell != null ? sell : BigDecimal.ZERO;

    if (resolvedBuy.compareTo(BigDecimal.ZERO) < 0 || resolvedSell.compareTo(BigDecimal.ZERO) < 0) {
      sendConfiguredMessage(player, lang.getEditorInvalidPriceNegative());
      return false;
    }

    if (resolvedSell.compareTo(BigDecimal.ZERO) > 0) {
      if (resolvedBuy.compareTo(BigDecimal.ZERO) > 0 && resolvedSell.compareTo(resolvedBuy) > 0) {
        sendConfiguredMessage(player, lang.getEditorSellAboveBuyBlocked()
          .replace("%sell%", fmt(resolvedSell))
          .replace("%buy%", fmt(resolvedBuy)));
        return false;
      }
      if (resolvedBuy.compareTo(BigDecimal.ZERO) <= 0 && config != null && !config.isAllowSellOnly()) {
        sendConfiguredMessage(player, lang.getEditorSellOnlyDisabled());
        return false;
      }
      if (config != null && config.getMaxSellPrice() != null
        && config.getMaxSellPrice().compareTo(BigDecimal.ZERO) > 0
        && resolvedSell.compareTo(config.getMaxSellPrice()) > 0) {
        sendConfiguredMessage(player, lang.getEditorSellPriceExceedsMax()
          .replace("%sell%", fmt(resolvedSell))
          .replace("%max%", fmt(config.getMaxSellPrice())));
        return false;
      }
    }
    return true;
  }

  static GooeyButton button(ItemStack icon, String name, List<String> lore, Consumer<ButtonAction> onClick) {
    return GooeyButton.builder()
      .display(icon)
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(name))
      .with(DataComponentTypes.LORE, new LoreComponent(AdventureTranslator.toNativeL(lore)))
      .onClick(onClick)
      .build();
  }

  static GooeyButton button(Item item, String name, List<String> lore, Consumer<ButtonAction> onClick) {
    return GooeyButton.builder()
      .display(new ItemStack(item))
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(name))
      .with(DataComponentTypes.LORE, new LoreComponent(AdventureTranslator.toNativeL(lore)))
      .onClick(onClick)
      .build();
  }

  static GooeyButton button(Item item, String name, List<String> lore) {
    return GooeyButton.builder()
      .display(new ItemStack(item))
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(name))
      .with(DataComponentTypes.LORE, new LoreComponent(AdventureTranslator.toNativeL(lore)))
      .build();
  }

  static GooeyButton priceBtn(String label, Supplier<BigDecimal> getter,
                                     Consumer<BigDecimal> setter, boolean isSell, int delta,
                                     Shop shop, ServerPlayerEntity player, Product product,
                                     ShopConfig config, String modId) {
    Item item = delta > 0 ? Items.LIME_STAINED_GLASS_PANE : Items.RED_STAINED_GLASS_PANE;
    BigDecimal current = getter.get() != null ? getter.get() : BigDecimal.ZERO;
    return GooeyButton.builder()
      .display(new ItemStack(item, Math.min(Math.abs(delta), 64)))
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(label))
      .with(DataComponentTypes.LORE, new LoreComponent(AdventureTranslator.toNativeL(List.of(
        "§7Current: §f" + current.setScale(2, RoundingMode.HALF_UP).toPlainString(),
        "§7Change: §f" + (delta > 0 ? "+" : "") + delta,
        "§7Result: §f" + current.add(BigDecimal.valueOf(delta)).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP).toPlainString()
      ))))
      .onClick(a -> {
        if (!requireEditorPermission(player, modId)) return;
        BigDecimal oldBuy = product.getBuy() != null ? product.getBuy() : BigDecimal.ZERO;
        BigDecimal oldSell = product.getSell() != null ? product.getSell() : BigDecimal.ZERO;
        BigDecimal cur = getter.get() != null ? getter.get() : BigDecimal.ZERO;
        BigDecimal next = cur.add(BigDecimal.valueOf(delta)).max(BigDecimal.ZERO);
        BigDecimal candidateBuy = isSell ? oldBuy : next;
        BigDecimal candidateSell = isSell ? next : oldSell;
        if (!validatePrices(player, candidateBuy, candidateSell, config)) {
          return;
        }
        setter.accept(next);
        auditLog(player, "UPDATE_PRICE", shop.getId(),
          "product=" + product.getProduct()
            + " oldBuy=" + fmt(oldBuy) + " newBuy=" + fmt(candidateBuy)
            + " oldSell=" + fmt(oldSell) + " newSell=" + fmt(candidateSell));
        ConfigLoader.saveShop(shop);
        ProductEditor.openProductEditor(player, shop, product, config, modId);
      })
      .build();
  }

  static GooeyButton closeBtn(LangConfig lang, ServerPlayerEntity player) {
    return GooeyButton.builder()
      .display(lang.getGlobalItemClose().getItemStack())
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(lang.getEditorButtonClose()))
      .onClick(a -> UIManager.closeUI(player))
      .build();
  }

  static GooeyButton backBtn(LangConfig lang, Consumer<ButtonAction> onClick) {
    return GooeyButton.builder()
      .display(lang.getGlobalItemPrevious().getItemStack())
      .with(DataComponentTypes.CUSTOM_NAME, AdventureTranslator.toNative(lang.getEditorButtonBack()))
      .onClick(onClick::accept)
      .build();
  }

  static void sendConfiguredMessage(ServerPlayerEntity player, String message) {
    LangConfig lang = ShopContext.get().getLang();
    PlayerUtils.sendMessage(player,
      message.replace("%prefix%", lang.getPrefix()),
      lang.getPrefix(), TypeMessage.CHAT);
  }

  static LinkedPageButton prevBtn(LangConfig lang) {
    return LinkedPageButton.builder()
      .display(lang.getGlobalItemPrevious().getItemStack()).linkType(LinkType.Previous).build();
  }

  static LinkedPageButton nextBtn(LangConfig lang) {
    return LinkedPageButton.builder()
      .display(lang.getGlobalItemNext().getItemStack()).linkType(LinkType.Next).build();
  }

  static String fmt(BigDecimal value) {
    return value != null ? value.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
  }

  static String orEmpty(String value) {
    return value != null && !value.isEmpty() ? value : "§8none";
  }

  static String boolIcon(boolean value) {
    return value ? "§a✓ Yes" : "§c✗ No";
  }

  static String truncate(String s, int max) {
    if (s == null) return "§8null";
    return s.length() > max ? s.substring(0, max) + "§8..." : s;
  }

  static String productTypeTag(Product product) {
    String id = product.getProduct();
    if (id == null) return "§8[?]";
    if (id.startsWith("command:")) return "§d[CMD]";
    if (id.startsWith("pokemon:")) return "§b[PKM]";
    if (id.startsWith("item:") || id.contains("#")) return "§a[ITEM+]";
    return "§f[ITEM]";
  }

  static int safeMaxStack(Product product) {
    try {
      return product.getMaxStack();
    } catch (Exception e) {
      return -1;
    }
  }

  static String itemStackToProductId(ItemStack stack) {
    String itemId = Registries.ITEM.getId(stack.getItem()).toString();
    try {
      var registryOps = CobbleUtils.server
        .getRegistryManager().getOps(NbtOps.INSTANCE);
      var nbtElement = ItemStack.CODEC
        .encodeStart(registryOps, stack)
        .getOrThrow();
      if (nbtElement instanceof NbtCompound compound && compound.contains("components")) {
        var components = compound.getCompound("components");
        if (components != null && !components.isEmpty()) {
          StringBuilder sb = new StringBuilder();
          sb.append("[");
          boolean first = true;
          for (String key : components.getKeys()) {
            if (!first) sb.append(",");
            first = false;
            sb.append(key).append("=").append(components.get(key).toString());
          }
          sb.append("]");
          return "item:1:" + itemId + "#" + sb;
        }
      }
    } catch (Exception e) {
    }
    return itemId;
  }

  static String getPokemonPropertiesString(Pokemon pokemon) {
    StringBuilder sb = new StringBuilder();
    sb.append(pokemon.getSpecies().showdownId());
    if (pokemon.getShiny()) {
      sb.append(" shiny=yes");
    }
    sb.append(" level=").append(pokemon.getLevel());
    if (pokemon.getForm() != null && !pokemon.getForm().getName().equalsIgnoreCase("normal")) {
      sb.append(" form=").append(pokemon.getForm().getName().toLowerCase());
    }
    if (pokemon.getGender() != null) {
      sb.append(" gender=").append(pokemon.getGender().getShowdownName().toLowerCase());
    }
    if (pokemon.getNature() != null) {
      sb.append(" nature=").append(pokemon.getNature().getName().getPath().toLowerCase());
    }
    if (pokemon.getAbility() != null) {
      sb.append(" ability=").append(pokemon.getAbility().getName().toLowerCase());
    }
    return sb.toString();
  }

  static RotationShop newRotationFrom(Shop shop, List<Product> pool) {
    RotationShop rotation = new RotationShop();
    rotation.setId(shop.getId());
    rotation.setFilePath(shop.getFilePath());
    rotation.setDisplayConfig(shop.getDisplayConfig());
    rotation.setEconomyConfig(shop.getEconomyConfig());
    rotation.setConditionsConfig(shop.getConditionsConfig());
    rotation.setSoundConfig(shop.getSoundConfig());
    rotation.setMaintenance(shop.isMaintenance());
    rotation.setWebhookUrl(shop.getWebhookUrl());
    rotation.setProducts(new ArrayList<>(pool));
    rotation.setRotationAmount(3);
    rotation.setScheduler(Scheduler.defaultScheduler());
    return rotation;
  }

  static List<Integer> parseSlotList(String input, int maxSlot) {
    if (input == null || input.isBlank()) {
      return List.of();
    }
    List<Integer> slots = new ArrayList<>();
    for (String part : input.split("[,;\\s]+")) {
      if (part.isBlank()) continue;
      try {
        int slot = Integer.parseInt(part.trim());
        if (slot < 0 || slot > maxSlot) return null;
        slots.add(slot);
      } catch (NumberFormatException e) {
        return null;
      }
    }
    return slots;
  }
}
