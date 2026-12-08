# Test report – atomic coin accounting and database backups

## Implemented
- Added `DatabaseManager.recordCoinInsertion`, which updates the saved credit balance and daily coin/credit report in one SQLite transaction. A failure rolls back both changes.
- Updated the physical coin insertion flow to update in-memory credits only after persistence succeeds. Free/test pulses persist credits without incrementing physical coin reports.
- Added a SQLite backup/restore utility using SQLite's online backup API, integrity checks, private file permissions, no-overwrite backups, staged restore, and a safety copy of the current database.

## Tests executed in this environment
- `python3 scripts/test-db-backup.py`: PASS. Creates a database, backs it up, changes the live data, restores the backup, verifies restored content, verifies safety backup creation and mode 0600.

## Not executed
- Maven/Java compilation and JavaFX GUI test could not be run in this environment because Maven is not installed.
- Atomic transaction behavior is implemented in JDBC source but still requires Maven/JUnit execution and a failure-injection test on the target environment.
- No MySQL dump/schema was provided, so legacy MySQL data migration is not implemented or claimed.
