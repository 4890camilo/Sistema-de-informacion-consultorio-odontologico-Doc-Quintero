#!/usr/bin/env python3

import csv
import os
import statistics

AQUI = os.path.dirname(os.path.abspath(__file__))
filas = [f for f in csv.DictReader(open(os.path.join(AQUI, 'hoja-cronometraje.csv'), encoding='utf-8'))
         if f.get('segundos', '').strip()]
if not filas:
    raise SystemExit('La hoja de cronometraje no tiene mediciones todavía.')

datos = {}
for f in filas:
    datos.setdefault((f['tarea'], f['proceso']), {}).setdefault(f['metodo'].strip().upper(), []).append(float(f['segundos']))

lineas = ['# Resultados del cronometraje — validación de la versión final', '',
          f'Fuente: `hoja-cronometraje.csv` ({len(filas)} mediciones, valores tal como se registraron).', '',
          '| Tarea | Proceso | Método | n | Promedio (s) | Mediana (s) | Mínimo (s) | Máximo (s) |',
          '|---|---|---|---:|---:|---:|---:|---:|']
reducciones = []
for (tarea, proceso), metodos in sorted(datos.items()):
    for metodo in ('PAPEL', 'SISTEMA'):
        v = metodos.get(metodo, [])
        if v:
            lineas.append(f'| {tarea} | {proceso} | {metodo.capitalize()} | {len(v)} | {statistics.mean(v):.1f} | '
                          f'{statistics.median(v):.1f} | {min(v):.0f} | {max(v):.0f} |')
    if metodos.get('PAPEL') and metodos.get('SISTEMA'):
        a, b = statistics.mean(metodos['PAPEL']), statistics.mean(metodos['SISTEMA'])
        reducciones.append(f'| {tarea} | {proceso} | {a:.1f} | {b:.1f} | {100 * (a - b) / a:.1f} % |')

lineas += ['', '## Reducción del tiempo promedio (papel → sistema)', '',
           '| Tarea | Proceso | Papel (s) | Sistema (s) | Reducción |', '|---|---|---:|---:|---:|'] + reducciones
open(os.path.join(AQUI, 'resultados-cronometraje.md'), 'w', encoding='utf-8').write('\n'.join(lineas) + '\n')
print('\n'.join(lineas))
