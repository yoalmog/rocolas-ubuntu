#!/usr/bin/env python3
"""Create and restore verified SQLite backups for Rockola."""
import argparse, os, sqlite3, sys, tempfile
from pathlib import Path
from datetime import datetime
DEFAULT_DB=Path.home()/'.rockola-ubuntu'/'rockola.db'
def check(path):
    with sqlite3.connect(f'file:{path}?mode=ro',uri=True) as db: result=db.execute('PRAGMA integrity_check').fetchone()
    if not result or result[0]!='ok': raise RuntimeError(f'SQLite integrity_check: {result}')
def backup(src,dst):
    src,dst=Path(src).expanduser().resolve(),Path(dst).expanduser().resolve()
    if not src.is_file(): raise FileNotFoundError(src)
    if src==dst: raise ValueError('Backup destination must differ from database')
    dst.parent.mkdir(parents=True,exist_ok=True)
    if dst.exists(): raise FileExistsError(f'Refusing to overwrite {dst}')
    with sqlite3.connect(src) as a,sqlite3.connect(dst) as b:a.backup(b)
    os.chmod(dst,0o600);check(dst);print(f'Backup verified: {dst}')
def restore(src,dst):
    src,dst=Path(src).expanduser().resolve(),Path(dst).expanduser().resolve()
    if not src.is_file():raise FileNotFoundError(src)
    if src==dst:raise ValueError('Restore source must differ from database')
    check(src);dst.parent.mkdir(parents=True,exist_ok=True)
    fd,name=tempfile.mkstemp(prefix=dst.name+'.restore-',dir=dst.parent);os.close(fd);tmp=Path(name)
    try:
        with sqlite3.connect(src) as a,sqlite3.connect(tmp) as b:a.backup(b)
        check(tmp);os.chmod(tmp,0o600)
        if dst.exists():backup(dst,dst.with_name(dst.name+'.before-restore-'+datetime.now().strftime('%Y%m%d-%H%M%S')+'.bak'))
        os.replace(tmp,dst);print(f'Restore verified: {dst}')
    finally:
        if tmp.exists():tmp.unlink()
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--database',type=Path,default=DEFAULT_DB);sp=p.add_subparsers(dest='action',required=True)
    b=sp.add_parser('backup');b.add_argument('destination',nargs='?',type=Path)
    r=sp.add_parser('restore');r.add_argument('source',type=Path);a=p.parse_args()
    try:
        if a.action=='backup':backup(a.database,a.destination or a.database.with_name('rockola-'+datetime.now().strftime('%Y%m%d-%H%M%S')+'.sqlite'))
        else:print('Close Rockola before restoring.',file=sys.stderr);restore(a.source,a.database)
        return 0
    except Exception as e:print(f'ERROR: {e}',file=sys.stderr);return 1
if __name__=='__main__':raise SystemExit(main())
