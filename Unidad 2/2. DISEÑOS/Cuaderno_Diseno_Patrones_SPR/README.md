# Cuaderno de Diseño — Patrones de Diseño (Proyecto SPR + GI)

Carpeta central con la documentación de diseño orientada a objetos (sin capas arquitectónicas ni infraestructura), diagramas PlantUML, código Java verificable y presentación funcional P.A.R.A. para el **Sistema de Pedidos y Reservas para Canchas Don Pepito (SPR) + Gestión de Ingresos (GI)**.

## Contenido principal

- `SUBIR_NOTEBOOK_DISENO/`: Los 5 PDFs listos para cargar en **NotebookLM (Cuaderno 1: Diseño)**:
  1. `01_SRS_G2_SRS29148_30719.pdf` — SRS v4.0 original.
  2. `02_Propuesta_Patrones_Justificada_SRS.pdf` — Propuesta maestra justificada con requisitos RF/RNF.
  3. `03_Patron1_Adapter.pdf` — **Adapter** (`RF-040`, `RF-041`, `RNF-009`, `RNF-013`, `RNF-020`).
  4. `04_Patron2_Observer.pdf` — **Observer** (`RF-032`, `RNF-011`, `RF-011`, `RNF-012`, excluyendo `RF-020`).
  5. `05_Patron3_State.pdf` — **State** (`RF-034`, `RF-035`, `RF-037`).
- `diagramas/`: Código fuente `.puml` y diagramas `.png` compilados de cada patrón.
- `codigo_ejemplo/`: Clases Java 21 compilables por paquete (`adapter/`, `observer/`, `state/`).
- `presentacion_G7/`: Presentación Beamer (`presentacion_G7.pdf` y `.tex`) enfocada en implementación funcional desde P.A.R.A.
