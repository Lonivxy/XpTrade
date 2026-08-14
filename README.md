# XpTrade

A small Paper/Purpur plugin that lets players trade experience levels for money.

- `/xpbuy [amount] [levels|exp]` — spend money to gain XP (permission `xp.xpbuy`)
- `/xpsell [amount|all] [levels|exp]` — spend XP to earn money (permission `xp.xpsell`)

Prices are per XP point. When trading levels, the plugin first calculates how
much XP those levels actually cost — higher levels need more XP, so they cost
more. Without a unit, commands default to levels. Add `exp` to trade raw XP
points instead, for example `/xpbuy 1000 exp` or `/xpsell 500 exp`.

## Requirements

- Paper or Purpur server (built against Paper API `26.1`, runs on both)
- Java 25
- [Vault](https://www.spigotmc.org/resources/vault.34315/) plus a Vault-compatible
  economy plugin such as EssentialsX or CMI

## Installation

1. Copy `XpTrade-1.2.jar` into your server's `plugins/` folder.
2. Restart the server.
3. Open `plugins/XpTrade/config.yml` and set your prices.

## Configuration

```yaml
buy:
  price-per-xp: 0.05       # cost per XP point
  max-levels: 100          # max levels per command, 0 = unlimited
  max-xp: 100000           # max XP points per command, 0 = unlimited
sell:
  price-per-xp: 0.04       # money earned per XP point (keep below buy price)
  max-levels: 100          # max levels per command, 0 = unlimited
  max-xp: 100000           # max XP points per command, 0 = unlimited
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

The finished jar is written to `build/libs/XpTrade-1.2.jar`.

## Automated builds

Pushing to `main` automatically builds the plugin in GitHub Actions and
publishes the jar to the repository's Releases page (under "Latest build").
Pushing a version tag like `v1.2` creates a release named after that tag
instead. You can also trigger a build manually from the Actions tab.
