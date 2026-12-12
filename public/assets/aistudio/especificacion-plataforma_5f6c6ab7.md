# Especificación: plataforma de seguimiento y evaluación de proyectos sociales

Documento de diseño consolidado de las diez partes. El proyecto es la propia plataforma de gestión, que sirve a cualquier proyecto social (educación, salud, medios de vida, agua y otros). Por eso el diseño es multi-organización y configurable: el esquema, las reglas y los resultados críticos son comunes, y cada organización define su marco lógico, sus indicadores, sus formularios y su política de priorización.

## Índice

1. Postura ética y priorización
2. Cadena de causalidad
3. Modelo de datos del marco lógico
4. Resultados críticos e indicadores
5. Requisitos funcionales
6. Módulo financiero
7. Capa de datos offline-first
8. Reglas de sincronización
9. Seguridad y privacidad
10. Flujo operativo de datos

## 1. Postura ética y priorización

### 1.1 Punto de partida

- “Difícil de alcanzar” describe al sistema de entrega, no a las personas: un registro que exige documento de identidad, smartphone y lectura en español fabrica a los difíciles de alcanzar.
- “Difícil de alcanzar” no es lo mismo que “más necesitado”. Son dos ejes (necesidad y barreras) y se miden por separado.
- La pregunta moral es: cuando no alcanza para todos, ¿quién queda sin atender y qué se sacrifica: volumen, costo, velocidad o autonomía?

### 1.2 Los tres marcos

| Marco | Prioriza | Criterio | Punto ciego | Énfasis en el software |
|---|---|---|---|---|
| Utilitario | A quienes dan más beneficio por unidad de costo; en la práctica, los fáciles | Maximizar el bienestar total | Sacrifica a quienes son caros de atender; depende de métricas que subestiman a los excluidos | Costo-efectividad, automatización, autoservicio, escala |
| Igualitario | A los peor situados; en la práctica, los difíciles | Subir el piso y cerrar brechas | Costo alto y menor impacto total; definir quién es “el peor situado” es una decisión política | Brechas de cobertura, diseño desde los márgenes, apelación |
| Libertario | A quien elijan los participantes, donantes y comunidades | Derechos como restricciones: consentimiento, no coerción, propiedad, salida | La elección formal puede ser vacía cuando hay asimetrías de poder | Minimización de datos, consentimiento, portabilidad, gobernanza participativa |

- **Utilitario:** un utilitarismo refinado se acerca al igualitarismo, porque la utilidad marginal decreciente hace que el mismo beneficio valga más para quien está peor, y desatender a los excluidos tiene costos de largo plazo (confianza, brotes, conflicto). El problema es de medición: los datos disponibles subestiman a los difíciles.
- **Igualitario:** Rawls (principio de diferencia) y el universalismo proporcional de Marmot apuntan a lo mismo: todos reciben, con intensidad proporcional a la desventaja. En la línea de Sen, importa qué puede hacer la persona (capacidades), no cuántos servicios se entregan.
- **Libertario:** en la tradición de derechos (Nozick), los derechos son restricciones, no objetivos que se compensen con bienestar. Muchos “difíciles de alcanzar” no están lejos: evitan ser registrados por miedo a vigilancia, migración, estigma o abuso. Un software que se convierte en registro les hace daño.

### 1.3 Postura recomendada

**Priorizar a los más difíciles de alcanzar, en proporción a sus barreras, sin coercionarlos y sin excluir a nadie por diseño.**

1. **Derechos como restricción (libertario):** consentimiento informado, no condicionar la ayuda a datos no esenciales, minimización, derecho a negarse, salir y borrar. No se negocia contra eficiencia ni contra impacto.
2. **Prioridad al piso (igualitario):** el objetivo es subir el nivel del grupo peor situado y cerrar la brecha de cobertura.
3. **Eficiencia como restricción (utilitario):** maximiza el beneficio total sujeto a un piso de cobertura y calidad para el grupo peor situado, con presupuesto dado. Si el costo marginal de alcanzar a un grupo supera un tope, eso dispara una revisión del comité, no una exclusión automática.

En una frase: nadie queda fuera por diseño; el esfuerzo se reparte en proporción a las barreras; los derechos no se negocian; la eficiencia sostiene el piso, no lo baja.

**Por qué:**

- Es el punto donde los tres marcos convergen cuando se toman en serio.
- **Hipótesis de inequidad inversa:** las intervenciones nuevas llegan primero a los mejor situados. Diseñar primero para los fáciles deja una arquitectura sesgada que después es cara de corregir.
- **Efecto “rampa”:** diseñar para el caso extremo (sin conexión, sin documentos, sin alfabetización) produce sistemas que funcionan mejor para todos.

**Lo que cuesta:** más costo por beneficiario, crecimiento más lento, operación de campo más compleja y métricas de volumen menos vistosas. Aceptarlo es la decisión; esconderlo, el error.

**Cuándo elegir otra:** piloto con presupuesto y plazo cerrados → utilitario, declarado como piloto y con plan para los márgenes; programa con mandato público o de derechos → igualitario estricto; red de apoyo mutuo o comunitaria → libertario.

Como la plataforma sirve a cualquier proyecto social, la postura no se fija en el código: cada organización la modela como política explícita, versionada y auditable (pesos, piso de cobertura, tope de costo marginal), con pisos no negociables: consentimiento, minimización de datos, derecho a salir y apelación. La plataforma trae una postura predeterminada, la recomendada aquí, y permite cambiarla sin bajar de esos pisos.

### 1.4 Modelo de entrega

| Capa | Implicación |
|---|---|
| Elegibilidad | Universal o con criterios gruesos (geográficos o categóricos), autodeclaración y verificación ligera o comunitaria. Evita pruebas de medios complejas: excluyen justo a quienes no tienen documentos ni ingresos formales. |
| Canales | Multicanal con paridad de servicio: aplicación o web, voz, SMS o mensajería, ventanilla y papel. El canal no define la calidad. |
| Campo | Promotores comunitarios con aplicación offline-first, acompañamiento, horarios flexibles y unidades móviles. |
| Idioma y accesibilidad | Idiomas locales, flujos de baja alfabetización (voz, iconos), lectores de pantalla y texto grande. |
| Identidad y datos | Seudónimos cuando sea posible, datos sensibles separados, propósito limitado, sin uso secundario, cifrado, acceso por roles, auditoría y gobernanza comunitaria. |
| Recursos | Línea presupuestal protegida para la última milla; asignación por necesidad y barreras, no por costo-efectividad simple. |
| Alianzas y financiamiento | Organizaciones locales de confianza; fondos multianuales y flexibles; reportar cobertura por grupo, no solo volumen. |
| Gobernanza | Comité de priorización con representación de los grupos priorizados; criterios públicos; apelación y quejas. |

### 1.5 Funcionalidades clave

**Priorización transparente**

- Motor de priorización con reglas explícitas y versionadas (necesidad, barreras, costo de alcance) y simulador de impacto: ¿a quién incluye y a quién excluye cada cambio?
- Necesidad y barreras como puntajes separados, con explicación legible para la persona.
- Apelación y revisión humana; ninguna decisión automática irreversible.

**Último kilómetro**

- Aplicación de campo offline-first con sincronización y resolución de conflictos.
- Registro asistido, captura en papel y flujos por voz o SMS para teléfonos básicos.
- Embudo de exclusión: analítica por etapa y por grupo, con alertas de deserción.
- Registro de barreras (distancia, horario, idioma, documentos, desconfianza, discapacidad) y de las acciones para resolverlas.
- Red de referencias y seguimiento entre servicios.

**Agencia y derechos**

- Consentimiento granular y revocable, sin patrones oscuros; la ayuda no depende de aceptar el tratamiento de datos no esenciales.
- Acceso seudónimo cuando el servicio lo permita.
- Exportar, portar y borrar datos; baja sin penalización.
- Auditoría de accesos visible para la persona.
- Elección de canal, horario y proveedor cuando sea posible.

**Equidad y medición**

- Cobertura por grupo frente a su peso en la población objetivo (brecha), no solo totales.
- Costo por beneficiario y por resultado, desagregado por grupo; tiempo hasta el primer servicio; retención.
- Piso de servicio: alerta cuando el grupo peor situado cae por debajo del umbral.
- Reportes agregados con umbrales de anonimización para grupos pequeños.
- Resultados en términos de capacidades (qué puede hacer la persona), no solo de actividades realizadas.

**Confianza y gobernanza**

- Portal de transparencia: criterios, presupuesto, resultados y limitaciones.
- Priorización participativa (validación comunitaria, presupuesto participativo).
- Quejas con seguimiento y plazos.
- Bitácora de decisiones éticas: cada cambio de política con fecha, motivo y efecto estimado.

### 1.6 Tensiones y guardarraíles

