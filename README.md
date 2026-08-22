# ICEconomy

ICEconomy is a custom Paper economy plugin built for modern SMP servers that want a clean GUI-first economy: shop, sell, auction house, buy orders, bounties, balance placeholders, sell tools, and lightweight balance holograms in one plugin.

The plugin is designed for a DonutSMP-inspired gameplay loop: players can buy basic server items, sell loot for predefined worth values, list rare items in the auction house, create buy orders for items they do not have yet, and compete on balance leaderboards.

## Features

- GUI-first economy experience
- PlaceholderAPI support for short balance formatting
- `/shop` with configurable categories and fixed buy prices
- `/sell`, `/sell hand`, and `/sell all`
- Shulker box content worth support when selling
- Enchanted items sell for more, up to a maximum 10x multiplier
- Sell Axe for OP/admins to sell chest contents instantly
- Default and inflation economy bases for shop prices and item worths
- Auction House with GUI listing creation
- Buy Orders with search, delivery GUI, and pickup GUI
- `/pay` without confirmation step
- `/bal`, `/baltop`, and wallet GUI
- Bounties with GUI leaderboard
- Money nametag toggle with below-name balance display
- Lightweight Balboard holograms for top balances
- YAML storage, no external database required

## Requirements

- Paper `1.21.11`
- Java `21`
- PlaceholderAPI optional, but recommended
- SeleneItemSearch optional for nicer order item search

## Commands

| Command | Description |
| --- | --- |
| `/shop` | Opens the shop GUI |
| `/sell` | Opens the sell GUI |
| `/sell hand` | Sells the item in your main hand |
| `/sell all` | Sells all sellable items in your inventory |
| `/sellaxe get` | Gives an OP/admin a Sell Axe |
| `/pay <player> <amount>` | Pays another player instantly |
| `/bal [player]` | Opens your wallet GUI or checks a balance |
| `/baltop` | Opens the balance top GUI |
| `/ah` | Opens the auction house |
| `/orders` | Opens buy orders |
| `/orders collect` | Opens order pickup storage |
| `/bounty` | Opens the bounty GUI |
| `/bounty add <player> <amount>` | Adds money to a player's bounty |
| `/moneynametag` or `/mnt` | Toggles money below nametags |
| `/balboard place` | Places a balance top hologram |
| `/balboard remove` | Removes the nearest balboard |
| `/worth hand <price>` | Sets the sell worth for the item in hand |
| `/worth set <material> <price>` | Sets the sell worth for a material |
| `/eco <give/take/set> <player> <amount>` | Admin economy control |
| `/eco scaleprices <multiplier>` | Multiplies all shop prices and sell worths |
| `/eco scalebase <default/inflation/multiplier>` | Resets shop prices and sell worths to a clean base |
| `/eco scalebalances <multiplier>` | Multiplies all stored player balances |

## Placeholders

Identifier: `iceconomy`

| Placeholder | Example |
| --- | --- |
| `%iceconomy_balance%` | `20000000` |
| `%iceconomy_balance_short%` | `20M` |
| `%iceconomy_balance_formatted%` | `$20,000,000` |
| `%iceconomy_balance_short_money%` | `$20M` |

## Sell Axe

The Sell Axe is an enchanted netherite axe for admins and OPs.

- Get it with `/sellaxe get`
- It cannot break blocks
- Left click or right click a chest to sell all sellable contents
- The payout goes directly to the player who clicked the chest
- Shulker box contents count toward the sell value

## Balboards

Balboards are lightweight balance holograms showing the current top 10 players.

- Place with `/balboard place`
- Remove with `/balboard remove`
- Updates only when balances change
- Uses short money formatting such as `87.6M`
- Runtime TextDisplay entities are cleaned up and respawned only when needed

## Building

```bash
mvn clean package
```

The compiled plugin jar will be in `target/`.

## Configuration

Main config files:

- `config.yml` for currency, starting balance, auction settings, order settings, and GUI title prefix
- `shop.yml` for shop categories and prices

Runtime data is stored as YAML files in the plugin folder.

## Economy Bases

The repository contains both economy styles:

- `src/main/resources/shop.yml` and `config.yml` are the default economy.
- `src/main/resources/shop-inflation.yml` and `config-inflation.yml` are the 100x inflation economy.

Admins can switch an existing server without editing every item manually:

```text
/eco scalebase inflation
```

This resets shop prices and sell worths to the inflation base. Totems become `$150,000`, and sell prices are adjusted with the same 100x economy base. To switch back:

```text
/eco scalebase default
```

Custom bases are also possible:

```text
/eco scalebase 50
```

Before writing changes, the plugin creates backups:

- `shop.yml.backup-before-scalebase`
- `worths.yml.backup-before-scalebase`

`/eco scaleprices <multiplier>` still exists if you want to multiply the current live files directly.

If you also want existing player balances to keep the same buying power, run:

```text
/eco scalebalances 100
```

This creates `balances.yml.backup-before-scale`.

## License

Private/custom server plugin unless you choose to add a license.
