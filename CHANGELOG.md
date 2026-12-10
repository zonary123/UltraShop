# Changelog

## [1.9.2] - 2026-12-10

### Added

- **Discord Transaction History Webhooks**: Server owners can now log every shop purchase and sale directly to Discord via webhooks in `config.json`.
  - Supports a single shared transaction channel (`transactionWebhookUrl`) or separate channels for purchases (`buyWebhookUrl`) and sales (`sellWebhookUrl`).
  - Bulk sales (`/sell all`) are automatically grouped into a single clean summary message to keep Discord channels readable and avoid rate limits.
  - Includes customizable embed colors, toggles to enable/disable buy or sell logs independently, and full message customization in language files.

## [1.9.1] - 2026-12-08

### Security

- **Strict Editor Permission Re-Checks**: Every in-game shop editor menu, button click, and chat input prompt now re-verifies admin/editor permissions (`ultrashop.editor` or `ultrashop.admin`, with OP level 4 fallback instead of 2). If permissions are revoked while a menu is open, access is immediately blocked and the menu closes automatically.
- **Shop Editor Audit Logging**: Added console audit logs whenever a staff member creates, edits, or deletes a shop or product (recording player name, UUID, shop, product, and old/new prices) so server owners can easily trace every economy change.

### Added

- **Sell-Only & Max Sell Price Guardrails**: Added `allowSellOnly` and `maxSellPrice` options in `config.json`, allowing server owners to disable sell-only items (`buy = 0, sell > 0`) or enforce a global cap on maximum sell prices across `/sell`, `/sell all`, Sell GUI, and shop menus.

### Fixed

- **Blocked Invalid Sell Prices in Editor**: Prevented the in-game product editor from saving negative prices, sell prices higher than buy prices, disallowed sell-only items, or sell prices exceeding `maxSellPrice` across both single-currency and multi-currency settings.

## [1.9.0] - 2026-11-16

### Added

- **Support for Custom Menus & Phone Interfaces**:
  - Companion mods (such as Rotom Phone, custom smartphones, or custom GUI mods) can now completely replace default chest menus with their own custom visual designs.
  - UltraShop smoothly defaults back to its classic chest menus whenever no custom UI provider is installed.
- **Direct Buy & Sell Actions for External Mods**:
  - Other mods can now execute purchases, sales, and bulk sales directly without opening chest inventories.
  - Transactions return clear, strongly-typed result details explaining exact transaction outcomes (including success, insufficient funds, full inventory, out of stock, active cooldowns, or daily sell limits).
- **Real-Time Shop & Player Progression Data**:
  - Companion apps and custom UIs can easily query live products, computed prices with player discounts applied, remaining stock, daily limits, and balances across supported economies.
  - Added clean data models for complete shop views, categories, and transaction history.
- **Dedicated Developer API (`-api.jar`)**:
  - UltraShop now automatically compiles and releases a lightweight `-api.jar` specifically tailored for mod developers to build integrations without dragging along heavy runtime dependencies.

## [1.8.1] - 2026-11-06

### Added

- **One-Click Max Amount Button**: Added a "Max" button to the buy and sell menus. When buying, it instantly calculates and selects the maximum amount you can afford and purchase (respecting stock and buy limits). When selling, it automatically selects all matching items from your inventory for effortless bulk selling.
- **Custom Keyboard Amount Input**: Players can now click a dedicated button to type any exact quantity directly into chat via CobbleUtils's chat prompt, instead of repeatedly clicking `+64` or `+1`.
- **Per-Shop "Close on Back" Option**: Added a toggle in the in-game shop settings editor and configuration to make the back/close button exit the inventory directly rather than returning to the global catalog.

### Fixed

- **Direct Shop Navigation & NPC Category Shops**: Fixed an issue where shops opened directly (via NPCs, commands, or API) redirected players into the global shop catalog when closing or going back. Category shops opened directly now preserve back-navigation to their parent category while safely closing the menu at the root level.
- **Main Menu Permission Filtering**: The main shop catalog now automatically hides stores that the player lacks permission (`ultrashop.shop.<id>`) or open conditions to access.

## [1.8.0] - 2026-11-05

### Added