- **Focalización frente a privacidad:** apuntar con precisión exige más datos, y eso crea más vigilancia y más errores de exclusión. Prefiere criterios amplios y simples, autodeclaración, verificación comunitaria y apelación.
- **Error de exclusión frente a error de inclusión:** el igualitario teme el primero; el utilitario, el segundo. Decide cuál prefieres y mídelo.
- **Desagregar frente a proteger:** los atributos sensibles solo con consentimiento, con propósito limitado y en reportes agregados.
- **Incentivos:** si el software premia el volumen de registros, el equipo de campo irá por los fáciles sin importar la ética declarada. Alinea metas con la brecha de cobertura, no con el conteo.
- **Priorizar no es obligar:** el derecho a negarse es parte del diseño.
- **No extraer datos:** los datos de las comunidades más excluidas no deben alimentar investigación o recaudación sin consentimiento y beneficio compartido.

### 1.7 Cómo saber si funciona

- Brecha de cobertura por grupo (alcanzados sobre población objetivo estimada).
- Costo incremental por persona en el último tramo (curva de costo de alcance).
- Deserción por etapa y grupo; tiempo hasta el primer servicio.
- Errores de exclusión e inclusión estimados por muestreo.
- Retiros de consentimiento, quejas e incidentes de datos.
- Porcentaje del presupuesto dedicado a la última milla.
- Voz: ¿las personas pueden elegir, reclamar y salir?

## 2. Cadena de causalidad

### 2.1 La cadena del proyecto

| Nivel | Qué es | En este proyecto | Ejemplo de indicador |
|---|---|---|---|
| Insumos | Recursos con los que se cuenta | Equipo de producto, campo y soporte; presupuesto; infraestructura; tiempo de las organizaciones socias; alianzas de último tramo | Porcentaje del presupuesto ejecutado |
| Actividades | Lo que el proyecto hace | Co-diseño, desarrollo, pruebas en terreno, migración de datos, capacitación, soporte y medición | Porcentaje de actividades completadas a tiempo |
| Productos | Lo que el proyecto entrega y controla | Módulos en producción, organizaciones habilitadas, personas capacitadas, datos migrados, servicio disponible | Número de organizaciones activas; disponibilidad del sistema |
| Resultados | Cambios en personas, organizaciones o sistemas | Corto plazo: datos completos y oportunos, decisiones documentadas, menos tiempo administrativo, confianza. Mediano plazo: política de priorización adoptada, recursos reasignados, menor brecha de cobertura, atención más oportuna | Porcentaje de registros sincronizados en menos de 48 h; brecha de cobertura en puntos porcentuales |
| Impacto | Cambio durable y amplio | Menor desigualdad de acceso y mejor bienestar en las poblaciones atendidas; política pública y financiamiento basados en evidencia; mayor legitimidad institucional | Brecha de bienestar por grupo, con datos externos |

Como los proyectos son de sectores distintos, los resultados se comparan en términos relativos: cada proyecto define su población objetivo y sus grupos priorizados, y la brecha de cobertura se expresa como proporción de la brecha inicial, no como número absoluto. Los productos (entregas, atenciones) no se suman entre sectores; solo se agregan los resultados relativos y el cumplimiento de derechos.

### 2.2 Producto frente a resultado

| | Producto | Resultado |
|---|---|---|
| Qué es | Lo que el proyecto entrega | El cambio en personas, organizaciones o sistemas |
| Quién lo produce | El proyecto | Los participantes y las organizaciones |
| Control | Alto | Parcial |
| Cómo se mide | Conteo de entrega: cantidad, calidad, oportunidad, cobertura | Cambio respecto a una línea base o a un grupo de comparación |
| Cuándo | Durante la ejecución | Meses después |
| Ejemplo | 8 organizaciones habilitadas; 120 promotores capacitados | 85% de los registros llega en menos de 48 h; la brecha de cobertura baja 10 puntos |

Tres pruebas rápidas:

1. **Actor:** ¿quién debe actuar para que ocurra? Si basta el proyecto, es producto. Si alguien más debe cambiar, es resultado.
2. **Presupuesto:** si el indicador sube solo con más horas o dinero, sin que nadie cambie su comportamiento, es producto.
3. **“Nada cambia”:** si puedes cumplirlo al 100% y la vida de las personas sigue igual, es producto.

Confusiones frecuentes:

| Producto | Resultado |
|---|---|
| 120 personas capacitadas | 70% aplica lo aprendido a los 3 meses |
| 1.000 formularios habilitados | Los equipos configuran sus formularios sin apoyo |
| 40 tableros publicados | Las decisiones de asignación se documentan y se revisan |
| 500 becas otorgadas | La permanencia escolar sube de 60% a 80% |

### 2.3 Indicadores proxy del impacto

El impacto tarda años y depende de muchos factores. Los proxies son medidas más tempranas y baratas que se mueven de forma consistente con el impacto cuando el vínculo causal es plausible.

Un buen proxy cumple seis condiciones: vínculo causal documentado; se mueve antes que el impacto; es sensible en 6 a 24 meses; se mide con lo que ya se recolecta; es difícil de manipular y no genera efectos perversos al volverse meta; y se triangula con otros proxies independientes.

Escalera: producto → resultado de corto plazo → resultado de mediano plazo → proxy de impacto → impacto.

| Proxy | Qué anticipa | Por qué sirve | Riesgo |
|---|---|---|---|
| Retención de organizaciones y usuarios a 12 meses | Adopción sostenida | Sin uso continuo no hay efecto | Puede reflejar dependencia del proveedor |
| Porcentaje de decisiones de priorización documentadas y revisadas | Cambio de práctica en las organizaciones | Es la conducta que media el efecto | Se puede llenar la bitácora sin cambiar nada |
| Reducción de la brecha de cobertura por grupo a 12–24 meses | Menor desigualdad de acceso | Es el resultado intermedio más cercano al impacto | Depende de recursos de las organizaciones, no solo del software |
| Presupuesto de última milla y esfuerzo de campo por grupo | Reasignación de recursos | Precede al cambio de cobertura | Puede haber reasignación sin efecto |
| Tiempo hasta el primer servicio y deserción por etapa | Calidad del acceso | Se mueven en meses | No dicen nada sobre el bienestar |
| Consentimientos completos, retiros e incidentes de datos | Confianza y legitimidad | La confianza es condición del impacto | Un incidente puede destruirla |
| Difusión: otras organizaciones o financiadores adoptan el enfoque | Cambio sistémico | Señal de institucionalización | Lento y fuera de control |

Regla de uso: declara siempre el proxy como proxy, no como impacto. Si los proxies se mueven y los resultados no, el supuesto causal está mal y hay que revisarlo.

## 3. Modelo de datos del marco lógico

### 3.1 Traducción de la matriz

| Elemento | Entidad | Cómo se relaciona |
|---|---|---|
| Meta | `meta` (extensión 1:1 de `nodo_logico`) | Nivel superior, sin padre; puede compartirse entre proyectos |
| Propósito | `proposito` | Hija de la meta |
| Resultados esperados | `resultado` | Hijos del propósito; cada uno tiene actividades |
| Actividades | `actividad` | Hijas de un resultado; generan registros operativos y consumen insumos |
| Indicadores | `indicador` | N:1 con cualquier nodo; 1:N con mediciones, medios de verificación y decisiones |
| Medios de verificación | `medio_verificacion` | N:1 con indicador; 1:N con mediciones, porque cada dato guarda su fuente |
| Supuestos | `supuesto` | N:1 con el nodo donde se declara y N:1 con el nodo cuyo logro condiciona |

La lógica vertical de la matriz es `nodo_logico.parent_id` y el nivel es `nodo_logico.tipo`.

### 3.2 Diagrama ER

```mermaid
erDiagram
    ORGANIZACION ||--o{ PROYECTO : "tiene"
    PROYECTO ||--o{ NODO_LOGICO : "define su marco logico"
    NODO_LOGICO ||--o{ NODO_LOGICO : "parent_id"
    NODO_LOGICO ||--o| META : "extiende"
    NODO_LOGICO ||--o| PROPOSITO : "extiende"
    NODO_LOGICO ||--o| RESULTADO : "extiende"
    NODO_LOGICO ||--o| ACTIVIDAD : "extiende"
    NODO_LOGICO ||--o{ INDICADOR : "se mide con"
    NODO_LOGICO ||--o{ SUPUESTO : "declara"
    SUPUESTO }o--|| NODO_LOGICO : "condiciona"
    INDICADOR ||--o{ MEDIO_VERIFICACION : "se verifica con"
    INDICADOR ||--o{ MEDICION : "recibe"
    MEDIO_VERIFICACION ||--o{ MEDICION : "origina"
    INDICADOR ||--o{ DECISION : "dispara"
    MEDICION ||--o{ ALERTA : "detona"
    ALERTA }o--o| DECISION : "se atiende con"
    ACTIVIDAD ||--o{ REGISTRO_OPERATIVO : "genera"
    PARTICIPANTE ||--o{ REGISTRO_OPERATIVO : "recibe"
    REGISTRO_OPERATIVO ..> MEDICION : "alimenta por calculo"
    PROYECTO ||--o{ INSUMO : "dispone de"
    INSUMO ||--o{ ASIGNACION : "se asigna"
    ACTIVIDAD ||--o{ ASIGNACION : "consume"
    ASIGNACION ||--o{ GASTO : "se ejecuta en"
    GRUPO_PRIORIZADO ||--o{ PARTICIPANTE : "clasifica"
    PARTICIPANTE ||--o{ CONSENTIMIENTO : "otorga"
    PROYECTO ||--o{ POLITICA_PRIORIZACION : "versiona"
    PROYECTO ||--o{ VERSION_MARCO_LOGICO : "registra"
    USUARIO ||--o{ DECISION : "responde por"
```

