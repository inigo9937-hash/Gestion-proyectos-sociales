# Senda M&E — Gestión de proyectos sociales

> **Software y plantilla Excel para gestionar proyectos sociales**: plataforma móvil
> *offline-first* de seguimiento y evaluación (M&E), marco lógico, ética de priorización,
> gestión financiera para ONG y seguridad.

**Senda M&E** es una plataforma de gestión para organizaciones sociales (educación, salud,
medios de vida, agua y otras). Está diseñada como **multi-organización y configurable**: el
esquema, las reglas y los resultados críticos son comunes, y cada organización define su
marco lógico, sus indicadores, sus formularios y su política de priorización. El repositorio
incluye la **aplicación Android** (Kotlin + Jetpack Compose + Room) y una **plantilla Excel
multihoja** que se puede importar, visualizar y exportar desde la propia app.

---

## Índice

- [Qué incluye el repositorio](#qué-incluye-el-repositorio)
- [Módulos funcionales](#módulos-funcionales)
- [Ética y priorización](#ética-y-priorización)
- [La guía Atlas: 6 pilares](#la-guía-atlas-6-pilares)
- [La plantilla Excel](#la-plantilla-excel)
- [Modelo de datos](#modelo-de-datos)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Puesta en marcha](#puesta-en-marcha)
- [Tests](#tests)
- [Stack tecnológico](#stack-tecnológico)

---

## Qué incluye el repositorio

| Artefacto | Descripción |
|---|---|
| **`app/`** | Aplicación Android de Senda M&E (módulos de proyectos, campo, indicadores, finanzas, marketing, I+D+i y seguridad). |
| **`public/assets/aistudio/`** | Prototipo web exportado (React + TSX) con los *workbenches* de la guía Atlas y la **especificación completa de la plataforma** (documento de diseño de 10 partes). |
| **Plantilla Excel** | Libro de trabajo multihoja (18 hojas) incluido como `res/raw/plataforma_completa.csv`, importable/exportable como **XLSX** o CSV desde la app. |

## Módulos funcionales

- **Proyectos y cartera** — organización activa, proyectos con fase, región, sector,
  beneficiarios, puntuación de necesidad y barreras, coste por beneficiario y cobertura.
- **Marco lógico y cadena de causalidad** — nodos jerárquicos `META → PROPÓSITO →
  RESULTADO → ACTIVIDAD` con medios de verificación, indicadores por tipo (Insumo, Proceso,
  Producto, Resultado, Impacto, Sostenibilidad), mediciones, alertas y proxies de impacto.
- **Ética de priorización** — motor de priorización con reglas explícitas y versionadas
  (ver más abajo).
- **Trabajo de campo** — formularios dinámicos configurables, registros de campo,
  consentimientos granulares, apelaciones, repositorio documental de evidencias y
  **portal de derechos** del participante (acceso, portabilidad y borrado de datos).
- **Finanzas para ONG** — subvenciones (*grants*), asignaciones presupuestarias, gastos con
  ciclo de vida `Comprometido → Devengado → Pagado` (+ `Anulado`) e indicadores financieros
  (presupuesto frente a gasto en tiempo real).
- **Marketing y fundraising** — planificación de difusión, canales, visibilidad por criterios
  y captación de socios y alianzas RSC.
- **I+D+i social** — hipótesis verificables, madurez Oslo (1–5) y cartera de pilotos con
  aprendizaje conservado aunque el piloto se descarte.
- **Seguridad y roles** — 5 roles con permisos granulares, **MFA para datos personales**,
  controles de seguridad evaluables y registro de auditoría de accesos.
- **Offline-first con sincronización** — *outbox* de sincronización con estados
  (`Pendiente`, `Sincronizando`, `Sincronizado`, `En conflicto`, `Backoff 5xx`, `Rechazado
  4xx`), modos de sincronización (Híbrida, Push por lotes, Pull por cursor delta) y
  políticas de resolución de conflictos (matriz por tipo de dato, LWW, servidor, revisión
  manual).
- **Libro de trabajo Excel** — visor móvil, importación (XLSX/CSV o pegado de hojas) y
  exportación a XLSX con **parser y exportador OpenXML propios** (sin Apache POI), con
  generación de un libro completo por proyecto y compartición vía intención del sistema.

## Ética y priorización

Un eje central de Senda M&E es la **postura ética explícita y auditable** ante la pregunta
«cuando no alcanza para todos, ¿quién queda sin atender?». La plataforma modela cuatro
marcos y cada organización fija su política como **versión aprobada, con historial**:

| Marco | Prioriza | Énfasis en el software |
|---|---|---|
| **Postura Recomendada** (predeterminada) | A los más difíciles de alcanzar, en proporción a sus barreras, sin coercionar ni excluir por diseño | Piso de cobertura + derechos como restricción + eficiencia como restricción |
| **Utilitario** | Máximo impacto por euro | Coste-efectividad, autoservicio, escala |
| **Igualitario (Rawls)** | Al grupo peor situado | Brechas de cobertura, diseño desde los márgenes, apelación |
| **Libertario** | La elección de participantes y comunidades | Minimización de datos, consentimiento, portabilidad, gobernanza |

La política versionada (`PolicyVersion`) registra **pesos de necesidad y barreras**, **piso
de cobertura** y **tope de coste marginal**: superar el tope dispara revisión del comité,
nunca una exclusión automática. Necesidad y barreras se puntúan por separado («difícil de
alcanzar» describe al sistema de entrega, no a las personas), y toda decisión admite
**apelación y revisión humana**.

## La guía Atlas: 6 pilares

El módulo **Atlas** guía la gestión completa del proyecto en seis pilares con *workbenches*
de trabajo, checklists, recursos, plantillas y dossier exportable:

| # | Pilar | Contenido |
|---|---|---|
| 00 | **Sensibilización y Voluntariado** | Fase previa: legitimidad comunitaria, lucha contra el estigma y voluntariado conforme a la Ley 45/2015. |
| 01 | **Intervención Técnica** | Árbol de problemas, Enfoque de Marco Lógico (EML), SMART y ciclo de 4 fases. |
| 02 | **Recursos, Finanzas y Subvenciones** | Presupuesto por actividades, coste real del equipo, cofinanciación y convocatorias públicas españolas. |
| 03 | **Marketing y Fundraising** | Difusión dual, visibilidad por criterios, base de socios recurrentes y alianzas RSC. |
| 04 | **Dirección y Gobernanza** | Niveles de decisión, control proactivo, actores y rendición de cuentas. |
| 05 | **I+D+i Social** | Hipótesis verificable, madurez Oslo (1–5) y cartera de pilotos. |

## La plantilla Excel

El libro de trabajo incluido (`plataforma_completa.csv`, importable/exportable como XLSX)
recorre la especificación completa de la plataforma en **18 hojas**:

| Hoja | Hoja |
|---|---|
| 01 · Portada | 10 · Requisitos |
| 02 · Resumen (indicadores y gráficos) | 11 · Subvenciones |
| 03 · Ética y priorización | 12 · Presupuesto |
| 04 · Cadena de causalidad | 13 · Gastos |
| 05 · Marco Lógico | 14 · Entidades |
| 06 · Resultados críticos | 15 · Offline y sincronización |
| 07 · Indicadores | 16 · Seguridad |
| 08 · Proxies | 17 · Flujo de datos |
| 09 · Riesgos y supuestos | 18 · Listas |

La app puede **importar** cualquier libro (XLSX/CSV), **visualizarlo** en el visor móvil de
hojas, **exportar** un libro por proyecto y **compartirlo** por intención del sistema.

## Modelo de datos

Persistencia local con **Room** (offline-first), multi-organización:

| Entidad | Contenido |
|---|---|
| `organizations`, `projects` | Organizaciones y cartera de proyectos |
| `policy_versions` | Políticas éticas de priorización versionadas |
| `logical_nodes` | Árbol del marco lógico (META/PROPÓSITO/RESULTADO/ACTIVIDAD) |
| `indicators`, `measurements`, `alerts` | Indicadores, mediciones y alertas |
| `dynamic_form_fields`, `field_records` | Formularios dinámicos y captura de campo |
| `consents`, `appeals`, `document_evidence` | Consentimientos, apelaciones y evidencias |
| `grants`, `budget_allocations`, `expenses` | Subvenciones, presupuesto y gastos |
| `sync_outbox` | Cola de sincronización offline |
| `security_controls`, `audit_logs` | Controles de seguridad y auditoría |
| `atlas_workspaces` | Estado del workspace Atlas por proyecto (JSON) |

## Arquitectura

```
UI (Compose + Navigation)  →  SendaViewModel (StateFlow)  →  SendaRepository  →  Room (SQLite)
                                                                          ↘  XlsxWorkbookParser / Exporter
```

- **`data/Entities`** — modelo relacional completo (enums de dominio: marcos éticos, roles,
  estados financieros, modos de sincronización…).
- **`data/SendaDao` / `SendaDatabase`** — acceso reactivo con `Flow` y persistencia Room.
- **`data/SeedData`** — siembra inicial desde el libro `plataforma_completa.csv`.
- **`data/XlsxWorkbookParser` / `XlsxWorkbookExporter`** — lectura/escritura de libros
  XLSX (OpenXML) y CSV implementadas desde cero, con exportación por proyecto y
  compartición vía `Intent`.
- **`data/AtlasModels`** — dominio de la guía Atlas (pilares, módulos, checklists, recursos,
  financiación, gobernanza) con métricas derivadas y exportación de kits.
- **`ui/screens`** — Proyectos/Impacto (Atlas, Marco y Causalidad, Ética), Campo, Indicadores,
  Marketing, Finanzas, I+D+i y Seguridad.

## Estructura del proyecto

```
Gestion-proyectos-sociales/
├── app/
│   ├── build.gradle.kts              # Módulo de la app (SDK 24–36, Compose, Room)
│   └── src/
│       ├── main/java/com/example/
│       │   ├── MainActivity.kt       # Entry point + navegación por pestañas
│       │   ├── data/
│       │   │   ├── Entities.kt       # Modelo de datos (Room) y enums de dominio
│       │   │   ├── SendaDao.kt / SendaDatabase.kt / SendaRepository.kt
│       │   │   ├── SeedData.kt       # Siembra desde el libro de trabajo
│       │   │   ├── XlsxWorkbookParser.kt / XlsxWorkbookExporter.kt
│       │   │   └── AtlasModels.kt    # Dominio de la guía Atlas
│       │   └── ui/
│       │       ├── SendaViewModel.kt # Estado global (MVVM)
│       │       ├── screens/          # Impacto, Campo, Indicadores, Marketing, Finanzas, I+D+i, Seguridad
│       │       ├── components/       # Atlas (workbenches, dossier, guía), XLSX, manual de lectura fácil
│       │       └── theme/            # Color, Theme, Type (Material 3)
│       ├── main/res/raw/plataforma_completa.csv   # Plantilla Excel (18 hojas)
│       ├── test/                     # Tests unitarios (JUnit, Robolectric)
│       └── androidTest/              # Tests instrumentados (Espresso, Compose UI)
├── public/assets/aistudio/           # Prototipo web (React/TSX) + especificación completa
│   ├── especificacion-plataforma_*.md
│   └── plataforma-seguimiento-evaluacion-completo_*.csv
├── gradle/libs.versions.toml         # Catálogo de versiones
├── metadata.json                     # Metadatos del proyecto (AI Studio)
├── .env.example                      # Variables de entorno
└── build.gradle.kts / settings.gradle.kts
```

## Puesta en marcha

### Requisitos

- **Android Studio** (Hedgehog o superior recomendado) con **JDK 11+**
- Dispositivo o emulador con **Android 7.0 (API 24)** o superior

### 1. Clonar el repositorio

```bash
git clone https://github.com/inigo9937-hash/Gestion-proyectos-sociales.git
cd Gestion-proyectos-sociales
```

### 2. Compilar y ejecutar

Abre el proyecto en Android Studio (o usa la línea de comandos):

```bash
./gradlew assembleDebug      # compilar
./gradlew installDebug       # instalar en el dispositivo/emulador
```

> La app es **offline-first**: no requiere servidor ni cuentas para funcionar. La
> sincronización (push/pull, resolución de conflictos) está modelada en el *outbox* y lista
> para conectarse a un backend cuando tu organización lo defina.

> **Nota sobre firmas:** la configuración de *signing* del `build.gradle.kts` está pensada
> para entornos de AI Studio (keystore de subida vía variables de entorno
> `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`). Para desarrollo local basta con la
> variante `debug`, ya configurada.

## Tests

- **Tests unitarios** — JUnit + Robolectric + `kotlinx-coroutines-test`:

  ```bash
  ./gradlew testDebugUnitTest
  ```

- **Tests instrumentados** — Espresso y Compose UI Testing (requieren dispositivo/emulador):

  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose, Material 3, Navigation por pestañas |
| Arquitectura | MVVM, Kotlin Coroutines, Flow/StateFlow |
| Persistencia | Room (KSP), offline-first con outbox de sincronización |
| Excel | Parser y exportador XLSX/CSV propios (OpenXML, sin POI) |
| Tipografías | Plus Jakarta Sans, Lora, JetBrains Mono |
| Build | Gradle (Kotlin DSL), Version Catalog, Secrets Plugin, Google Services Plugin |
| Tests | JUnit, Robolectric, Espresso, Compose UI Test |

---

*Software y plantilla Excel para gestionar proyectos sociales — seguimiento y evaluación,
marco lógico, ética de priorización, finanzas ONG y seguridad.*