- **New In-Game Condition Editor**: Fully integrated CobbleUtils's condition editor into UltraShop. You can now easily configure requirements (permissions, levels, biomes, times, weather, and more) for entire shops and individual products directly in-game.
- **In-Game Sub-Shop Management**: Server admins can now manage sub-shops inside category shops from the in-game editor, with options to link, unlink, and customize slot positions on the fly.
- **Automatic Permission Migration**: Older shops configured with legacy buy permissions are now automatically upgraded to the modern condition system without needing manual configuration updates.
- **Multi-Currency Pricing in Editor**: Added the ability to configure product prices in multiple different currencies directly from the in-game editor menu.
- **Interactive AutoPlace Grid Editor**: Added an in-game rectangle editor to easily set the start row, start column, width, and height for auto-placed product layouts.
- **Interactive Settings Menus**: Permission discounts and economy currencies in shop settings are now fully interactive menus rather than static text.
- **Externalized Language Messages**: All remaining hardcoded text, editor titles, and system messages have been moved to the language configuration files so server owners can fully translate every part of the mod.

## [1.7.4] - 2026-10-26

### Changed

- **Smoother Shop Transactions**: Optimized how the shop tracks daily sell limits and processes bulk sales, reducing server lag when players buy and sell large inventories.
- **Updated CobbleUtils Integration**: Upgraded to the latest CobbleUtils version (1.3.8) for better item compatibility and automatic in-game documentation generation.

### Fixed

- **Selling Custom, Renamed & Anvil-Repaired Items**: Players can now freely sell items from resource packs, custom modeled items, renamed items, and items repaired on an anvil. The shop now reliably matches the item itself instead of rejecting it over cosmetic differences or repair costs.
- **Custom Model Item Purchases**: Fixed an issue where buying custom-modeled items delivered standard vanilla textures instead of their intended custom models.
- **Wrong Limit Warning When Selling**: Fixed a bug where right-clicking an item to sell it would erroneously block the player and show a purchase limit warning if they had reached their buy quota.
- **Quantity Preview in Confirmation Menu**: Fixed the item preview in the buy/sell confirmation screen always displaying a count of 1 instead of updating to the chosen quantity (such as 16 or 64).
- **Multi-Currency Shop Selling**: Fixed a bug in shops that use multiple economies where legitimate sales were accidentally blocked as price exploits due to comparing different currency types against each other.
- **Purchase Quantity Limits**: Enforced maximum quantity bounds in the transaction menus to prevent players from exceeding inventory capacity when clicking amount increment buttons.

## [1.7.3] - 2026-10-18

### Added

- **Automatic Documentation**: The mod now automatically generates a comprehensive `WIKI.md` guide inside `config/cobbleutils/ultrashop/WIKI.md`, explaining shop types, product configuration, limits, in-game editors, and web dashboard setups.

## [1.7.2] - 2026-10-12

### Changed

- **License**: Changed project license to CC-BY-NC-4.0 (Non-Commercial).

## [1.7.1] - 2026-10-07

### Fixed

- **Automatic Conflict Cleanup Between Stock and Cooldown Limits**: Resolved an issue where products configured with both permanent stock and renewable purchase limits would never restock after being purchased. UltraShop now automatically cleans existing shop files on load by clearing permanent stock whenever purchase limits or cooldowns are set, ensuring your cooldown timers and restocks work as intended without manual file edits.
- **In-Game Editor Conflict Prevention**: Updated the product editor so that setting a purchase limit or cooldown automatically disables permanent stock (and vice versa). You can no longer accidentally configure conflicting settings that prevent products from being purchased again.
- **Buy Limit Visibility in Editor**: The product list editor now displays the configured buy limits and cooldowns directly in the product lore, making it easy to review player limits at a glance.

## [1.7.0] - 2026-10-01

### Added

- **Extensible API for Addon Mods**: Other mods and addons can now integrate deeply with UltraShop. Developers can register custom user interfaces, open shop menus directly from code (such as NPCs, quests, or custom items), and manage shops dynamically.
- **Custom Interface Support (`ShopUiProvider`)**: Addons are no longer forced to use the default chest menus. Developers can now design and register their own custom menus or screens per mod or even replace the default layout server-wide.
- **Transaction & Shop Events**: Added event listeners that let addon mods listen to or intercept shop actions. Other mods can now run custom checks before a purchase or sale occurs, block unauthorized transactions with custom feedback messages, and reward players after successful trades.
- **Rich Data & Read-Model API (`ProductView`)**: External mods can now query complete, pre-calculated product data (`ShopApi.getProductView` and `ShopApi.getProductViews`). This delivers everything needed to build completely custom UIs from scratch—including active catalogs (supporting player and dynamic rotations), final prices with player discounts, available stock, purchase limits, cooldowns, and resolved display items—without having to calculate business logic or query internal repositories manually.
- **Programmatic Buy & Sell Functions**: Added direct API methods to execute purchases and sales without needing to open a menu, making it easy to create quick-buy signs, trade kiosks, or automated reward shops.

