# Migration from the original RockolasPeru installation

**Do not point the new application at the original MySQL database and do not delete the original installation.** The Ubuntu rewrite uses SQLite and has a different schema.

## Before migration

1. Stop the original jukebox cleanly.
2. Create a verified MySQL dump of the original database, including `config`, `teclado`, `formatos`, `rescue_coin`, `reporte`, `reporte_gratis`, `skin` and `historial`.
3. Keep a second copy of the dump and the original media directory.
4. Do not include database passwords or other credentials when sharing a dump for review.

## Known mapping

| Legacy MySQL | Ubuntu SQLite | Status |
|---|---|---|
| `teclado.key_*` | `teclado.key_*` | Column mapping available |
| `rescue_coin.coin` | `rescue_coin.coin` | Column mapping available |
| `reporte.dia/cantidad/creditos` | `reporte.dia/cantidad/creditos` | Column mapping available |
| `formatos.formato/tipo/estado` | `formatos.ext/tipo/enabled` | Requires value/column conversion |
| `config.cant_credit` | `config.credit_per_coin` | Candidate mapping; verify units and semantics against live legacy data |
| `config.full_screen` | `config.fullscreen` | Requires conversion of legacy values such as `si/no` |
| `config.pwd`, `pwd_r`, `pwd_reporte` | `config.pwd_config`, `config.pwd_report` | Not safe to map automatically until the three legacy password roles are confirmed |
| `reporte_gratis` | No current equivalent | Not migrated |
| `skin` | No current equivalent | Not migrated |
| legacy demo/font/full-screen timing fields | Partial/no current equivalent | Not migrated |

There is intentionally no automatic importer in this package yet: the legacy password roles, free-credit accounting, skin BLOBs and exact history schema need validation against an actual database dump. A guessed import could silently lose paid/free-credit history or lock the operator out.

Once a sanitized dump is available, the importer can be implemented and tested on a copy before any production cutover.
