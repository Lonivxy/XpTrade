# XpTrade

A small Paper/Purpur plugin that lets players trade experience levels for money.

- `/xpbuy [amount]` — spend money to gain XP levels (permission `xp.xpbuy`)
- `/xpsell [amount|all]` — spend XP levels to earn money (permission `xp.xpsell`)

## Requirements

- Paper or Purpur server (built against Paper API `26.2`, runs on both)
- Java 25
- [Vault](https://www.spigotmc.org/resources/vault.34315/) plus a Vault-compatible
  economy plugin such as EssentialsX or CMI

## Installation

1. Copy `XpTrade-1.0.0.jar` into your server's `plugins/` folder.
2. Restart the server.
3. Open `plugins/XpTrade/config.yml` and set your prices.

## Configuration

```yaml
buy:
  price-per-level: 500.0   # cost to buy one XP level
  max-levels: 100          # max levels per command, 0 = unlimited
sell:
  price-per-level: 400.0   # money earned per XP level sold
  max-levels: 100          # max levels per command, 0 = unlimited
  allow-all: true          # allow /xpsell all
```

Changes to `config.yml` take effect after a server restart or `/reload`.

## Permissions

- `xp.xpbuy` — allows `/xpbuy` (default: everyone)
- `xp.xpsell` — allows `/xpsell` (default: everyone)

## Building

```bash
./gradlew build
```

The finished jar is written to `build/libs/XpTrade-1.0.0.jar`.