### Changed

- **Decoupled User Interface System**: Commands and menu navigation now use an abstraction layer instead of rigid internal calls, making sub-menu navigation and back buttons smoothly respect custom addon menus.

## [1.6.2] - 2026-07-27

### Fixed

- **Placeholder Collision Between Stock and Player-Limit**: Fixed a bug where `%remaining%` and `%limit%` placeholders were overwritten by the stock system when a product had both stock control (`stockAmount`/`stockMode`) and player-limit (`max`/`cooldown`) active. The stock block now exclusively uses `%stock_remaining%`, `%stock_limit%`, and `%stock_mode%`, leaving the generic placeholders for the player-limit system.
- **Unnecessary Async I/O on Stock-Only Products**: Fixed `persistProductLimit` running an unnecessary async read+write cycle on every purchase for products that only use stock control (no `max`/`cooldown`). Added a `getMax() == null` guard to skip the no-op operation.
- **Dual-System Configuration Warning**: Added a log warning when a product is configured with both stock control and player-limit simultaneously, since these are independent systems and the more restrictive one silently dominates.

## [1.6.1] - 2026-07-04

### Changed

- **Smarter Command Autocomplete**: Improved the in-game command suggestions. When typing shop commands, the game will now dynamically filter and show matching suggestions in real-time as you type, making it much easier to select shop names and options.
- **Codebase-wide Exception Logging**: Improved `try-catch` logging quality across all classes (loaders, migrations, database/file repositories, and GUIs) by passing the actual exception objects directly to `UltraShop.LOGGER`, ensuring stack traces are fully preserved in server log files rather than printed unformatted to standard error.
- **License Update**: Changed the project license to GPL-3.0-only.

## [1.6.0] - 2026-07-04

### Added

- **MongoDB Shop Template Persistence**: Added central synchronization for shop configurations, templates, products, and categories across cross-server setups using MongoDB.
- **Admin/Replica Server Mode**: Introduced `adminServer` config setting. A designated admin server loads shops from local JSON files, updates MongoDB, and broadcasts changes, while replica servers read directly from MongoDB.

### Fixed

- **Shop Loading Initialization Order**: Fixed a critical initialization bug where shops were not detected or loaded on startup (affecting JSON and MongoDB databases).

## [1.5.3] - 2026-07-03

### Added

- **GUILD Rotation Scope**: Added support for a new rotation scope `GUILD`. Shared rotation catalog is generated and persisted per-guild using CobbleUtils `GuildAPI`. If a player is not in a guild, fallback to player-specific catalog rotation.
- **In-Game Shop Settings Editor**: Added a dynamic "Shop Type" button (Compass) to cycle between `NORMAL`, `ROTATION`, and `CATEGORY` shop types dynamically, retaining products catalog across type promotions.
- **Guild Scope Toggle**: Included the `GUILD` scope in the rotation scope toggle cycle.

### Changed

- **Sub-Menu Navigation UX**: Upgraded sub-menus' "Close" buttons to act as "Back" buttons returning to the parent menu instead of closing the entire GUI.

### Fixed

- **Serialization Key Compatibility**: Renamed `productPool` to `products` inside `RotationShop` config files to share the catalog field structure with `NormalShop`, and provided backward compatibility in `RotationShopAdapter` to migrate legacy files automatically.

## [1.5.2] - 2026-07-02

### Added

- **Rotation Scope (`GLOBAL` / `PLAYER`)**: ROTATION shops now support `rotationScope` to choose how the catalog rotates:
  - **GLOBAL** (default) — one shared rotation for the entire server, persisted under `data/rotations/`.
  - **PLAYER** — each player gets their own rotation timer and product selection, persisted in their user data.
