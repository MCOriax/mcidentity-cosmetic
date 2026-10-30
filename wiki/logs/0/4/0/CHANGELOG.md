# Changelog — 0.4.0

**Released:** 2026-10-30

*Every `/cosmetic` subcommand now checks the permission node `plugin.yml` declares for it, and
the oversized classes are split so each file has one job.*

## Fixed

- **`/cosmetic` permissions** (#34) — a refused permission check let the handler run anyway,
  so `use` and `info` were never enforced and `skin`/`aura` were gated by `.admin` rather
  than their own nodes. Each subcommand now stops when the sender lacks its node.
- **Tab completion** (#34) — `clear` for `/cosmetic aura` checks the aura node, not the skin
  node.

## Changed

- Help text and the cosmetic menu's skin/aura hint only show what the sender may run (#34).
- The legacy `mcidentitycosmetic.admin` node is declared again (op, granting `skin` and
  `aura`) and still honoured; `mcoriax.mcidentity.cosmetic.*` lists every child (#34).
- Each `/cosmetic` subcommand has its own handler; the storage backends share one executor
  and one schema definition; storage startup and database options moved out of the plugin
  class (#35). No config key, schema, message or `api` type changed.

## Upgrade notes

- A server that set `mcoriax.mcidentity.cosmetic.command.use` or `.command.info` to false
  now actually loses that subcommand. A player granted `.command.skin` or `.command.aura`
  without `.admin` can now use it, as the nodes always described.
