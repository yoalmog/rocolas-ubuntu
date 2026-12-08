import importlib.util,sqlite3,tempfile
from pathlib import Path
p=Path(__file__).with_name('manage-db.py');sp=importlib.util.spec_from_file_location('m',p);m=importlib.util.module_from_spec(sp);sp.loader.exec_module(m)
with tempfile.TemporaryDirectory() as td:
 d=Path(td);live=d/'live.db';bak=d/'backup.sqlite'
 with sqlite3.connect(live) as c:c.execute('CREATE TABLE t(v TEXT)');c.execute("INSERT INTO t VALUES('old')")
 m.backup(live,bak)
 with sqlite3.connect(live) as c:c.execute("UPDATE t SET v='new'")
 m.restore(bak,live)
 with sqlite3.connect(live) as c:assert c.execute('SELECT v FROM t').fetchone()[0]=='old'
 assert list(d.glob('live.db.before-restore-*.bak'));assert bak.stat().st_mode&0o777==0o600
print('Database backup/restore tests: PASS')