### 3.3 Entidades y atributos

| Entidad | Claves foráneas | Atributos clave |
|---|---|---|
| `organizacion` | — | `nombre`, `identificador_fiscal`, `tipo`, `configuracion` (catálogos, plantillas, postura predeterminada) |
| `proyecto` | `organizacion_id` | `codigo`, `nombre`, `problema_central`, `poblacion_objetivo`, `territorio`, `fecha_inicio`, `fecha_fin`, `estado`, `presupuesto_total` |
| `nodo_logico` | `proyecto_id`, `parent_id` | `tipo`, `codigo`, `resumen_narrativo`, `orden`, `version`, `estado` |
| `meta`, `proposito`, `resultado`, `actividad` | `nodo_id` (PK = FK) | `horizonte_anios` y `contribucion` (meta); `definicion_exito` (propósito); `critico` y `criterio_calidad` (resultado); `fecha_inicio`, `fecha_fin`, `costo_planeado`, `estado_operativo` (actividad) |
| `indicador` | `nodo_id`, `responsable_id` | `codigo`, `nombre`, `tipo`, `definicion`, `formula`, `agregacion`, `unidad`, `direccion`, `frecuencia`, `linea_base_valor`, `linea_base_fecha`, `meta_valor`, `meta_fecha`, `umbral_alerta`, `umbral_critico`, `desagregaciones`, `valor_actual`, `fecha_ultimo_dato`, `version` |
| `medio_verificacion` | `indicador_id`, `responsable_id` | `nombre`, `tipo_fuente`, `sistema_origen`, `ubicacion`, `frecuencia_actualizacion`, `latencia_esperada`, `estado` |
| `medicion` | `indicador_id`, `medio_verificacion_id`, `recolector_id` | `periodo`, `fecha_evento`, `fecha_ingesta`, `valor`, `desglose`, `calidad`, `evidencia_url`, `anula_a_id` |
| `supuesto` | `nodo_id`, `condiciona_nodo_id`, `responsable_id` | `descripcion`, `tipo`, `probabilidad`, `impacto`, `estado`, `plan_contingencia`, `fecha_revision` |
| `decision` | `indicador_id`, `responsable_id`, `actividad_correctiva_id` | `regla`, `accion`, `fecha_limite`, `estado`, `resultado_observado` |
| `alerta` | `indicador_id`, `medicion_id`, `decision_id` | `severidad`, `fecha`, `atendida` |
| `registro_operativo` | `actividad_nodo_id`, `participante_id`, `recolector_id` | `tipo_evento`, `fecha_evento`, `fecha_ingesta`, `datos`, `sincronizado` |
| `participante` | `proyecto_id`, `grupo_priorizado_id` | `seudonimo`, `territorio`, `estado` |
| `grupo_priorizado` | — | `nombre`, `definicion`, `peso` |
| `consentimiento` | `participante_id` | `proposito`, `estado`, `fecha`, `version_texto` |
| `insumo` | `proyecto_id` | `tipo`, `nombre`, `unidad`, `cantidad`, `costo_unitario`, `fuente_financiamiento` |
| `asignacion` | `insumo_id`, `actividad_nodo_id` | `cantidad_asignada`, `costo_planeado` |
| `gasto` | `asignacion_id` | `fecha`, `monto`, `comprobante`, `estado` |
| `politica_priorizacion` | `proyecto_id`, `aprobado_por` | `version`, `fecha_vigencia`, `pesos`, `piso_cobertura`, `tope_costo_marginal`, `motivo_cambio` |
| `version_marco_logico` | `proyecto_id`, `autor_id` | `version`, `fecha`, `motivo`, `snapshot` |
| `usuario` | `organizacion_id` | `nombre`, `rol` |
| `auditoria` | `usuario_id` | `entidad`, `registro_id`, `campo`, `valor_anterior`, `valor_nuevo`, `fecha` |

### 3.4 Reglas de integridad

- La jerarquía es estricta: `parent_id` apunta al nivel inmediatamente superior y solo `meta` puede tenerlo nulo.
- Un indicador solo pasa a `activo` si tiene definición y fórmula, unidad, frecuencia, línea base con fecha, meta con fecha, al menos un medio de verificación, responsable y al menos una decisión con regla. Así SMART deja de ser una recomendación y pasa a ser una restricción del sistema; un indicador sin decisión es un número decorativo.
- El `tipo` debe ser compatible con el nivel: insumos y procesos en actividades; resultados en resultados o propósito; impacto y sostenibilidad en propósito o meta.
- Todo supuesto declara el nodo que condiciona (`condiciona_nodo_id`), que por defecto es el nivel superior al de la fila donde aparece.
- Ninguna medición existe sin `medio_verificacion_id`: sin fuente, no hay dato.
- Los indicadores de cambio exigen línea base y al menos una medición posterior; los de producto pueden calcularse solo con registros operativos.

### 3.5 Seguimiento en tiempo real

- **Mediciones de solo agregado, con doble marca de tiempo.** `fecha_evento` (cuándo ocurrió) y `fecha_ingesta` (cuándo llegó) permiten sincronizar después el trabajo sin conexión sin reescribir el historial. Una corrección es una medición nueva que anula otra, nunca una edición.
- **Cálculo por eventos.** Cada `registro_operativo` que entra dispara el recálculo de los indicadores cuya `formula` lo referencia y crea nuevas mediciones.
- **Umbrales, alerta y decisión.** Cada medición se compara con `umbral_alerta` y `umbral_critico`; al cruzarlos se crea una `alerta` y se asigna una `decision` con responsable y fecha límite. El ciclo se cierra cuando la decisión genera una actividad correctiva o una nueva medición.
- **Frescura visible.** `valor_actual` y `fecha_ultimo_dato` alimentan el tablero, y el semáforo distingue “al día”, “con rezago” y “sin dato” según la frecuencia del indicador y la latencia esperada de la fuente. El sistema muestra la edad del dato en lugar de fingir tiempo real.
- **Cobertura del periodo.** El tablero indica cuántas fuentes esperaban reportar y cuántas lo hicieron, para no decidir sobre datos parciales.
- **Versionado y auditoría.** Cambiar metas, fórmulas o nodos crea una `version_marco_logico` con motivo e instantánea, y `auditoria` registra quién cambió qué. Sin esto, un cambio de metas parece un incumplimiento.

### 3.6 Multi-organización y plantillas

- `organizacion` es el límite de aislamiento: toda entidad de negocio lleva `organizacion_id` y las consultas lo aplican siempre; cuando el contrato lo exige, el aislamiento es por esquema o por base de datos.
- Cada organización tiene sus propios catálogos y plantillas: tipos de indicador, categorías de gasto, grupos priorizados, formularios y plantillas de marco lógico por sector.
- La política de priorización es propia de cada organización, con versión, motivo de cambio y aprobación.
- Las comparaciones entre organizaciones solo se publican de forma agregada, con consentimiento y umbrales de anonimización.

## 4. Resultados críticos e indicadores

### 4.1 Propósito, meta y resultados críticos

- **Propósito:** las organizaciones que usan el sistema deciden con datos oportunos y criterios explícitos, y aumentan la cobertura de los grupos más difíciles de alcanzar sin vulnerar sus derechos.
- **Meta:** contribuir a reducir la desigualdad de acceso y mejorar el bienestar de las poblaciones atendidas.
- **R1. Registro en el último tramo:** el sistema opera sin conexión, con canales alternativos y registro asistido, y los datos llegan completos y a tiempo.
- **R2. Priorización explícita y apelable:** cada organización tiene una política versionada; las decisiones quedan trazadas y se pueden apelar.
- **R3. Seguimiento que se convierte en decisiones:** los indicadores están al día y las alertas generan decisiones con responsable y plazo.
- **R4. Derechos y confianza:** consentimiento, minimización, acceso, rectificación, portabilidad y baja funcionan en la práctica.
- **R5. Adopción sostenida y autonomía:** las organizaciones siguen usando el sistema, lo adaptan a su sector sin depender del equipo de la plataforma y cuentan con equipos locales capaces y datos portables.

### 4.2 Indicadores

M = meses desde el inicio del despliegue (M0). Las metas son propuestas: los indicadores de cambio requieren medir la línea base en M0 y ajustar la meta. En los resultados, “producto” es lo que entregamos y “cambio” lo que ocurre en las personas u organizaciones.

