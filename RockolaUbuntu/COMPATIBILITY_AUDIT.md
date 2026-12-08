# RockolasPeru original → RockolaUbuntu compatibility audit

Audit basis:
- Original executable: `RockolasPeru.jar` (2015-02-25 manifest, main class `Interfaces.Loading`)
- Original libraries: `lib.zip`
- Ubuntu source: this project (`RockolaUbuntu`)

This is a bytecode/API and resource audit of the supplied original JAR. The original JAR contains compiled, obfuscated classes rather than source code, so behavior can be mapped from class APIs, SQL strings, UI strings, resources and bytecode, but not every edge case can be proven without running the original application against its original MySQL database and media collection.

## Original application inventory

| Original class / resource | Role established from class hierarchy and names |
|---|---|
| `Interfaces.Loading` | Swing startup/loading window and application entry point |
| `Interfaces.Form1` | Main jukebox window; media lists, playback, coin/credit and database operations |
| `Interfaces.Config` | Configuration UI, keyboard setup, format management, skins, password changes |
| `Interfaces.Pwd` | Password gate |
| `Interfaces.Form2` | Separate report window |
| `Interfaces.FullScreen` | Full-screen playback window |
| `Interfaces.Reproductor` | Playback window |
| `Recursos/skin/*`, `Recursos/skin/imgs/*` | Original UI skins and artwork |
| `Recursos/sound/Coin.wav`, `Enter.wav` | Coin and selection sound effects |

The original JAR's manifest names `Interfaces.Loading` as `Main-Class`. The original app is Swing/AWT-based and compiled for Java class-file version 51 (Java 7).

## Original database contract discovered in bytecode

The original application references these tables and columns:

- `config`: `cant_credit`, `tipo_demo`, `vol_demo`, `install_font`, `pwd_reporte`, `full_screen`, `time_fs`, `cred_gratis_puls`, `cred_gratis_dia`, `skin`, `pwd`, `pwd_r`
- `teclado`: `key_left`, `key_right`, `key_up`, `key_down`, `key_play`, `key_coin`, `key_delete`, `key_reporte`, `key_config`, `key_credgratis`
- `formatos`: `formato`, `tipo`, `estado`
- `rescue_coin`: `coin`
- `reporte`: `dia`, `cantidad`, `creditos`
- `reporte_gratis`: `dia`, `cantidad`, `creditos`
- `skin`: `nombre`, `tamano`, `datos`
- `historial`: insertions are present; exact column names were not established from the inspected SQL strings.

The current Ubuntu schema contains equivalents for the main credit balance, commercial report, keyboard mappings and basic media-format enablement. It does **not yet** implement the full legacy contract for `reporte_gratis`, `skin`, the original demo settings, delayed full-screen settings, font installation, or the original three password columns. Its `formatos` table uses `ext/tipo/enabled` rather than the original `formato/tipo/estado` names.

## Original playback and native dependencies

Bytecode in original classes `b.a`, `b.c` and `b.e` invokes the external `cvlc` executable and uses VLC remote-control options, including `--play-and-exit` and `--no-video-title-show`. The original class files also reference Commons IO, Commons Codec and Hyperic SIGAR. The supplied `libsigar-x86-linux.so` is an **ELF 32-bit i386** library; it is not suitable as a native dependency for a normal 64-bit Ubuntu installation.

The Ubuntu rewrite instead uses JavaFX Media and FFmpeg transcoding. This is a different playback implementation, not a byte-for-byte replacement of the original VLC integration. The supplied install script installs FFmpeg/GStreamer but did not previously install VLC. The old MySQL Connector/J 5.1.30 and Swing-specific `AbsoluteLayout.jar` are not used by the current SQLite/JavaFX project.

## Compatibility matrix

| Capability | Ubuntu status | Notes |
|---|---|---|
| Browse media folders and tracks | Implemented | Scans configured media path |
| Search media | Implemented | Search by title/folder |
| Queue, play, pause, seek, skip | Implemented | JavaFX MediaPlayer implementation |
| Paid coin → credits and commercial daily report | Implemented | Atomic SQLite transaction added |
| Persist remaining credits | Implemented | SQLite `rescue_coin` equivalent |
| Config/report password gates | Implemented | PBKDF2 for new passwords; legacy plaintext accepted and now upgraded after successful authentication |
| Configurable arcade keys | Partial | All ten mappings are stored; up/down and left/right navigation are now wired. Original key-capture UI and reserved-key validation are not fully replicated |
| Full-screen playback | Partial | Full-screen stage mode exists; original delayed/inactivity activation is not replicated |
| Idle demo | Partial | Idle timer exists; original `tipo_demo` and separate `vol_demo` behavior are not replicated |
| Free-credit pulse | Implemented with configured limits | Per-pulse credits, daily cap and separate `reporte_gratis` accounting are stored atomically with the balance; daily cap defaults to disabled until configured |
| Format management | Partial | Enabled formats are read; original add/remove/edit UI is not replicated |
| Skins | Not implemented | Original skin table/resources are not connected to the JavaFX UI |
| Font installation option | Not implemented | Original `install_font` setting is not replicated |
| Original MySQL data migration | Not implemented | No MySQL dump or database credentials were supplied; the Ubuntu app initializes a separate SQLite DB |

## Required before declaring full compatibility

1. Implement legacy demo type/volume, delayed full-screen, skin selection and full format-management UI.
2. Decide and test the exact mapping for all legacy password fields (`pwd`, `pwd_r`, `pwd_reporte`) before importing credentials.
3. Build a one-time MySQL-to-SQLite importer and validate it against a real, backed-up legacy database dump.
4. Test representative original audio/video files on 64-bit Ubuntu, including codecs that require FFmpeg/GStreamer; compare playback, seeking, full-screen and queue behavior.
5. Run a full Maven build and GUI smoke test on the target Ubuntu release.

No original database was modified during this audit. No MySQL migration has been attempted.
