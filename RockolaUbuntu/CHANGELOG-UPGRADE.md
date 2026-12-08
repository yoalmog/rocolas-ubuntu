# Upgrade changes

- Paid coin insertion now persists the credit balance and daily commercial report in one SQLite transaction.
- Database directories are created automatically; SQLite connections set a 5-second busy timeout and enable foreign keys.
- A failed saved-credit read now raises an explicit error instead of silently reporting a zero balance.
- The Ubuntu launcher respects the desktop's existing X11/Wayland environment and no longer forces `DISPLAY=:0`.
- New administrator passwords use salted PBKDF2-HMAC-SHA256 hashes. Legacy plaintext passwords remain verifiable and are upgraded after successful authentication.
- Configurable up/down and left/right keys now navigate tracks and folders. The player and idle timer are stopped cleanly when the application closes.
- Added free-credit pulses with an atomic daily cap and a separate `reporte_gratis` report tab; cap enforcement is performed in the SQLite UPSERT to avoid concurrent over-granting.
- Added an additive schema migration for the free-credit settings and report table.
- Added a compatibility audit and migration guide based on the supplied original JAR and dependency bundle.

## Validation performed in this environment

- `bash -n` on installer, launcher and validation scripts — passed.
- POM XML parse — passed.
- Dependency-free PBKDF2/legacy-password smoke test — passed.
- ZIP integrity check — passed.

A full Maven/JavaFX build, GUI/media playback test, and target-Ubuntu test were **not** run because Maven and JavaFX dependencies are unavailable in this environment. The original executable was inspected with `javap`/`jdeps`; complete feature parity and MySQL-to-SQLite data migration remain unfinished. See `COMPATIBILITY_AUDIT.md`.