**Insumos**

| Indicador (fórmula) | Meta y plazo | Fuente · frecuencia | Decisión que dispara (responsable) |
|---|---|---|---|
| IN1 Ejecución presupuestaria (ejecutado / programado) | 85–100% al cierre de cada semestre | Sistema contable · mensual | Si < 80% al M6 → reprogramar actividades o reasignar partidas (Dirección) |
| IN2 Capacidad de campo (horas-persona disponibles / requeridas) | ≥ 95% mensual | Planilla de turnos · mensual | Si < 90% en una zona → cubrir con apoyo o reprogramar visitas (Campo) |
| IN3 Kit de registro (% de puntos con dispositivo, medio de sincronización y respaldo en papel) | 100% antes de abrir cada zona | Inventario · por zona | Si falta algo → no se abre la zona hasta completarlo (Operaciones) |

**Procesos**

| Indicador (fórmula) | Meta y plazo | Fuente · frecuencia | Decisión que dispara (responsable) |
|---|---|---|---|
| PR1 Actividades críticas a tiempo (completadas en fecha / planificadas) | ≥ 85% mensual | Plan de trabajo · mensual | Si < 85% → reasignar capacidad o ajustar alcance (Dirección) |
| PR2 Capacitación efectiva (% que completa y aprueba la prueba práctica) | ≥ 90% antes de operar en cada zona | Registro de capacitación · por cohorte | Nadie opera sin aprobar; si < 90% → repetir capacitación (Campo) |
| PR3 Pruebas en terreno por módulo crítico (sin conexión, baja alfabetización, gama baja) | ≥ 2 antes de cada liberación | Informes de prueba · por versión | Sin pruebas en terreno → no se libera (Producto) |
| PR4 Soporte dentro del SLA (% resueltos en < 24 h críticos o < 72 h normales) | ≥ 90% mensual | Mesa de ayuda · mensual | Si < 90% → corregir la causa raíz o ampliar soporte (Operaciones) |
| PR5 Indicadores con regla de decisión y responsable (% de los activos) | 100% al M6 | Configuración del sistema · mensual | Indicador sin decisión → no entra al tablero (Monitoreo) |

**Resultados**

| Indicador (fórmula) | Meta y plazo | Fuente · frecuencia | Decisión que dispara (responsable) |
|---|---|---|---|
| R1.1 · producto · Cobertura de zonas con registro activo (% de zonas del último tramo con al menos un registro válido al mes) | ≥ 90% al M12 | App de campo · mensual | 2 meses sin registro en una zona → visita de diagnóstico de barreras (Campo) |
| R1.2 · producto · Oportunidad de sincronización (% de registros sincronizados en < 48 h desde el evento) | ≥ 90% al M6 | Logs de sincronización · diaria | Si < 80% → activar puntos de sincronización comunitarios o carga por lotes (Operaciones) |
| R1.3 · cambio · Calidad del dato offline (puntos porcentuales de diferencia en registros completos entre zonas sin conexión y conectadas) | ≤ 5 pp al M12 | Validación automática · mensual | Si > 5 pp → revisar formulario, capacitación o flujo offline (Producto + Campo) |
| R2.1 · producto · Organizaciones con política de priorización vigente (% con política versionada y aprobada) | 100% al M12 | Módulo de políticas · mensual | Sin política vigente → no se publican reportes oficiales (Dirección) |
| R2.2 · cambio · Decisiones de asignación trazables (% con criterio, responsable y fecha) | ≥ 90% al M9 | Bitácora de decisiones · mensual | Si < 90% → simplificar el registro o revisar el proceso de decisión (Coordinación) |
| R2.3 · cambio · Apelaciones resueltas a tiempo (% en < 15 días) | ≥ 95% al M12 | Módulo de apelaciones · mensual | Apelación vencida → escalar al comité de priorización (Comité) |
| R3.1 · producto · Frescura del dato (% de indicadores activos con dato dentro de su frecuencia) | ≥ 85% al M9 | Motor de indicadores · diaria | 2 periodos sin dato → revisar la fuente o dar de baja el indicador (Monitoreo) |
| R3.2 · cambio · Alertas críticas atendidas (% con decisión registrada en < 5 días) | ≥ 90% al M12 | Módulo de alertas · semanal | Si < 90% → revisar umbrales (ruido) o capacidad del equipo (Dirección) |
| R4.1 · producto · Consentimiento vigente (% de participantes con consentimiento registrado, con texto y propósito específicos) | 100% desde M3 | Módulo de consentimiento · continua | Sin consentimiento → no se registran datos sensibles; retiros > 2% → revisar texto y proceso (Protección de datos) |
| R4.2 · cambio · Solicitudes de derechos resueltas (% de acceso, rectificación, portabilidad o baja en < 15 días) | ≥ 95% al M12 | Módulo de derechos · mensual | Solicitud vencida → escalar y suspender tratamientos no esenciales (Protección de datos) |
| R4.3 · cambio · Incidentes de datos (n.º de incidentes de seguridad o uso indebido) | 0 | Registro de incidentes · continua | Ante cualquier incidente → protocolo, notificación y suspensión de accesos (Dirección) |
| R5.1 · producto · Tiempo de puesta en marcha (mediana de días desde la creación del proyecto hasta el primer registro de campo) | ≤ 30 días al M12 | Registros del sistema · por proyecto | Si > 45 días → revisar plantillas, migración y capacitación (Operaciones) |
| R5.2 · cambio · Retención de organizaciones (% activas a los 12 meses) | ≥ 85% al M12 | Uso del sistema · mensual | 60 días inactiva → entrevista de salida y plan de mejora (Dirección) |
| R5.3 · cambio · Uso activo del equipo de campo (% de promotores con al menos un registro semanal) | ≥ 80% al M6 | App de campo · semanal | Si < 60% → revisar carga de trabajo o utilidad real (Campo) |
| R5.4 · cambio · Configuración autónoma (% de organizaciones que crean o modifican formularios, indicadores o políticas sin apoyo del equipo de la plataforma) | ≥ 70% al M12 | Auditoría de configuración y tickets · trimestral | Si < 50% → simplificar el editor o reforzar la formación (Producto + Operaciones) |

**Impacto**

| Indicador (fórmula) | Meta y plazo | Fuente · frecuencia | Decisión que dispara (responsable) |
|---|---|---|---|
| IM1 · propósito · Brecha de cobertura (cobertura del grupo priorizado menos cobertura promedio, en puntos porcentuales) | Reducir ≥ 30% respecto a M0 al M24 | Sistema + estimaciones de población objetivo · trimestral | 2 trimestres sin mejora → revisar la política de priorización y la asignación de recursos (Comité) |
| IM2 · propósito · Tiempo hasta el primer servicio en el último tramo (mediana de días) | Reducir ≥ 25% al M24 | Registros operativos · mensual | Si no baja → analizar cuellos de botella por etapa (Operaciones) |
| IM3 · propósito · Cambios institucionales (n.º de financiadores o instituciones que incorporan criterios de equidad y métricas de cobertura) | ≥ 3 al M36 | Revisión documental · semestral | Sin avances → estrategia de incidencia (Dirección) |
| IM4 · meta · Brecha de bienestar por grupo en los territorios atendidos | Contribución a la reducción entre M36 y M60 | Datos secundarios con grupo de comparación · anual | Define si se continúa, se escala o se rediseña (Dirección + financiadores) |

IM1 a IM3 son los que permiten corregir el rumbo antes de que IM4 sea medible; por eso están en el propósito y no en la meta.

**Sostenibilidad**

| Indicador (fórmula) | Meta y plazo | Fuente · frecuencia | Decisión que dispara (responsable) |
|---|---|---|---|
| SO1 Continuidad de uso (% de organizaciones activas a los 24 meses) | ≥ 75% al M24 | Uso del sistema · trimestral | Si cae → revisar financiamiento y soporte (Dirección) |
| SO2 Capacidad local (% de organizaciones con al menos 2 personas capaces de administrar y formar) | ≥ 80% al M18 | Registro de formación · semestral | Si no se alcanza → plan de formación focalizado (Operaciones) |
| SO3 Viabilidad financiera (% del costo operativo cubierto por ingresos recurrentes) | ≥ 80% al M24 | Estados financieros · trimestral | Si < 70% → ajustar tarifas, buscar financiamiento o reducir alcance (Dirección) |
| SO4 Portabilidad (% de proyectos con marco lógico, indicadores e historial exportables en formatos abiertos) | 100% al M6 | Prueba de exportación · por versión | Si falla → prioridad de desarrollo (Producto) |

Cada fila cumple SMART: definición y fórmula (específico), unidad y fuente (medible), meta por validar contra la línea base (alcanzable), decisión asociada (relevante) y plazo (temporal). La “A” no la puede garantizar el sistema: se confirma con la línea base y la capacidad real del equipo.

