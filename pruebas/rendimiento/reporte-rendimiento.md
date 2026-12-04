# REPORTE DE PRUEBAS DE RENDIMIENTO (RNF-001, RNF-002)
## Proyecto de Grado: Sistema de Información para el Consultorio Odontológico Doc Quintero

> Parte del informe de pruebas del Anexo 16. Las demás partes están en `pruebas/rendimiento/`, `pruebas/seguridad/` y `pruebas/aceptacion/`.

## 1. INTRODUCCIÓN Y OBJETIVO

El presente anexo técnico formaliza los resultados de evaluación experimental, pruebas de rendimiento operacional, auditoría de seguridad y validación de aceptación de usuario para el sistema de información web del **Consultorio Odontológico Doc Quintero**.

Las pruebas fueron diseñadas para contrastar de manera cuantitativa el modelo tradicional manual y físico (**AS-IS**) frente a la solución digital implementada (**TO-BE**), validando los objetivos específicos de la investigación y certificando que el sistema satisface los requerimientos no funcionales (RNF) estipulados en la tesis.

---

## 2. PRUEBAS DE RENDIMIENTO Y LATENCIA (BACKEND API REST)

> **Revisión (noviembre de 2026).** La versión anterior de esta sección reportaba un login de 210 ms y otras latencias menores a 300 ms que **no se pueden reproducir con los datos del repositorio**: no corresponden al archivo de resultados de JMeter y contradicen el Anexo de la tesis (p. 47, login de 3.182 ms). Incluía además `GET /api/historia-clinica/{id}`, una ruta que no existe en la API. Esta sección se rehízo **solo con los datos crudos** de `pruebas/rendimiento/resultados_jmeter.jtl`.

### 2.1. Metodología
* **Herramienta:** Apache JMeter 5.6.3, plan `pruebas/rendimiento/plan_pruebas_docquintero.jmx`.
* **Carga:** 5 usuarios concurrentes, *ramp-up* de 5 s, 5 iteraciones por usuario; el plan se ejecutó 3 veces el 19 de octubre de 2026 (75 muestras por operación).
* **Entorno medido:** backend en Render (plan gratuito) y MongoDB Atlas M0, desde la red del equipo de pruebas. Las latencias incluyen la red de internet.
* **Criterio de aceptación (Tabla 1 de la tesis):** tiempo de respuesta ≤ 2,0 s. El plan lo verifica con una aserción de duración de 2.000 ms.
* **Datos descartados, con su motivo:**
  * Primera ejecución (etiquetas `01 - Login`, `02 - Consulta Pacientes`, etc., 100 muestras): 92 respuestas 401 porque el plan no enviaba el token y 8 errores por *timeout* de 10 s durante el arranque en frío de Render. No mide el sistema, sino un plan mal configurado.
  * 25 muestras de historia clínica que apuntaban a `/api/historia-clinica`, ruta inexistente. El plan se corrigió a `/api/historia-clinica/paciente/{id}` y se usaron las 50 muestras restantes.

### 2.2. Resultados

| Operación | Endpoint | Muestras | Mín. (ms) | Media (ms) | Mediana (ms) | P95 (ms) | Máx. (ms) | Respuestas ≤ 2 s | ¿Cumple ≤ 2 s? |
|---|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Login | `POST /api/auth/login` | 75 | 1.462 | **3.175** | 3.197 | 4.299 | 7.224 | 6,7 % | **NO** |
| Búsqueda de pacientes | `GET /api/pacientes?q=` | 75 | 202 | 909 | 800 | 1.705 | 4.475 | 96,0 % | Sí en P95 |
| Agenda por rango | `GET /api/citas/rango` | 75 | 202 | 824 | 699 | 1.702 | 4.601 | 97,3 % | Sí en P95 |
| Historia clínica | `GET /api/historia-clinica/paciente/{id}` | 50 | 296 | 852 | 798 | 1.694 | 4.702 | 98,0 % | Sí en P95 |

Todas las respuestas medidas fueron HTTP 200.

### 2.3. Análisis
* **El login no cumple el requisito de 2 s:** 70 de 75 intentos lo superaron. La causa principal es la verificación de la contraseña con BCrypt (diseñada para ser costosa) sobre la CPU compartida del plan gratuito de Render, más la latencia de red.
* Las consultas cumplen en el percentil 95, pero tienen picos de hasta 4,7 s que coinciden con la carga concurrente sobre la misma instancia gratuita.
* **No se debe cambiar el requisito después de medir.** La tesis pasó el umbral de 2 s a 3 s tras las pruebas (Anexos p. 11). Si se ajusta, debe declararse como un cambio con su justificación, y el resultado de esta medición sigue siendo "no cumple" frente al requisito original.
* **La causa es la infraestructura, no el código:** el mismo código y el mismo plan en un despliegue local responden en milisegundos (sección 2.4).

