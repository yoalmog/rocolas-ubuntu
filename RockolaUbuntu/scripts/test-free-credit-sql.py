#!/usr/bin/env python3
"""SQLite integration check for the atomic free-credit quota/report SQL contract."""
import sqlite3

con = sqlite3.connect(':memory:')
con.executescript('''
CREATE TABLE rescue_coin (id INTEGER PRIMARY KEY CHECK(id=1), coin INTEGER NOT NULL DEFAULT 0);
INSERT INTO rescue_coin(id, coin) VALUES (1, 0);
CREATE TABLE reporte_gratis (dia TEXT PRIMARY KEY, cantidad INTEGER NOT NULL DEFAULT 0, creditos INTEGER NOT NULL DEFAULT 0);
CREATE TABLE reporte (dia TEXT PRIMARY KEY, cantidad INTEGER NOT NULL DEFAULT 0, creditos INTEGER NOT NULL DEFAULT 0);
''')

def grant(day, amount, limit):
    if limit == 0 or amount > limit:
        return False
    con.execute('BEGIN IMMEDIATE')
    try:
        cur = con.execute('''
            INSERT INTO reporte_gratis(dia,cantidad,creditos) VALUES(?,?,?)
            ON CONFLICT(dia) DO UPDATE SET
              cantidad = cantidad + excluded.cantidad,
              creditos = creditos + excluded.creditos
            WHERE reporte_gratis.cantidad + excluded.cantidad <= ?
        ''', (day, amount, amount, limit))
        if cur.rowcount != 1:
            con.rollback()
            return False
        con.execute('UPDATE rescue_coin SET coin=coin+? WHERE id=1', (amount,))
        con.commit()
        return True
    except Exception:
        con.rollback()
        raise

assert grant('2026-12-08', 2, 5)
assert grant('2026-12-08', 2, 5)
assert not grant('2026-12-08', 2, 5)  # would exceed cap
assert not grant('2026-12-08', 1, 0)  # disabled
assert con.execute('SELECT coin FROM rescue_coin').fetchone()[0] == 4
assert con.execute('SELECT cantidad,creditos FROM reporte_gratis').fetchone() == (4, 4)
assert con.execute('SELECT COUNT(*) FROM reporte').fetchone()[0] == 0  # free credits never enter paid report
assert grant('2026-12-09', 1, 5)  # next day resets quota
assert con.execute('SELECT coin FROM rescue_coin').fetchone()[0] == 5
print('FreeCreditSqlSelfTest: PASS')
