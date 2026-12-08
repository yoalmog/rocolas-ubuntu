# Rockola Ubuntu

Built-in JavaFX + SQLite jukebox application for Ubuntu, designed to run directly against your music/video hard drive without VLC or external `.sql` dumps.

## Features
- **Built-in Audio & Video Player**: Uses JavaFX `MediaPlayer` + `MediaView` (backed by Ubuntu GStreamer) inside the application window.
- **Zero `.sql` Setup**: Automatically creates `~/.rockola-ubuntu/rockola.db` (SQLite) on first launch with `config`, `teclado`, `formatos`, `rescue_coin`, `reporte`, and `historial` tables.
- **Commercial Coin & Credit System**: Tracks credits across restarts (`rescue_coin`), records daily coin/credit totals (`reporte`), and supports archiving/clearing (`historial`).
- **Admin Screens**: Password-protected Config (`F1`) and Reports (`F2`). Default password for both: `1234` (change it inside `F1` Config).

## Ubuntu Setup & Run
```bash
cd RockolaUbuntu
chmod +x install-ubuntu.sh run-ubuntu.sh
./install-ubuntu.sh
./run-ubuntu.sh
```

## Connecting Your Hard Drive
By default, the app scans `/media/VIDEOS/VIDEOX` (or `ROCKOLA_MEDIA_DIR`).
You can either:
1. Symlink your mounted drive folder:
   ```bash
   sudo mkdir -p /media/VIDEOS
   sudo ln -s "/media/$USER/<DRIVE_NAME>/<MUSIC_FOLDER>" /media/VIDEOS/VIDEOX
   ```
2. Or press `F1` (password `1234`) -> **Browse...** to select your mounted hard-drive folder directly.

## Database backup and restore

See `DATABASE_BACKUP_RESTORE_HE.md`. Close Rockola before restoring. Use `python3 scripts/manage-db.py backup` or `python3 scripts/manage-db.py restore <backup-file>`.