### 4.3 Supuestos del proyecto

- **S1 (condiciona R1):** en las zonas del último tramo hay conectividad intermitente o un punto de sincronización accesible al menos una vez por semana.
- **S2 (condiciona R2):** las direcciones de las organizaciones aceptan hacer explícita su política de priorización y responder apelaciones.
- **S3 (condiciona R3):** los equipos sostienen una reunión periódica donde se toman decisiones con el tablero.
- **S4 (condiciona R4):** el marco legal permite tratar datos personales con consentimiento y sin registro nominal obligatorio.
- **S5 (condiciona R5):** existe financiamiento para los costos de última milla (transporte, traducción, horarios extendidos) después del piloto.

Cada supuesto se revisa con probabilidad, impacto y plan de contingencia; si se incumple, el nodo condicionado pasa a “en riesgo”.

## 5. Requisitos funcionales

Prioridad: **Debe** (imprescindible para el piloto), **Debería** (se planifica después del piloto), **Podría** (opcional). Cada requisito “Debe” necesita criterios de aceptación y una prueba.

### 5.1 Gestión de cartera de proyectos

- **CAR-01 (Debe):** registrar proyectos con código, estado, fechas, territorio, población objetivo, responsable y organización propietaria.
- **CAR-02 (Debe):** definir la cadena de resultados de cada proyecto (meta, propósito, resultados, actividades) con versionado y motivo de cambio.
- **CAR-03 (Debe):** asignar y reasignar proyectos a programas, financiadores y zonas, conservando el historial.
- **CAR-04 (Debe):** consultar la cartera con filtros combinables (estado, zona, financiador, tipo, responsable, fecha) y vistas de lista, mapa y calendario.
- **CAR-05 (Debe):** mostrar el estado de salud de cada proyecto (alcance, tiempo, presupuesto y calidad de datos).
- **CAR-06 (Debería):** comparar proyectos con indicadores normalizados y señalar los que están por debajo del piso de cobertura.
- **CAR-07 (Debería):** gestionar dependencias y riesgos entre proyectos.
- **CAR-08 (Debe):** duplicar la estructura de un proyecto como plantilla sin copiar datos de personas.
- **CAR-09 (Debería):** importar y exportar la cartera en CSV, XLSX y JSON.
- **CAR-10 (Debe):** archivar y cerrar proyectos conservando el historial y bloqueando la edición.
- **CAR-11 (Debería):** biblioteca de plantillas de marco lógico, formularios e indicadores por sector, que cada organización puede copiar y adaptar.

### 5.2 Formularios dinámicos

- **FOR-01 (Debe):** crear formularios con un editor visual: tipos de campo (texto, número, fecha, selección, opción múltiple, archivo, firma, geolocalización), secciones y reglas de salto.
- **FOR-02 (Debe):** definir validaciones por campo: obligatoriedad, rangos, formato, dependencia entre campos y reglas condicionales.
- **FOR-03 (Debe):** versionar formularios; cada respuesta queda ligada a la versión con la que se capturó.
- **FOR-04 (Debe):** publicar formularios a proyectos, zonas, roles o canales específicos (aplicación de campo, web, portal, voz, papel).
- **FOR-05 (Debe):** capturar respuestas sin conexión y sincronizarlas después, conservando la hora del evento.
- **FOR-06 (Debe):** validar en el punto de entrada y mostrar errores accionables en el idioma del usuario.
- **FOR-07 (Debería):** permitir campos calculados y catálogos reutilizables.
- **FOR-08 (Debería):** tratar preguntas sensibles con cifrado de campo y separación de la identidad.
- **FOR-09 (Debería):** previsualizar y probar el formulario con datos de ejemplo antes de publicarlo.
- **FOR-10 (Debería):** traducir formularios a idiomas locales y ofrecer un modo de baja alfabetización (voz, iconos, flujos lineales).
- **FOR-11 (Podría):** digitalizar formularios en papel con reconocimiento óptico y revisión humana.

### 5.3 Repositorio documental

- **DOC-01 (Debe):** subir, clasificar y versionar documentos (propuestas, contratos, actas, informes, medios de verificación) con metadatos de proyecto, tipo, fecha, autor, idioma y confidencialidad.
- **DOC-02 (Debe):** controlar el acceso por rol, proyecto y clasificación; los documentos restringidos no aparecen en búsquedas de otros roles.
- **DOC-03 (Debe):** mantener historial de versiones con comparación y restauración.
- **DOC-04 (Debe):** vincular documentos a indicadores, resultados, actividades, gastos y decisiones.
- **DOC-05 (Debe):** buscar por texto completo y metadatos, dentro del alcance de permisos del usuario.
- **DOC-06 (Debe):** registrar en la auditoría la vista, descarga y compartición de documentos sensibles.
- **DOC-07 (Debería):** marcar vigencia y vencimiento de documentos, con alertas.
- **DOC-08 (Debería):** previsualizar los formatos comunes sin descargarlos.
- **DOC-09 (Debería):** analizar los archivos en busca de malware antes de almacenarlos.
- **DOC-10 (Debería):** exportar el expediente de un proyecto como paquete con índice.

### 5.4 Portal de autogestión para beneficiarios

- **POR-01 (Debe):** permitir el acceso con identificador seudónimo o código de invitación, sin exigir correo ni documento cuando la política lo permita.
- **POR-02 (Debe):** mostrar y gestionar el consentimiento: qué datos se tratan, con qué fin, por cuánto tiempo, y permitir retirarlo.
- **POR-03 (Debe):** permitir consultar, corregir, exportar y solicitar la supresión de los datos propios.
- **POR-04 (Debe):** consultar el estado de solicitudes, servicios o beneficios y el historial de atenciones.
- **POR-05 (Debe):** presentar quejas, apelaciones y denuncias con seguimiento y plazos visibles.
- **POR-06 (Debería):** funcionar con conectividad limitada: páginas ligeras, bajo consumo de datos y versión para teléfonos básicos (SMS, USSD o voz).
- **POR-07 (Debería):** estar disponible en idiomas locales y cumplir criterios de accesibilidad (WCAG 2.2 AA).
- **POR-08 (Debería):** permitir elegir canal, horario y punto de atención.
- **POR-09 (Debería):** enviar avisos sin revelar información sensible.
- **POR-10 (Debe):** no condicionar el acceso a servicios a la aceptación de tratamientos no esenciales ni usar patrones oscuros.

### 5.5 Tableros analíticos

- **TAB-01 (Debe):** mostrar indicadores por nivel (insumo, proceso, producto, resultado, impacto, sostenibilidad) con valor actual, meta, tendencia y semáforo.
- **TAB-02 (Debe):** desagregar por grupo priorizado, sexo, edad, territorio y otras dimensiones, y mostrar brechas frente a la población objetivo.
- **TAB-03 (Debe):** mostrar la frescura del dato y la cobertura del periodo (fuentes que esperaban reportar frente a las que lo hicieron).
- **TAB-04 (Debe):** filtrar por proyecto, programa, zona, periodo y financiador, y comparar proyectos.
- **TAB-05 (Debe):** generar alertas por umbrales y asignarlas a responsables con plazo.
- **TAB-06 (Debe):** exportar tableros e informes en PDF, XLSX y CSV, respetando permisos.
- **TAB-07 (Debería):** crear tableros a medida y guardarlos como vistas.
- **TAB-08 (Debería):** mostrar el embudo de exclusión (registro, elegibilidad, primera atención, finalización) con deserción por etapa y grupo.
- **TAB-09 (Debería):** mostrar la curva de costo de alcance.
- **TAB-10 (Debería):** programar el envío periódico de informes y comparar periodos.

### 5.6 Transversales

- **TRV-01 (Debe):** gestionar usuarios, roles y permisos con alcance por organización, proyecto, zona y campo.
- **TRV-02 (Debe):** registrar auditoría inmutable de accesos, cambios y exportaciones.
- **TRV-03 (Debe):** trabajar sin conexión en la aplicación de campo con cola de escrituras y sincronización.
- **TRV-04 (Debe):** importar y exportar datos en formatos abiertos, con trazabilidad de cada importación.
- **TRV-05 (Debe):** configurar la postura de priorización (pesos, piso, tope) como política versionada y auditable.
- **TRV-06 (Debe):** garantizar portabilidad y baja: exportación completa y supresión verificable.
- **TRV-07 (Debería):** enviar notificaciones por correo, SMS, mensajería o voz según preferencia y conectividad.
- **TRV-08 (Debería):** ofrecer una API documentada y webhooks para integrarse con sistemas contables, de identidad y de datos administrativos.
- **TRV-09 (Debe):** aislar los datos de cada organización; un usuario no puede ver datos de otra por interfaz, API, sincronización, reportes ni exportaciones.
- **TRV-10 (Debería):** comparar organizaciones solo de forma agregada, con consentimiento y anonimización.

## 6. Módulo financiero para ONG

### 6.1 Modelo de datos

