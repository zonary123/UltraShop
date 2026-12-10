package com.kingpixel.ultrashop.infrastructure.webhook;

import com.kingpixel.cobbleutils.Model.EconomyUse;
import com.kingpixel.cobbleutils.api.EconomyApi;
import com.kingpixel.ultrashop.ShopContext;
import com.kingpixel.ultrashop.domain.model.ActionShop;
import com.kingpixel.ultrashop.infrastructure.config.LangConfig;
import com.kingpixel.ultrashop.infrastructure.config.ShopConfig;
import com.kingpixel.ultrashop.infrastructure.config.WebhooksConfig;
import net.minecraft.server.network.ServerPlayerEntity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formats and dispatches Discord webhook embeds for shop buy, sell, and bulk-sell transactions.
 */
public final class TransactionWebhookNotifier {

  private static final int MAX_EMBED_DESCRIPTION = 3900;
  private static final int MAX_BULK_ITEMS_DISPLAYED = 25;

  private TransactionWebhookNotifier() {
  }

  public record BulkSellItem(String shopId, String productName, int amount) {
  }

  /**
   * Sends an async Discord webhook notification for a single buy or sell transaction.
   */
  public static void notifyTransaction(ServerPlayerEntity player, String shopId, String productName,
                                       int amount, Map<EconomyUse, BigDecimal> totals,
                                       ActionShop action, ShopConfig config) {
    if (player == null || config == null || config.getWebhooks() == null) return;
    WebhooksConfig webhooks = config.getWebhooks();
    String url = resolveWebhookUrl(webhooks, action);
    if (url.isBlank()) return;

    LangConfig lang = ShopContext.get().getLang();
    boolean isBuy = action == ActionShop.BUY;
    String rawTitle = isBuy ? lang.getWebhookBuyTitle() : lang.getWebhookSellTitle();
    String rawDesc = isBuy ? lang.getWebhookBuyDescription() : lang.getWebhookSellDescription();
    int color = isBuy ? webhooks.getResolvedBuyEmbedColor() : webhooks.getResolvedSellEmbedColor();

    String playerName = player.getGameProfile().getName();
    String uuid = player.getUuidAsString();
    String cleanShop = stripFormatting(shopId);
    String cleanProduct = stripFormatting(productName);
    String formattedPrice = stripFormatting(formatTotals(totals));

    String title = applyPlaceholders(rawTitle, playerName, uuid, cleanShop, cleanProduct, amount, formattedPrice);
    String description = truncate(
      applyPlaceholders(rawDesc, playerName, uuid, cleanShop, cleanProduct, amount, formattedPrice),
      MAX_EMBED_DESCRIPTION
    );

    String payload = DiscordWebhookHelper.buildEmbedJson(title, description, color, Instant.now());
    DiscordWebhookHelper.sendWebhook(url, payload);
  }