- **Rotation Scope Editor**: Added a **⟳ Rotation Scope** toggle in shop settings to switch between `GLOBAL` and `PLAYER` in-game.
- **Rotation Slots for Dynamic Shops**: ROTATION shops now support a `rotationSlots` list (`int[]`) to pin each rotated product to a fixed GUI slot. The 1st picked product uses `rotationSlots[0]`, the 2nd uses `rotationSlots[1]`, and so on. When set, fixed slots take priority over `autoPlace`.
- **Rotation Slots Editor**: Added a **⊞ Rotation Slots** button in the admin shop settings GUI (`/shop edit` → right-click shop → Shop Settings) to configure, add, or clear rotation slots in-game.
- **Config Documentation**: Documented `rotationSlots` and `rotationScope` in the embedded shop README. Default examples: `hourly_rotation` (GLOBAL + fixed slots) and `daily_specials` (`PLAYER`).

### Changed

- **Context-Aware Shop Editor**: Shop settings and product editor menus now only show options relevant to the shop type (e.g. rotation schedule, slots, scope, and announce only for `ROTATION`; rotation chance only in rotation shop pools; rotation schedule hidden for `CATEGORY`).
- **PLAYER Rotation Announcements**: When `rotationScope` is `PLAYER` and announce rotation is enabled, only the affected player is notified instead of broadcasting server-wide.
- **Web Dashboard Frontend**: Refactored the embedded analytics dashboard into modular JavaScript (`api.js`, `state.js`, `ui.js`, `charts.js`, `app.js`) with improved layout, styling, and client-side state management.

### Fixed

- **Dynamic Shop Rotation**: Fixed rotation state persistence by writing rotation files synchronously instead of asynchronously, preventing lost or stale rotation data on shutdown.
- **Dynamic Shop Pool Validation**: Empty `productPool` now returns no products instead of attempting a rotation. If the pool is smaller than `rotationAmount`, the amount is automatically adjusted with a warning.
- **Category Shop Layout**: Fixed category shops incorrectly forcing `autoPlace` off during config validation, which could break sub-shop pagination.

## [1.5.1] - 2026-06-23

### Added

- **Improved Pokémon Selection in Editor**: Added two options when adding a Pokémon product in the admin GUI editor:
  - **Chat Option**: Sends a clickable link that pre-fills a command with tab completions/suggestions from Cobblemon's `/pokegive` system (species, level, shiny status, ability, form, gender, nature, etc.).
  - **Party/PC Option**: Opens a GUI menu of the player's Party or PC (using `PartyPcMenu` from CobbleUtils) to select a Pokémon directly.

## [1.5.0] - 2026-06-17

### ⚠️ IMPORTANT: BACKUP & TEST THE MOD!

> [!WARNING]
> Before updating to version 1.5.0, you **must make a backup of your configuration files** (specifically the entire
> `config.json` and all files inside the `shop/` folder).
> The mod automatically migrates older configurations to the new formats on boot. Keeping a backup ensures you can
> safely restore your files in case of any issues.

> [!IMPORTANT]
> This version is a complete rework of the mod. It is crucial to test it thoroughly before deploying it to production. Please report any issues or bugs you find!

### Added

- **Multi-Level Sell Limits**: Configurable sell limits at three distinct levels with custom cooldowns to prevent market exploits:
  - **Product-Level Limits**: Set a limit on how much of a single product a player can sell using `sellMax` and `sellCooldown`.
  - **Shop-Level Limits**: Set daily sell earnings limits per shop using `dailySellLimits` (currency map) and `dailySellResetCooldown`.
  - **Transaction Scaledown**: Automatically scales down sales to only sell up to the remaining limit instead of completely blocking them.
  - **GUI Editor Integration**: Allows dynamically configuring product sell limits and shop daily sell limits within the `/shop editor` settings menus.
- **Interactive Sell GUI**: Added a chest-based drop-and-sell GUI accessible via `/sell` or `/sell gui` that automatically processes items on close and returns unsold contents safely to the player.
- **Purchase Transaction Feedback**: Added `messageSimpleBuy` to notify players in chat when they buy a product.
- **MongoDB Persistence**: Updated serialization to save and restore player-specific product and shop sell limits in MongoDB.

- **Discord Webhooks (Integration)**: Link Discord channels to your shops using Webhooks! The mod now automatically
  posts rich embeds in Discord when a shop rotates its stock or when its maintenance status changes.
- **Shop Maintenance Mode**: Temporarily close or open shops for players using the new command
  `/shop maintenance <shopId> <true/false>`. Players who try to access a shop under maintenance will see a friendly
  translation-supported message.
- **Flexible Product Cooldowns**: Migrate numerical cooldown limits to `ScheduleValue`, allowing server administrators
  to use time duration strings (e.g. `"30m"`, `"12h"`, `"2d"`) or cron expressions (e.g. `"0 0 * * *"`) for highly
  customizable shop reset intervals.