### 2.4. Medición en despliegue local (28 de noviembre de 2026)

Se repitió el **mismo plan** (`pruebas/rendimiento/plan_pruebas_docquintero.jmx`, 5 usuarios concurrentes, 75 muestras por operación) contra un despliegue local, que es la modalidad de despliegue comprometida en la carta (Anexos p. 30).

* **Equipo:** AMD Ryzen 7 5700X (8 núcleos, 16 hilos), 16 GB de RAM, Windows 11. Backend (Java 17, el mismo *jar* del repositorio) y MongoDB 8.0.9 en el mismo equipo.
* **Datos:** base aislada `docquintero_perf`, creada con `database/init-mongo.js`, más un paciente con historia clínica creado por la API.
* **Comando:**
  ```bash
  jmeter -n -t pruebas/rendimiento/plan_pruebas_docquintero.jmx -l pruebas/rendimiento/resultados_jmeter_local.jtl \
    -JHOST=localhost -JPROTOCOL=http -JPORT=8081 -JEMAIL=admin@docquintero.com -JPASSWORD=*** \
    -JPACIENTE_ID=<id> -JLOOPS=15
  ```
* **Datos crudos:** `pruebas/rendimiento/resultados_jmeter_local.jtl` (300 muestras, 0 errores).

| Operación | Muestras | Mín. (ms) | Media (ms) | Mediana (ms) | P95 (ms) | Máx. (ms) | Respuestas ≤ 2 s | ¿Cumple ≤ 2 s? |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Login | 75 | 54 | **58** | 57 | 63 | 85 | 100 % | **Sí** |
| Búsqueda de pacientes | 75 | 3 | 6 | 5 | 9 | 28 | 100 % | **Sí** |
| Agenda por rango | 75 | 2 | 5 | 5 | 9 | 16 | 100 % | **Sí** |
| Historia clínica | 75 | 2 | 5 | 5 | 9 | 11 | 100 % | **Sí** |

**Lectura correcta de ambas mediciones:**
* **En despliegue local**, el sistema cumple el requisito de 2 s con amplio margen en todas las operaciones, login incluido. No hay latencia de red porque backend, base y JMeter están en el mismo equipo. En la red del consultorio se sumará la latencia de la LAN, normalmente de pocos milisegundos.
* **En la nube gratuita** (Render + Atlas M0), el login no cumple (3,2 s). Si el consultorio usa ese despliegue, se necesita una instancia con CPU dedicada y volver a medir.
* El requisito se mantiene en **2 s**. No hace falta rebajarlo a 3 s.

---

### 2.5. Medición sobre la versión con CSFLE y modelo del Anexo 8 (30/11/2026)

Medición repetida sobre la versión actual del sistema (cifrado MongoDB CSFLE, modelo de documentos del Anexo 8 y filtro anti-inyección NoSQL), en el **entorno local previsto** por el RNF-001: backend y MongoDB en el mismo equipo. Plan [`plan_pruebas_docquintero.jmx`](plan_pruebas_docquintero.jmx) con **5 usuarios concurrentes** (RNF-002) y 15 iteraciones cada uno, sobre datos de demostración. Datos crudos en [`resultados_jmeter_local_v2.jtl`](resultados_jmeter_local_v2.jtl).

```
jmeter -n -t pruebas/rendimiento/plan_pruebas_docquintero.jmx -JHOST=localhost -JPORT=8080 -JPROTOCOL=http \
       -JEMAIL=<correo> -JPASSWORD=<contraseña> -JPACIENTE_ID=<id> -JLOOPS=15 -l pruebas/rendimiento/resultados_jmeter_local_v2.jtl
```

| Operación | Muestras | Promedio (ms) | P95 (ms) | Máximo (ms) | Dentro de 2 s | Errores |
|---|---:|---:|---:|---:|---:|---:|
| 01 - Login de Usuario | 75 | 55 | 57 | 79 | 100 % | 0 |
| 02 - Consulta de Pacientes | 75 | 5 | 6 | 10 | 100 % | 0 |
| 03 - Disponibilidad de Agenda | 75 | 3 | 4 | 5 | 100 % | 0 |
| 04 - Consulta de Historia Clinica | 75 | 4 | 5 | 7 | 100 % | 0 |
| **Total** | **300** | **17** | **55** | **79** | **100 %** | **0** |

**Resultado:** con 5 usuarios concurrentes todas las operaciones respondieron en menos de 2 segundos, con 0 errores. Se cumplen el compromiso de la carta de acuerdo (≤ 2 s) y el RNF-001 (≤ 3 s), en el entorno local donde se despliega el sistema (Anexo 10). Como el plan corre en el mismo equipo que el backend, la medición no incluye latencia de red. En la red local del consultorio esa latencia es de pocos milisegundos. La medición en el plan gratuito de Render (sección 2.2) no corresponde al entorno de despliegue del consultorio.