```mermaid
erDiagram
    FINANCIADOR ||--o{ SUBVENCION : "otorga"
    SUBVENCION ||--o{ ADENDA : "se modifica con"
    SUBVENCION ||--o{ ASIGNACION_FONDOS : "se reparte en"
    PROYECTO ||--o{ ASIGNACION_FONDOS : "recibe"
    PROYECTO ||--o{ FASE : "se divide en"
    FASE ||--o{ LINEA_PRESUPUESTO : "contiene"
    SUBVENCION ||--o{ LINEA_PRESUPUESTO : "financia"
    LINEA_PRESUPUESTO ||--o{ COMPROMISO : "reserva"
    LINEA_PRESUPUESTO ||--o{ GASTO : "devenga"
    PERSONA ||--o{ CONTRATO_PERSONAL : "tiene"
    CONTRATO_PERSONAL ||--o{ REGISTRO_TIEMPO : "genera"
    REGISTRO_TIEMPO }o--|| ACTIVIDAD : "se imputa a"
    GASTO }o--|| DOCUMENTO : "se respalda con"
    SUBVENCION ||--o{ REPORTE_FINANCIERO : "se reporta en"
```

| Entidad | Atributos clave |
|---|---|
| `financiador` | `nombre`, `tipo`, `requisitos_reporte`, `contacto` |
| `subvencion` | `codigo`, `monto_total`, `moneda`, `periodo_inicio`, `periodo_fin`, `estado`, `restricciones` (categorías elegibles, topes, reglas de variación), `frecuencia_reporte` |
| `adenda` | `version`, `fecha`, cambios de monto, plazo o alcance, `motivo` |
| `asignacion_fondos` | `subvencion_id`, `proyecto_id`, `monto_asignado`, `porcentaje` |
| `fase` | `proyecto_id`, `nombre`, `orden`, `fecha_inicio`, `fecha_fin`, `estado` |
| `linea_presupuesto` | `fase_id`, `subvencion_id` (o fondo propio), `categoria`, `tipo_costo` (material, personal, servicios, equipamiento, indirectos), `concepto`, `cantidad`, `costo_unitario`, `moneda`, `total_planeado`, `actividad_nodo_id`, `centro_costo` |
| `compromiso` | `linea_id`, `monto`, `fecha`, `orden_compra`, `estado` |
| `gasto` | `linea_id`, `fecha`, `monto`, `moneda`, `documento`, `proveedor`, `estado` (registrado, aprobado, pagado, anulado), `comprobante_id`, `registrado_por`, `aprobado_por` |
| `contrato_personal` | `persona_id`, `cargo`, `salario_base`, `cargas_sociales`, `beneficios`, `tipo_contrato`, `proyecto_id`, fechas |
| `registro_tiempo` | `contrato_id`, `actividad_nodo_id`, `fecha`, `horas`, `tarifa_hora`, `estado_aprobacion` |
| `tasa_cambio` | `fecha`, `moneda_origen`, `moneda_destino`, `tasa` |
| `regla_overhead` | `porcentaje`, `base_calculo`, `tope` |
| `reporte_financiero` | `subvencion_id`, `periodo`, `estado`, `instantanea` de presupuesto frente a gasto |

### 6.2 Presupuesto por fase y tipos de costo

- **Estructura:** proyecto → fase → línea de presupuesto (categoría × tipo de costo × actividad del marco lógico × financiador).
- **Catálogos configurables por organización:** categorías de gasto, tipos de costo y centros de costo, con mapeo a la cuenta contable. La distinción entre material y personal es fija; las categorías dentro de cada tipo son configurables.
- **Versiones:** presupuesto aprobado (línea base), reasignaciones y proyecciones, cada una con motivo y aprobación. El presupuesto aprobado no se sobrescribe: se versiona.
- **Material:** cantidad × costo unitario; puede vincularse a inventario o a una orden de compra.
- **Personal:** salario + cargas sociales + beneficios, convertidos en tarifa por hora; se imputa a actividades según horas aprobadas. Se distingue el personal directo (asignado al proyecto) del indirecto (compartido).
- **Servicios y equipamiento:** contrataciones y activos, con depreciación o amortización cuando aplica.
- **Indirectos:** se calculan por regla (porcentaje sobre una base) y respetan el tope del financiador.
- **Transferencias entre líneas:** permitidas solo dentro de los límites del financiador y con aprobación registrada.

### 6.3 Presupuesto frente a gasto en tiempo real

- **Cinco saldos por línea y por fase:** planeado, comprometido (órdenes y contratos), devengado (bien o servicio recibido), pagado y disponible (planeado − comprometido − devengado).
- **Actualización por eventos:** cada gasto, compromiso u hoja de horas aprobado actualiza los saldos; los tableros leen saldos materializados.
- **Proyección de cierre:** gasto esperado al final del periodo según el ritmo actual y los compromisos abiertos.
- **Alertas:** consumo mayor al 80% antes de la mitad del periodo, sobreejecución, gasto fuera de plazo, gasto en categoría no elegible, ritmo de gasto insuficiente para cumplir metas.
- **Frescura:** se muestra la fecha del último gasto registrado y los gastos pendientes de aprobación.

### 6.4 Seguimiento de subvenciones

- **Restricciones por subvención:** categorías elegibles, topes (por ejemplo, indirectos ≤ 10%), periodo de ejecución, moneda y política de tipo de cambio, documentación exigida y calendario de reportes.
- **Validación al registrar:** el gasto se rechaza o se marca si está fuera del periodo, en categoría no elegible, supera el tope, no tiene comprobante o no hay tasa de cambio.
- **Reportes al financiador:** presupuesto frente a gasto por categoría y fase, variación con explicación, proyección y documentos de respaldo, en la moneda de la subvención.

### 6.5 Controles

- Separación de funciones: quien registra no aprueba; umbrales de aprobación por monto.
- Periodos cerrados: no se editan; los ajustes se hacen con asientos de reversión.
- Monedas: moneda de la transacción, de la subvención y funcional; las diferencias de cambio se registran.
- Auditoría: cada cambio queda registrado con quién, qué, cuándo, monto anterior y monto nuevo.
- Vínculos: cada línea de presupuesto se vincula a una actividad del marco lógico y sus comprobantes van al repositorio documental.

### 6.6 Indicadores financieros

Ejecución por fase y categoría; ritmo de gasto; costo por beneficiario; costo de última milla; proporción de indirectos; fondos restringidos frente a no restringidos; proyección de cierre; días de efectivo disponible.

## 7. Capa de datos offline-first

### 7.1 Principio

El almacenamiento local es la única fuente de verdad para la interfaz. La interfaz nunca lee de la red: lee de la base local y se suscribe a sus cambios. Toda escritura va primero a la base local y genera una entrada en una cola de salida; el servidor es un par con el que se reconcilia el estado, no la fuente de verdad de la interfaz.

### 7.2 Componentes

| Componente | Responsabilidad |
|---|---|
| Base de datos local | Esquema del dominio (no una caché de respuestas HTTP), cifrada en reposo |
| Repositorio | Único punto de acceso a datos; expone consultas observables y comandos de escritura |
| Capa reactiva | Notificaciones de cambio por tabla y fila; vistas materializadas para lectura |
| Cola de salida | Registro persistente y ordenado de operaciones pendientes de enviar |
| Motor de sincronización | Envía la cola, recibe cambios del servidor y los aplica en una transacción local |
| Almacén de archivos | Fotos y documentos en el sistema de archivos, con referencias en la base |

### 7.3 Lecturas reactivas

- Cada consulta devuelve un flujo que vuelve a emitir cuando cambian las tablas implicadas; no hay sondeo.
- La base notifica invalidaciones por tabla; el repositorio vuelve a ejecutar la consulta afectada o actualiza una vista materializada.
- Escrituras normalizadas, lecturas desnormalizadas: vistas para tableros y listas, actualizadas por disparadores o dentro de la misma transacción.
- Coalescencia: las notificaciones se agrupan en ventanas cortas para no saturar la interfaz.
- El estado de cada pantalla se deriva de datos locales más estado efímero de interfaz (filtros, carga).

### 7.4 Escrituras diferidas

- **Salida transaccional:** en una sola transacción local se valida, se aplica el cambio al dominio y se inserta la operación en la cola. Si algo falla, no se guarda nada.
- La interfaz ve el cambio de inmediato porque lee de la base local; no necesita simular el resultado.
- **Cola de comandos frente a escrituras perezosas:** la cola guarda la intención (comando) y la base local guarda su proyección. Las escrituras perezosas se reservan para datos derivados que se calculan al leer, no para datos capturados.
- La cola es persistente (sobrevive reinicios), mantiene el orden por entidad y registra estado, intentos y último error.
- **Identidad:** los registros se crean con identificadores generados en el cliente (UUID v7 o ULID), de modo que existen antes de que el servidor los vea.
- **Marcas de tiempo:** hora del evento (reloj del dispositivo), hora de ingesta y un reloj lógico híbrido para ordenar.
- **Borrados:** se marcan con `deleted_at` y se propagan como lápidas; el borrado físico ocurre tras la confirmación del servidor.
- **Reconciliación local:** si el servidor rechaza una operación de forma permanente, la base local marca el registro como rechazado y lo muestra al usuario para corregirlo; nunca se descarta en silencio.