- **Inventory Stock System**: Added support for player-specific and server-wide product stock limits, compatible with
  both JSON files and MongoDB databases.
- **Web Analytics Dashboard**: Real-time web dashboard to visualize server overview charts, revenue summaries, top
  selling products, and detailed player transaction statistics, protected with credentials and security headers.
  - Overview tab with cards, daily revenue/payouts chart, revenue by shop doughnut chart, and top 10 products.
  - Products tab with search, shop filter, sort options, min transactions filter, and pagination.
  - Players tab with player lookup (by name or UUID), per-player product breakdown, and top players ranking.
  - Global product statistics cards (most bought, most sold, highest revenue, avg revenue).
  - Configurable port (`webDashboardPort`) and optional Basic Auth (`webDashboardPassword`).
  - Auto-refresh every 60 seconds.
- **Statistics System**: In-game `/shop stats` command with paginated GUI showing server overview, player stats, shop
  breakdown, and top products.
- **MongoDB Support**: Added `MongoUserRepository` and `MongoTransactionRepository` with automatic index creation and
  fallback to JSON on connection failure.
- **Product Conditions Editor**: Buy Conditions and Visibility Conditions buttons (slots 41/42) in the product editor
  with paginated submenus and add/delete functionality.
- **Shop Info Button**: Shows rotation countdown, products shown vs total, using dynamic/permanent templates.
- **Anti-Exploit Price Protection**: 3-layer protection (GUI block, `TransactionService.sell()` check, `sellAll()` skip)
  preventing sell > buy price exploits.
- **Enhanced Placeholders**: Added `%limit%`, `%bought%`, `%remaining%`, `%cooldown_time%` placeholders and
  `%removelimit%` filter to auto-remove lines when product has no limit. Works across all GUIs.
- **Product Context in GUIs**: Stock remaining (per player and global) now displayed in `ProductRenderer`,
  `ShopMenuBuilder`, and `BuyAndSellMenuBuilder`.
- **Automatic Configuration Repair**: The mod now automatically repairs missing, old, or corrupted shop config fields (
  such as missing close, back, and balance buttons or invalid menu sizes) when loading, rewriting them with safe default
  layouts.
- **Fully Translatable GUIs**: All remaining text strings, menu titles, button labels, and prompts in the shop editor
  menus can now be fully translated inside the language configuration file.

### Changed

- **Automatic Cooldown Conversion**: Older numerical cooldown configurations (representing minutes) are automatically
  converted to text representation (e.g., `60` -> `"60m"`), meaning no manual adjustments are required.
- **Default Shop Thematic Icons**: Replaced the generic poke ball display item fallback in default template shops with
  custom thematic items (grass block, wheat, compass, clock, trident, elytra, etc.) that represent each department.
- **Modernized Hex Color Styling**: Updated default configurations and messages to use modern, premium hex-based color
  formatting (e.g., gold accents, gray subtitles) instead of legacy Minecraft color codes.

### Fixed

- **Datapack Load Server Crash**: Fixed a critical server crash during boot when loading custom or incomplete shop
  configurations with missing economy definitions.
- **Category Menu Layout Crash**: Fixed a template pagination crash when opening category shops or the main menu by
  disabling auto-placement and correcting invalid layout coordinates.
- **Blank Cooldown Tooltips**: Fixed a bug where the cooldown tooltip was displayed blank instead of showing "Ready"
  when a product was not on active cooldown.
- **Fixed Loggers**: Fixed loggers that were printing the mod id in the logs.
- **Web Dashboard Classpath Resolution**: Fixed an issue where the embedded Jetty server failed to load static web resources inside JAR packaging due to directory resource lookup limitations.
- **Menu Sell Transaction Feedback**: Fixed a bug where selling an item via the GUI confirmation menu would exit silently without sending a notification when the player had no matching items in their inventory.

## [1.0.0] - 2025-12-01

- "CobbleShop" -> "UltraShop" renaming.

### Added

- New format cooldown in dynamic shop. The new format is "1y 1mo 1w 1d 2h 30m 15s".
- Checker that looks for a similar UUID in another product to generate a new UUID and avoid cooldown conflicts.
- Shops now have an option to notify the rotating products when they are about to rotate.

### Fixed

- Fixed minor bugs in the initial release.
- Fixed async menu opening.
