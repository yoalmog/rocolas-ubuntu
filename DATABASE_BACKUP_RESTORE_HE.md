# גיבוי ושחזור מסד הנתונים

מסד SQLite של האפליקציה נמצא ב־`~/.rockola-ubuntu/rockola.db`.

## גיבוי
סגרו את Rockola והריצו:

```bash
python3 scripts/manage-db.py backup
```

אפשר לציין יעד: `python3 scripts/manage-db.py backup "$HOME/Backups/rockola.sqlite"`.
הכלי משתמש ב־SQLite Backup API, בודק `PRAGMA integrity_check`, שומר הרשאות `0600` ומסרב לדרוס קובץ קיים.

## שחזור
סגרו את Rockola ואז הריצו:

```bash
python3 scripts/manage-db.py restore "$HOME/Backups/rockola.sqlite"
```

לפני ההחלפה נוצר גיבוי בטיחותי של המסד הנוכחי. המסד המשוחזר נכתב לקובץ זמני, נבדק, ואז מוחלף אטומית.

הגיבוי כולל את נתוני SQLite בלבד. קובצי מוזיקה/וידאו, גופנים ומדיה חיצונית יש לגבות בנפרד.