### 7.5 Migraciones, archivos y límites

- Esquema local versionado con migraciones hacia adelante; el servidor debe aceptar clientes con esquemas anteriores durante el periodo de uso sin conexión (política de versión mínima soportada).
- Archivos adjuntos: se guardan fuera de la base, con suma de verificación, cola de subida reanudable y política de expulsión de los ya sincronizados cuando falta espacio.
- La aplicación no asume que seguirá abierta: el trabajo en segundo plano usa los mecanismos del sistema (trabajos programados), con restricciones de batería y datos.

### 7.6 Estados visibles para el usuario

- Cada registro muestra su estado de sincronización: sincronizado, pendiente, en conflicto, rechazado.
- La interfaz muestra el número de operaciones pendientes y la antigüedad de la más antigua.

### 7.7 Pruebas

- Pruebas deterministas con un servidor simulado.
- Pruebas de caos: cierre de la aplicación a mitad de una sincronización, reloj desfasado, entrega duplicada, mensajes fuera de orden y desconexión prolongada con cambio de esquema.

## 8. Reglas de sincronización

### 8.1 Modelo: híbrido (push y pull)

- **Push:** el cliente envía las operaciones de la cola en lotes, en orden, cada una con su clave de idempotencia.
- **Pull:** el cliente pide los cambios posteriores a un cursor (marca de tiempo del servidor más identificador, o un número de secuencia por organización), con paginación por clave y no por desplazamiento.
- **Por qué híbrido:** el push lleva pronto los datos de campo; el pull trae los cambios de otros usuarios y las correcciones del servidor. Solo push pierde cambios del servidor; solo pull retrasa los datos y depende del sondeo.
- **Ciclo:** al iniciar sesión, descarga completa del alcance; después, push, pull, resolución de conflictos y confirmación local. El ciclo se repite al recuperar conectividad, al abrir la aplicación y en ventanas periódicas.
- **Alcance:** cada dispositivo sincroniza solo lo que su usuario puede ver (proyectos, zonas y periodo asignados). El servidor autoriza cada pull.

### 8.2 Idempotencia y reintentos

- Cada operación lleva un identificador generado en el cliente en el momento de la acción, no al enviarla. Los reintentos reutilizan el mismo identificador.
- El servidor guarda el identificador con restricción de unicidad y el resultado, y devuelve el resultado original si recibe un duplicado.
- Las entidades usan identificadores generados por el cliente, de modo que un reintento de creación no duplica registros.
- Los archivos adjuntos se identifican por su contenido (suma de verificación), con subida reanudable por partes.
- La deduplicación se conserva al menos durante el periodo máximo de retención sin conexión.

### 8.3 Retroceso exponencial

- Solo se reintenta ante errores transitorios: tiempo de espera agotado, errores 5xx, 429 y 408. Los errores de validación (4xx) no se reintentan a ciegas.
- Retardo = mínimo(techo, base × 2^intento), con variación aleatoria; por ejemplo, base de 1 s, techo de 5 min y variación completa.
- Se respeta la cabecera `Retry-After`. Tras varios fallos consecutivos se abre un interruptor de circuito y se espera un cambio de conectividad o una ventana más larga.
- La cola nunca descarta una operación: al agotar los intentos pasa a “reintentar más tarde” o a una cola de fallidos, con alerta y camino de corrección.
- El tamaño del lote y la frecuencia se reducen cuando hay errores, para no saturar la red ni el servidor.

### 8.4 Resolución de conflictos

- **Detección:** control de concurrencia optimista. El cliente envía la versión que tenía (`base_version`); si el servidor tiene otra, responde con conflicto y el registro actual.
- **Orden:** reloj lógico híbrido. El servidor es la autoridad final del tiempo; el reloj del dispositivo no decide por sí solo.
- **Políticas por tipo de dato:**

| Tipo de dato | Política |
|---|---|
| Atributos escalares (teléfono, dirección, notas) | Última escritura gana por campo, no por fila |
| Campos calculados por el servidor (saldos, estados, aprobaciones, elegibilidad) | Gana el servidor |
| Registros de eventos (asistencia, entregas, mediciones) | Solo agregado: se conservan todas las entradas |
| Identidad, consentimiento, montos financieros, datos clínicos | Resolución manual: se conservan ambas versiones y una persona decide |
| Estados con máquina de transiciones | Se rechaza la transición inválida, aunque sea posterior |
| Retirada de consentimiento frente a otorgamiento | Gana siempre la opción más restrictiva |

- Cada resolución se registra (qué versión ganó, cuál se descartó, quién y cuándo) y es visible para el responsable del dato.

### 8.5 Otras reglas

- **Lápidas:** las eliminaciones se propagan y se conservan el tiempo suficiente para que los dispositivos sin conexión las reciban.
- **Reconstrucción:** si el cursor ya no es válido, se hace una resincronización completa del alcance; antes se advierte si hay operaciones pendientes y se permite exportarlas.
- **Reloj:** hora del evento en el dispositivo y hora del servidor para las ventanas de sincronización; ambas se guardan.
- **Volumen:** compresión, deltas por entidad y adjuntos por separado.
- **Seguridad:** canal cifrado, token por dispositivo con revocación y borrado remoto.
- **Observabilidad:** operaciones pendientes, antigüedad de la más antigua, motivos de fallo y tasa de conflictos; estos datos alimentan el indicador de frescura.
- **Pruebas:** entrega duplicada, mensajes fuera de orden, fallo a mitad de un lote, matriz de conflictos por tipo de dato y desconexión prolongada con cambio de esquema.

## 9. Seguridad y privacidad

Lista de verificación técnica. Cada punto debe tener un responsable, una evidencia y una fecha de revisión.

### 9.1 Cifrado

- ☐ TLS 1.3 en tránsito (mínimo 1.2), HSTS y gestión automatizada de certificados.
- ☐ Cifrado en reposo de bases de datos, archivos y copias de seguridad (AES-256), con claves en un gestor de claves y rotación definida.
- ☐ En el dispositivo: base local cifrada, clave en el almacén seguro del sistema, bloqueo por inactividad, copias del dispositivo cifradas y bloqueo de capturas en pantallas sensibles.
- ☐ Cifrado de campo para datos sensibles, con seudonimización: la identidad se guarda en una tabla de enlace separada, con controles más estrictos.
- ☐ Cifrado de extremo a extremo solo donde sea necesario y con sus costos aceptados: impide buscar, validar y analizar en el servidor. Es adecuado para un buzón seguro de denuncias o para documentos muy sensibles; para el resto, cifrado en reposo y en tránsito.
- ☐ Gestión de claves: generación en el cliente cuando hay cifrado de extremo a extremo, recuperación, rotación y acceso de emergencia con registro. Si se pierde la clave, se pierde el dato.

### 9.2 Autenticación

- ☐ MFA obligatorio para personal y administradores (WebAuthn/FIDO2 o TOTP; SMS como último recurso).
- ☐ Contraseñas con hash robusto (Argon2id), política de longitud, límite de intentos y recuperación que no filtre información.
- ☐ SSO para organizaciones (OIDC o SAML) con aprovisionamiento y revocación rápidos.
- ☐ Sesiones cortas con renovación rotativa, cierre remoto y límite de sesiones por rol.
- ☐ Para participantes, acceso de baja fricción (código de invitación, código de un solo uso por SMS o voz) y alternativas cuando el MFA los excluiría; el riesgo se compensa con límites de consulta y avisos sin detalles.

### 9.3 Control de acceso (RBAC)

- ☐ Roles por función (campo, coordinación, finanzas, dirección, auditoría, administración) con alcance por organización, proyecto, zona y campo.
- ☐ Reglas por atributo para casos como “solo ve datos de su zona asignada”.
- ☐ Mínimo privilegio y separación de funciones: quien registra no aprueba.
- ☐ Revisión trimestral de permisos y revocación inmediata al cambiar de rol o salir de la organización.
- ☐ Autorización en el servidor para cada lectura y escritura, incluida la sincronización.
- ☐ Aislamiento entre organizaciones verificado con pruebas: un usuario de una organización no puede acceder a datos de otra por interfaz, API, sincronización, reportes ni exportaciones.
- ☐ Acceso de emergencia con justificación, duración limitada y auditoría.
- ☐ Exportaciones y reportes como operaciones privilegiadas, con límites de volumen y registro.

### 9.4 Registros de auditoría