  /**
   * Sends a single aggregated Discord webhook notification for a bulk /sell all transaction
   * to avoid hitting Discord rate limits when selling many inventory stacks at once.
   */
  public static void notifyBulkSell(ServerPlayerEntity player, List<BulkSellItem> items,
                                    int totalAmount, Map<EconomyUse, BigDecimal> totalEarnings,
                                    ShopConfig config) {
    if (player == null || items == null || items.isEmpty() || config == null || config.getWebhooks() == null) return;
    WebhooksConfig webhooks = config.getWebhooks();
    String url = resolveWebhookUrl(webhooks, ActionShop.SELL);
    if (url.isBlank()) return;

    LangConfig lang = ShopContext.get().getLang();
    String playerName = player.getGameProfile().getName();
    String uuid = player.getUuidAsString();
    String formattedPrice = stripFormatting(formatTotals(totalEarnings));

    Map<String, Integer> grouped = new LinkedHashMap<>();
    Map<String, String> shopByKey = new LinkedHashMap<>();
    Map<String, String> nameByKey = new LinkedHashMap<>();
    for (BulkSellItem item : items) {
      String cleanShop = stripFormatting(item.shopId());
      String cleanProduct = stripFormatting(item.productName());
      String key = cleanShop + "\0" + cleanProduct;
      grouped.merge(key, item.amount(), Integer::sum);
      shopByKey.putIfAbsent(key, cleanShop);
      nameByKey.putIfAbsent(key, cleanProduct);
    }

    StringBuilder itemLines = new StringBuilder();
    int shown = 0;
    int totalUnique = grouped.size();
    for (Map.Entry<String, Integer> entry : grouped.entrySet()) {
      if (shown >= MAX_BULK_ITEMS_DISPLAYED) {
        itemLines.append("... (+").append(totalUnique - shown).append(" more)");
        break;
      }
      if (shown > 0) itemLines.append("\n");
      String line = lang.getWebhookSellAllItemLine()
        .replace("%product%", nameByKey.get(entry.getKey()))
        .replace("%amount%", String.valueOf(entry.getValue()))
        .replace("%shop%", shopByKey.get(entry.getKey()));
      itemLines.append(line);
      shown++;
    }

    String title = lang.getWebhookSellAllTitle()
      .replace("%player%", playerName)
      .replace("%uuid%", uuid)
      .replace("%amount%", String.valueOf(totalAmount))
      .replace("%price%", formattedPrice);

    String description = truncate(
      lang.getWebhookSellAllDescription()
        .replace("%player%", playerName)
        .replace("%uuid%", uuid)
        .replace("%amount%", String.valueOf(totalAmount))
        .replace("%price%", formattedPrice)
        .replace("%items%", itemLines.toString()),
      MAX_EMBED_DESCRIPTION
    );

    String payload = DiscordWebhookHelper.buildEmbedJson(title, description, webhooks.getResolvedSellEmbedColor(), Instant.now());
    DiscordWebhookHelper.sendWebhook(url, payload);
  }

  private static String resolveWebhookUrl(WebhooksConfig webhooks, ActionShop action) {
    if (action == ActionShop.BUY) {
      if (!webhooks.isLogBuyTransactions()) return "";
      if (webhooks.getBuyWebhookUrl() != null && !webhooks.getBuyWebhookUrl().isBlank()) {
        return webhooks.getBuyWebhookUrl().trim();
      }
    } else {
      if (!webhooks.isLogSellTransactions()) return "";
      if (webhooks.getSellWebhookUrl() != null && !webhooks.getSellWebhookUrl().isBlank()) {
        return webhooks.getSellWebhookUrl().trim();
      }
    }
    return webhooks.getTransactionWebhookUrl() != null ? webhooks.getTransactionWebhookUrl().trim() : "";
  }

  private static String formatTotals(Map<EconomyUse, BigDecimal> totals) {
    if (totals == null || totals.isEmpty()) return "0";
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<EconomyUse, BigDecimal> entry : totals.entrySet()) {
      if (!sb.isEmpty()) sb.append(", ");
      sb.append(EconomyApi.formatMoney(entry.getValue(), entry.getKey()));
    }
    return sb.toString();
  }

  private static String applyPlaceholders(String template, String playerName, String uuid,
                                          String shopId, String productName, int amount, String price) {
    if (template == null) return "";
    return template
      .replace("%player%", playerName)
      .replace("%uuid%", uuid)
      .replace("%shop%", shopId)
      .replace("%product%", productName)
      .replace("%amount%", String.valueOf(amount))
      .replace("%price%", price);
  }

  private static String stripFormatting(String raw) {
    if (raw == null) return "";
    return raw
      .replaceAll("(?i)[§&][0-9a-fk-orx]", "")
      .replaceAll("<[^>]+>", "")
      .trim();
  }

  private static String truncate(String text, int maxLength) {
    if (text == null || text.length() <= maxLength) return text;
    return text.substring(0, maxLength - 3) + "...";
  }
}
