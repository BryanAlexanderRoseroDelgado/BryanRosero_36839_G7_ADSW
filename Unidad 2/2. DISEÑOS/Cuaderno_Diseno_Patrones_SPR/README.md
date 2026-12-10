# Cuaderno de Diseño — Patrones de Diseño (Backlog SPR + GI)

Carpeta central con la documentación de diseño orientada a objetos (sin capas arquitectónicas ni infraestructura), diagramas PlantUML, código Java 21 verificable y presentación funcional P.A.R.A. enfocados exclusivamente en los requisitos priorizados de `backlog1G7_v2.xlsx` (segunda versión alineada con los sprints de Jira).

## Patrones implementados (3 patrones sin capas)

- **Adapter** (`RF-040` / `RF-040-1`): Integración con banca móvil y *sandbox* (`ServicioBancario`, `AdaptadorBancoPichincha`, `AdaptadorSandbox`) con idempotencia, *timeout* de 5 s y hasta 2 reintentos.
- **Strategy** (`RF-044` / `RF-044-1`, `RF-044-2`): Generación de los 4 reportes independientes y exportación intercambiable en **PDF** y **Excel** (`GeneradorReportes`, `EstrategiaExportacion`, `ExportacionPDFStrategy`, `ExportacionExcelStrategy`).
- **State** (`RF-038` / `RF-038-1` y regla de `RF-040`, enlazado a `RF-022` y `RF-030`): Ciclo de vida estricto de `Pago` (`pendiente`, `confirmado`, `rechazado`, `reembolsado`) con bloqueo de confirmación sin validación bancaria y liberación de reserva o pedido al expirar a los 15 minutos.

## Contenido

- `SUBIR_NOTEBOOK_DISENO/`: Los 5 PDFs listos para **NotebookLM (Cuaderno 1: Diseño)**.
- `diagramas/`: Código `.puml` y diagramas `.png` compilados.
- `codigo_ejemplo/`: Código Java compilable (`adapter/`, `strategy/`, `state/`).
- `presentacion_G7/`: Presentación Beamer (`presentacion_G7.pdf` y `.tex`).