- ☐ Registro inmutable (solo agregado) con marca de tiempo confiable: quién, qué, cuándo, desde dónde y con qué resultado.
- ☐ Eventos: inicio y cierre de sesión, MFA, cambios de permisos, lectura y exportación de datos sensibles, cambios en el marco lógico y en las metas, aprobaciones financieras, resoluciones de conflictos e incidentes.
- ☐ Los registros no contienen datos sensibles; el acceso a ellos está restringido y tiene retención definida.
- ☐ Alertas ante patrones anómalos: acceso masivo, horarios inusuales, descargas repetidas.
- ☐ Las personas pueden ver quién accedió a sus datos.

### 9.5 Despliegue: local o nube

- ☐ Criterios de decisión: sensibilidad de los datos, requisitos legales de residencia, conectividad y capacidad local, costo, control de claves y continuidad.
- ☐ Nube: proveedor con certificaciones, región de datos definida, claves gestionadas por el cliente cuando sea posible, copias de seguridad cifradas y probadas, recuperación ante desastres con objetivos definidos y separación por organización.
- ☐ Local: control total, pero exige capacidad propia para actualizaciones, seguridad física, copias y monitoreo; se justifica por mandato legal o por falta de proveedores confiables.
- ☐ Híbrido: los datos más sensibles en infraestructura local y el resto en la nube, con reglas claras de qué va en cada lado.
- ☐ Entornos separados de desarrollo, pruebas y producción; datos sintéticos en pruebas.
- ☐ Entrega segura: análisis de dependencias y de código, gestión de secretos, firma de artefactos y control de cambios.
- ☐ Copias de seguridad 3-2-1 con pruebas de restauración periódicas y borrado seguro al terminar el contrato.

### 9.6 Cumplimiento

- ☐ RGPD (GDPR): base de legitimación, minimización, limitación de la finalidad, plazos de conservación, derechos de acceso, rectificación, supresión, portabilidad, oposición y limitación; evaluación de impacto para tratamientos de alto riesgo; registro de actividades; contratos de encargo con proveedores; transferencias internacionales; notificación de brechas en 72 horas; privacidad desde el diseño.
- ☐ HIPAA: solo aplica a entidades cubiertas y proveedores de servicios en Estados Unidos; si se tratan datos de salud en ese marco, hay que firmar acuerdos de asociado de negocio y cumplir las reglas de privacidad y seguridad. Fuera de ese marco, aplicar la normativa local de datos de salud.
- ☐ SOC 2 Type II: informe de un tercero sobre controles de seguridad, disponibilidad, confidencialidad, integridad y privacidad durante un periodo; útil cuando lo exigen financiadores o clientes.
- ☐ ISO/IEC 27001: sistema de gestión de seguridad de la información con análisis de riesgos, declaración de aplicabilidad y auditoría de certificación; se complementa con ISO 27701 cuando la privacidad es central.
- ☐ Elegir el marco por el tipo de dato, la jurisdicción y lo que exigen los financiadores, no por moda. Para una ONG con datos sensibles: RGPD como base, ISO 27001 como sistema de gestión y SOC 2 si un cliente lo pide.

### 9.7 Proveedores, ciclo de vida e incidentes

- ☐ Contrato de encargo con cada proveedor, revisión de subprocesadores, mínimos de seguridad, derecho de auditoría, notificación de brechas y salida con portabilidad.
- ☐ Inventario y clasificación de datos (público, interno, confidencial, restringido), con retención y borrado por tipo, incluidas copias y dispositivos de campo.
- ☐ Anonimización para reportes e investigación, con umbrales para grupos pequeños.
- ☐ Plan de respuesta a incidentes con roles, detección, contención, notificación a la autoridad y a las personas afectadas, recuperación y simulacros anuales.
- ☐ Capacitación anual y al ingreso, acuerdos de confidencialidad y protocolo para el personal de campo.
- ☐ Pruebas de intrusión anuales y ante cambios importantes, revisión de código y verificación de configuración.

## 10. Flujo operativo de datos

### 10.1 Quién recolecta qué, cuándo y cómo

| Dato o indicador | Quién lo recolecta | Cuándo | Cómo | Quién valida | Responsable del dato |
|---|---|---|---|---|---|
| Registro de atención o entrega (producto) | Promotor o promotora de campo | En el momento de la atención | Aplicación sin conexión; papel si no hay dispositivo | Validación automática y coordinación | Coordinación del proyecto |
| Datos del participante y consentimiento | Promotor o participante | Al ingreso y ante cambios | Aplicación o portal; voz | Sistema (campos obligatorios, consentimiento vigente) | Protección de datos |
| Calidad y oportunidad del dato | El sistema (cálculo) | Diario | Motor de indicadores | Monitoreo | Monitoreo |
| Resultados de corto plazo (conocimiento, habilidades) | Equipo de campo o facilitador | Al finalizar la actividad y a los 3 meses | Encuesta en la aplicación o en papel | Monitoreo | Responsable del indicador |
| Resultados de mediano plazo (prácticas, condiciones) | Monitoreo y evaluación | Semestral | Encuesta y datos administrativos | Monitoreo y dirección | Responsable del indicador |
| Cobertura y brecha frente a la población objetivo | Monitoreo, con fuentes externas | Trimestral | Cruce con censo o registros administrativos | Dirección | Monitoreo |
| Datos financieros | Administración | Semanal (gastos) y mensual (conciliación) | Módulo financiero y documentos | Dirección o junta | Administración |
| Incidentes, quejas y apelaciones | Cualquier persona | En el momento | Portal, buzón o teléfono | Protección de datos | Protección de datos |
| Satisfacción y confianza | Participantes | Semestral | Encuesta breve | Monitoreo | Dirección |

### 10.2 Responsables por indicador (data owners)

- Cada indicador tiene una persona responsable (no un área), una suplente y una decisión asociada.
- El responsable responde por la definición y la fórmula, el medio de verificación, el protocolo de recolección, los controles de calidad, la oportunidad y la activación de la decisión cuando se cruza un umbral.
- Asignación por tipo: producto → coordinación del proyecto; proceso → operaciones; resultado → monitoreo y evaluación; financieros → administración; derechos y privacidad → protección de datos; impacto → monitoreo con dirección.
- Revisión trimestral: calidad del dato (integridad, oportunidad, validez) y vigencia. Si la decisión ya no se toma con ese indicador, se cambia o se elimina.

### 10.3 Validación en el punto de entrada

- Tipo y formato; campos obligatorios; rangos; coherencia entre campos (fecha final posterior a la inicial; edad coherente con la fecha de nacimiento).
- Catálogos: los campos codificados se seleccionan de listas maestras; no se admiten textos libres.
- Detección de duplicados (misma persona, mismo servicio, misma fecha), con advertencia.
- Integridad referencial: la persona pertenece al proyecto; la actividad está activa; la versión del formulario es la vigente.
- Reglas temporales: sin fechas futuras; dentro del periodo del proyecto y, en gastos, dentro del periodo de la subvención.
- Consentimiento y autorización: no se registran datos sensibles sin consentimiento vigente ni datos de quien lo retiró.
- Reglas financieras: categoría elegible, tope, tasa de cambio y comprobante.
- Las mismas reglas se ejecutan sin conexión en el dispositivo; el servidor vuelve a validar al recibir, porque no se confía en el cliente. Los registros rechazados vuelven a la cola del usuario con un camino de corrección.
- Los errores duros bloquean; las advertencias exigen justificación. El sistema nunca corrige datos en silencio.

### 10.4 Cadencia de reportes visuales

| Reporte | Frecuencia | Audiencia | Contenido | Decisión que alimenta |
|---|---|---|---|---|
| Tablero operativo | Diario o semanal | Campo y coordinación | Frescura del dato, alertas, cola pendiente | Resolver barreras y cuellos de botella |
| Informe de seguimiento | Mensual | Equipo del proyecto | Productos, resultados de corto plazo, presupuesto frente a gasto, calidad del dato | Ajustar actividades y recursos |
| Informe de resultados | Trimestral | Dirección y comité | Resultados de mediano plazo, brecha de cobertura, costo de alcance, incidencias | Reasignar presupuesto y revisar la política de priorización |
| Informe a financiadores | Semestral o anual | Financiadores | Marco lógico, ejecución, financieros, aprendizajes y limitaciones | Continuidad del financiamiento |
| Informe de impacto | Anual | Dirección y junta | Indicadores de propósito y meta, comparación y aprendizajes | Continuar, escalar o rediseñar |
| Revisión de datos y privacidad | Trimestral | Protección de datos | Consentimientos, solicitudes de derechos, incidentes y accesos | Corregir prácticas |

### 10.5 Reglas de reporte

- Todos los reportes se generan de las mismas definiciones del sistema; no se consolidan hojas de cálculo manuales.
- Cada reporte muestra la frescura del dato y la cobertura del periodo.
- Cada reporte incluye las decisiones que requiere, con responsable y plazo.
- La distribución y el acceso siguen los permisos del rol; los reportes con datos desagregados aplican umbrales de anonimización para grupos pequeños.
- Los reportes entre organizaciones se publican solo agregados y con consentimiento.
