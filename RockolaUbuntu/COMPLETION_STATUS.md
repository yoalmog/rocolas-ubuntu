# Completion status — 2026-12-08

## Implemented in this candidate

- Original JAR and dependency bundle inspected; original Swing entry points, feature strings, SQL table/column names, media dependencies and bundled skin assets were inventoried.
- Paid coin credit and commercial report update are atomic.
- Free-credit pulse amount and daily limit are configurable. Grants update the balance and `reporte_gratis` in one transaction; the cap is enforced by the SQLite UPSERT to avoid a stale read/race. Free credits remain separate from paid revenue.
- Existing SQLite databases receive additive columns/table creation for the free-credit feature.
- PBKDF2-HMAC-SHA256 password hashing and legacy plaintext verification/upgrade are retained.
- SQLite parent directory creation, busy timeout, foreign keys and explicit credit-read failures are retained.
- Launcher no longer overrides the user's X11/Wayland display environment.

## Validation run in this workspace

- `javac` compile of `AppConfig`, `ReportEntry`, `DatabaseManager` and `PasswordHasher`: PASS.
- Dependency-free `PasswordHasherSelfTest`: PASS.
- Python SQLite test for free-credit cap, daily reset, atomic report/balance behavior and separation from paid report: PASS.
- `bash -n` for installer, launcher and shell validation scripts: PASS.
- Maven POM XML parse: PASS.
- ZIP integrity: PASS.

## Not complete / cannot be certified yet

- Full JavaFX/Maven build and GUI launch were not run: Maven and JavaFX artifacts are not installed in this execution environment.
- Real media playback, seeking, fullscreen, codec behavior and 64-bit Ubuntu testing have not been performed.
- The legacy `tipo_demo`, `vol_demo`, delayed `time_fs` fullscreen, skin selection/skin BLOB management, font installation and full format editor are not yet implemented in the rewrite.
- There is no sanitized MySQL dump. Therefore no importer has been written or run, and the original `pwd`, `pwd_r`, `pwd_reporte`, `skin`, `historial` and report data cannot be safely migrated/validated.
- The original native `libsigar-x86-linux.so` is 32-bit i386 and must not be loaded into a 64-bit Ubuntu process.

This is a more complete candidate, not a certified drop-in replacement. Keep the original installation and a verified database backup until the remaining items are closed.
