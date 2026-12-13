import { useState } from 'react';
import {
  Check,
  AlertTriangle,
  ArrowDown,
  GitBranch,
  Target,
  RefreshCw,
  ClipboardCheck,
  Download,
} from 'lucide-react';
import { PROBLEM_TREE_CASES } from '../../data/socialProjectData';
import { ProjectWorkspaceState } from '../../types/project';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

const CYCLE_PHASES = [
  {
    step: 'Fase 1',
    name: 'Identificación y diagnóstico',
    focus: 'Qué sucede, a quién y por qué',
    deliverables:
      'Árbol de problemas, mapa de involucrados, destinatarios cuantificados, línea de base y selección de estrategia óptima.',
  },
  {
    step: 'Fase 2',
    name: 'Diseño y planificación',
    focus: 'Cómo, dónde y cuándo se actúa',
    deliverables:
      'Enfoque metodológico participativo, actividades/tareas, localización física vs. ámbito territorial y calendario.',
  },
  {
    step: 'Fase 3',
    name: 'Ejecución y monitoreo',
    focus: 'Evaluación simultánea intermedia',
    deliverables:
      'Control de eficiencia (tiempo/coste), efectividad (productos entregados) y vigilancia de supuestos externos.',
  },
  {
    step: 'Fase 4',
    name: 'Evaluación y cierre',
    focus: 'Final y evaluación ex post',
    deliverables:
      'Eficacia, pertinencia, impacto, viabilidad y replicabilidad mediante indicadores CCT y medios de verificación.',
  },
];

const EVALUATOR_MODES: {
  id: ProjectWorkspaceState['evaluatorType'];
  label: string;
  note: string;
}[] = [
  {
    id: 'mixta',
    label: 'Mixta',
    note: 'Combina equipo interno cercano a la práctica con contraste externo independiente.',
  },
  {
    id: 'externa',
    label: 'Externa',
    note: 'Aporta máxima independencia y objetividad ante financiadores públicos.',
  },
  {
    id: 'interna',
    label: 'Interna',
    note: 'Más ágil y económica; requiere confianza profesional entre gerencia y evaluadores.',
  },
  {
    id: 'participativa',
    label: 'Participativa',
    note: 'Las personas beneficiarias recogen e interpretan datos junto al equipo facilitador.',
  },
];

export function InterventionWorkbench({ state, onUpdate }: Props) {
  const [stageMode, setStageMode] = useState<'tree' | 'eml' | 'cycle' | 'matriz'>('tree');
  const [activePhaseIndex, setActivePhaseIndex] = useState(0);
  const evaluatorType = state.evaluatorType;
  const setEvaluatorType = (val: ProjectWorkspaceState['evaluatorType']) =>
    onUpdate({ evaluatorType: val });

  const activeCase =
    PROBLEM_TREE_CASES.find((c) => c.id === state.selectedCaseId) ?? PROBLEM_TREE_CASES[0];

  const smartCount = Object.values(state.smartChecks).filter(Boolean).length;
  const isSmartComplete = smartCount === 5;

  const handleSelectCase = (caseId: string) => {
    const found = PROBLEM_TREE_CASES.find((c) => c.id === caseId);
    if (!found) return;
    onUpdate({
      selectedCaseId: caseId,
      customCentralProblem: found.centralProblem,
      customSmartObjective: found.smartObjective,
      smartChecks: {
        specific: true,
        measurable: true,
        achievable: true,
        relevant: true,
        timebound: true,
      },
    });
  };

  const smartItems: {
    key: keyof ProjectWorkspaceState['smartChecks'];
    letter: string;
    label: string;
    question: string;
  }[] = [
    {
      key: 'specific',
      letter: 'S',
      label: 'Específico',
      question: '¿Sin ambigüedades sobre qué cambio se logra y con qué colectivo?',
    },
    {
      key: 'measurable',
      letter: 'M',
      label: 'Medible',
      question: '¿Permite verificar el avance mediante un indicador CCT claro?',
    },
    {
      key: 'achievable',
      letter: 'A',
      label: 'Alcanzable',
      question: '¿Es realista frente a los recursos, plazos y capacidades disponibles?',
    },
    {
      key: 'relevant',
      letter: 'R',
      label: 'Relevante',
      question: '¿Responde a las necesidades reales y se alinea con el Fin del proyecto?',
    },
    {
      key: 'timebound',
      letter: 'T',
      label: 'Temporal',
      question: '¿Fija una fecha límite o plazo acotado (ej. antes de junio de 2026)?',
    },
  ];

  const activePhase = CYCLE_PHASES[activePhaseIndex];

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Workbench Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Simulador Metodológico · Área de Intervención
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Árbol de Problemas, Lógica Vertical (EML) y Ciclo de 4 Fases
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg overflow-x-auto">
          <button
            type="button"
            onClick={() => setStageMode('tree')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              stageMode === 'tree'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <GitBranch className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Árbol y Territorio</span>
          </button>
          <button
            type="button"
            onClick={() => setStageMode('eml')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              stageMode === 'eml'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Target className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Objetivos EML · SMART · CCT</span>
          </button>
          <button
            type="button"
            onClick={() => setStageMode('cycle')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              stageMode === 'cycle'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <RefreshCw className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Ciclo de 4 Fases</span>
          </button>
          <button
            type="button"
            onClick={() => setStageMode('matriz')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              stageMode === 'matriz'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <ClipboardCheck className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Matriz Evaluación</span>
          </button>
        </div>
      </div>

      {/* Main Split */}
      <div className="grid grid-cols-1 lg:grid-cols-12">
        {/* Stage */}
        <div className="lg:col-span-7 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8]">
          {stageMode === 'tree' && (
            <div className="space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#57534E]">
                <span>Flujo causal: Causas raíz → Problema central → Efectos</span>
                <span className="font-mono tabular-nums">Caso: {activeCase.title}</span>
              </div>

              {/* Error crítico a evitar */}
              <div className="p-3.5 bg-[#9A3412]/5 border border-[#9A3412]/25 rounded-lg flex items-start gap-2.5">
                <AlertTriangle
                  className="w-4 h-4 text-[#9A3412] shrink-0 mt-0.5"
                  aria-hidden="true"
                />
                <div className="text-xs leading-relaxed text-[#292524]">
                  <span className="font-semibold text-[#9A3412]">
                    Error crítico evitado en el tronco:{' '}
                  </span>
                  No formules el problema como falta de un servicio (
                  <span className="italic">«{activeCase.serviceGapMistake}»</span>), sino como el
                  déficit social real que padece la población.
                </div>
              </div>

              {/* Copa: Efectos */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                <div className="text-xs font-mono uppercase tracking-wider text-[#9A3412] mb-2.5">
                  Copa · Efectos si no se interviene
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  {activeCase.effects.map((effect, idx) => (
                    <div
                      key={idx}
                      className="p-3 bg-white border border-[#E7E2D8] rounded-md text-xs leading-relaxed text-[#292524]"
                    >
                      <span className="font-mono text-[#78716C] block mb-1">Efecto 0{idx + 1}</span>
                      {effect}
                    </div>
                  ))}
                </div>
              </div>

              <div className="flex justify-center text-[#78716C]" aria-hidden="true">
                <ArrowDown className="w-4 h-4 rotate-180" />
              </div>

              {/* Tronco */}
              <div className="p-4 bg-[#14532D]/6 border border-[#14532D]/30 rounded-lg">
                <label
                  htmlFor="central-problem-input"
                  className="block text-xs font-mono uppercase tracking-wider text-[#14532D] mb-2"
                >
                  Tronco · Problema central (editable para tu proyecto)
                </label>
                <textarea
                  id="central-problem-input"
                  rows={2}
                  value={state.customCentralProblem}
                  onChange={(e) => onUpdate({ customCentralProblem: e.target.value })}
                  className="w-full px-3 py-2 text-sm font-medium text-[#1C1917] bg-white border border-[#D6CEBE] rounded-md focus:outline-none focus-visible:ring-2 focus-visible:ring-[#14532D]"
                />
              </div>

              <div className="flex justify-center text-[#78716C]" aria-hidden="true">
                <ArrowDown className="w-4 h-4 rotate-180" />
              </div>

              {/* Raíces */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                <div className="text-xs font-mono uppercase tracking-wider text-[#14532D] mb-2.5">
                  Raíces · Causas sobre las que actuarán las actividades
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  {activeCase.causes.map((cause, idx) => (
                    <div
                      key={idx}
                      className="p-3 bg-white border border-[#E7E2D8] rounded-md text-xs leading-relaxed text-[#292524]"
                    >
                      <span className="font-mono text-[#14532D] block mb-1">Causa 0{idx + 1}</span>
                      {cause}
                    </div>
                  ))}
                </div>
              </div>

              {/* Localización física vs Ámbito territorial */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
                <div className="p-3.5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs">
                  <span className="font-mono uppercase text-[#57534E] block mb-1">
                    Localización física (lugar exacto)
                  </span>
                  <span className="text-[#1C1917]">{activeCase.physicalLocation}</span>
                </div>
                <div className="p-3.5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs">
                  <span className="font-mono uppercase text-[#57534E] block mb-1">
                    Ámbito territorial (alcance geográfico)
                  </span>
                  <span className="text-[#1C1917]">{activeCase.territorialScope}</span>
                </div>
              </div>
            </div>
          )}

          {stageMode === 'eml' && (
            <div className="space-y-6">
              {/* Vertical Logic Cascade EML */}
              <div className="space-y-2.5">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                  Lógica vertical del Marco Lógico (de abajo hacia arriba: logros, no tareas)
                </div>

                <div className="p-3.5 bg-[#1E3A8A]/6 border border-[#1E3A8A]/25 rounded-lg">
                  <div className="text-[11px] font-mono uppercase text-[#1E3A8A]">
                    4. Fin (Impacto superior al que contribuye · Clásico: Objetivo General)
                  </div>
                  <p className="text-xs text-[#1C1917] mt-1 leading-relaxed">
                    {activeCase.emlLevels.fin}
                  </p>
                </div>

                <div className="p-3.5 bg-[#14532D]/6 border border-[#14532D]/30 rounded-lg">
                  <div className="text-[11px] font-mono uppercase text-[#14532D]">
                    3. Propósito único del proyecto (Clásico: Objetivo Específico SMART)
                  </div>
                  <textarea
                    id="smart-objective-input"
                    rows={2}
                    value={state.customSmartObjective}
                    onChange={(e) => onUpdate({ customSmartObjective: e.target.value })}
                    aria-label="Objetivo específico SMART editable"
                    className="w-full mt-1.5 px-3 py-2 text-xs font-medium text-[#1C1917] bg-white border border-[#D6CEBE] rounded-md focus:outline-none focus-visible:ring-2 focus-visible:ring-[#14532D]"
                  />
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div className="p-3.5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                    <div className="text-[11px] font-mono uppercase text-[#78350F] mb-1.5">
                      2. Componentes / Resultados (bienes o servicios entregados)
                    </div>
                    <ul className="space-y-1 text-xs text-[#292524]">
                      {activeCase.emlLevels.componentes.map((comp) => (
                        <li key={comp}>· {comp}</li>
                      ))}
                    </ul>
                  </div>

                  <div className="p-3.5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                    <div className="text-[11px] font-mono uppercase text-[#57534E] mb-1.5">
                      1. Actividades clave (medios operativos)
                    </div>
                    <ul className="space-y-1 text-xs text-[#292524]">
                      {activeCase.emlLevels.actividades.map((act) => (
                        <li key={act}>· {act}</li>
                      ))}
                    </ul>
                  </div>
                </div>
              </div>

              {/* Indicador CCT + Verificación */}
              <div className="pt-4 border-t border-[#E7E2D8] space-y-3">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                  Desglose CCT del indicador (Cantidad · Calidad · Tiempo) + Línea de base
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  <div className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs">
                    <span className="font-mono text-[#14532D] block mb-1">Cantidad</span>
                    {activeCase.indicatorCCT.cantidad}
                  </div>
                  <div className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs">
                    <span className="font-mono text-[#14532D] block mb-1">Calidad</span>
                    {activeCase.indicatorCCT.calidad}
                  </div>
                  <div className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs">
                    <span className="font-mono text-[#14532D] block mb-1">Tiempo</span>
                    {activeCase.indicatorCCT.tiempo}
                  </div>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 text-xs">
                  <div className="p-3 bg-white border border-[#E7E2D8] rounded-lg">
                    <span className="font-semibold text-[#1C1917]">Línea de base: </span>
                    <span className="text-[#57534E]">{activeCase.baseline}</span>
                  </div>
                  <div className="p-3 bg-white border border-[#E7E2D8] rounded-lg">
                    <span className="font-semibold text-[#1C1917]">Medio de verificación: </span>
                    <span className="text-[#57534E]">{activeCase.verificationMethod}</span>
                  </div>
                </div>
              </div>
            </div>
          )}

          {stageMode === 'cycle' && (
            <div className="space-y-6">
              <p className="text-sm text-[#57534E] leading-relaxed">
                Explora el ciclo secuencial y retroalimentado de cuatro fases: cada etapa alimenta a
                la siguiente y la evaluación final o ex post retroalimenta nuevos diagnósticos.
              </p>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
                {CYCLE_PHASES.map((phase, idx) => {
                  const active = idx === activePhaseIndex;
                  return (
                    <button
                      key={phase.step}
                      type="button"
                      onClick={() => setActivePhaseIndex(idx)}
                      className={`p-3 rounded-lg border text-left transition-colors cursor-pointer ${
                        active
                          ? 'bg-[#14532D] text-white border-[#14532D]'
                          : 'bg-[#FBF9F5] text-[#1C1917] border-[#E7E2D8] hover:bg-white'
                      }`}
                    >
                      <div
                        className={`text-[11px] font-mono ${
                          active ? 'text-white/80' : 'text-[#78716C]'
                        }`}
                      >
                        {phase.step}
                      </div>
                      <div className="text-xs font-semibold mt-0.5 leading-snug">{phase.name}</div>
                    </button>
                  );
                })}
              </div>

              <div className="p-5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-3">
                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <h5 className="text-lg font-serif font-semibold text-[#1C1917]">
                    {activePhase.step}: {activePhase.name}
                  </h5>
                  <span className="text-xs font-mono text-[#14532D]">{activePhase.focus}</span>
                </div>
                <p className="text-sm text-[#292524] leading-relaxed">{activePhase.deliverables}</p>
              </div>

              <div className="pt-3 border-t border-[#E7E2D8] space-y-2.5">
                <div className="text-xs font-mono uppercase tracking-wider text-[#9A3412]">
                  Cuatro errores frecuentes a revisar antes de presentar el proyecto
                </div>
                <ul className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 text-xs text-[#292524]">
                  <li className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-md">
                    1. Objetivos vagos o multidimensionales («reducir la marginalidad») imposibles de
                    medir.
                  </li>
                  <li className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-md">
                    2. Mezclar en un mismo enunciado objetivo específico, resultados y actividades.
                  </li>
                  <li className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-md">
                    3. Empezar definiendo actividades para deducir después qué objetivos logran.
                  </li>
                  <li className="p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-md">
                    4. Plantear metas desproporcionadas para el tiempo y el presupuesto disponibles.
                  </li>
                </ul>
              </div>
            </div>
          )}

          {stageMode === 'matriz' && (
            <div className="space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                    Matriz de Evaluación e Indicadores (CCT + Triangulación)
                  </div>
                  <p className="text-xs text-[#57534E] mt-1">
                    Cada nivel tiene indicadores independientes sin mezclar realización física con
                    propósito.
                  </p>
                </div>

                <button
                  type="button"
                  onClick={() => {
                    const rows = [
                      [
                        'Nivel',
                        'Tipo de Indicador',
                        'Indicador CCT (Cantidad · Calidad · Tiempo)',
                        'Fuente de Verificación',
                        'Técnica (Triangulación)',
                      ],
                      [
                        'Fin / Obj. General',
                        'Impacto (ex post)',
                        activeCase.emlLevels.fin,
                        'Estadísticas públicas / estudio ex post a 12 meses',
                        'Cuantitativa + Cualitativa (grupos discusión)',
                      ],
                      [
                        'Propósito / Obj. Específico',
                        'Resultado / Efecto directo',
                        `${activeCase.indicatorCCT.cantidad} · ${activeCase.indicatorCCT.calidad} · ${activeCase.indicatorCCT.tiempo}`,
                        activeCase.verificationMethod,
                        'Cuantitativa (censo/escala) + Entrevistas',
                      ],
                      [
                        'Componentes / Resultados',
                        'Producto y cobertura',
                        `100 % de los ${activeCase.emlLevels.componentes.length} componentes entregados según estándar de calidad al mes 10`,
                        'Registros de asistencia, actas de red y cuestionarios',
                        'Triangulación + Matriz participativa',
                      ],
                      [
                        'Actividades / Gestión',
                        'Realización y eficiencia (derivado)',
                        'Ejecución >= 95 % del cronograma dentro del presupuesto (coste por participante)',
                        'Contabilidad analítica, facturas y partes mensuales',
                        'Monitoreo continuo físico-financiero',
                      ],
                    ];
                    const csv =
                      '\uFEFF' +
                      rows.map((r) => r.map((c) => `"${c.replace(/"/g, '""')}"`).join(';')).join('\n');
                    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
                    const url = URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = `matriz_evaluacion_${activeCase.id}.csv`;
                    document.body.appendChild(a);
                    a.click();
                    document.body.removeChild(a);
                    URL.revokeObjectURL(url);
                  }}
                  className="inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium text-white bg-[#14532D] hover:bg-[#0F3F22] rounded-md transition-colors cursor-pointer whitespace-nowrap shrink-0"
                >
                  <Download className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Exportar matriz CSV</span>
                </button>
              </div>

              {/* Modalidad de evaluación */}
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                {EVALUATOR_MODES.map((m) => {
                  const selected = evaluatorType === m.id;
                  return (
                    <button
                      key={m.id}
                      type="button"
                      onClick={() => setEvaluatorType(m.id)}
                      className={`p-2.5 rounded-lg border text-left text-xs transition-colors cursor-pointer ${
                        selected
                          ? 'bg-[#14532D] text-white border-[#14532D]'
                          : 'bg-[#FBF9F5] text-[#1C1917] border-[#E7E2D8] hover:bg-white'
                      }`}
                    >
                      <div className="font-semibold">Eval. {m.label}</div>
                    </button>
                  );
                })}
              </div>
              <p className="text-xs text-[#57534E] bg-[#FBF9F5] border border-[#E7E2D8] rounded-md px-3.5 py-2.5">
                {EVALUATOR_MODES.find((m) => m.id === evaluatorType)?.note}
              </p>

              {/* 4-Level Evaluation Matrix Table */}
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] font-mono text-[11px] uppercase text-[#57534E]">
                      <th className="py-2.5 pr-3 font-medium">Nivel y Tipo</th>
                      <th className="py-2.5 px-3 font-medium">Indicador CCT</th>
                      <th className="py-2.5 px-3 font-medium">Verificación</th>
                      <th className="py-2.5 pl-3 font-medium">Técnica</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF]">
                    <tr className="hover:bg-[#FBF9F5]">
                      <td className="py-3 pr-3 align-top">
                        <div className="font-semibold text-[#1E3A8A]">Fin / General</div>
                        <div className="text-[11px] font-mono text-[#78716C]">Impacto (ex post)</div>
                      </td>
                      <td className="py-3 px-3 align-top text-[#292524] leading-relaxed">
                        {activeCase.emlLevels.fin}
                      </td>
                      <td className="py-3 px-3 align-top text-[#57534E]">
                        Fuente externa oficial + seguimiento a 12 meses
                      </td>
                      <td className="py-3 pl-3 align-top text-[#57534E]">
                        Cuantitativa + grupos de discusión
                      </td>
                    </tr>
                    <tr className="hover:bg-[#FBF9F5]">
                      <td className="py-3 pr-3 align-top">
                        <div className="font-semibold text-[#14532D]">Propósito (SMART)</div>
                        <div className="text-[11px] font-mono text-[#78716C]">
                          Efecto directo / Eficacia
                        </div>
                      </td>
                      <td className="py-3 px-3 align-top text-[#292524] leading-relaxed">
                        {activeCase.indicatorCCT.cantidad} · {activeCase.indicatorCCT.calidad} ·{' '}
                        {activeCase.indicatorCCT.tiempo}
                      </td>
                      <td className="py-3 px-3 align-top text-[#57534E]">
                        {activeCase.verificationMethod} (Fuente interna)
                      </td>
                      <td className="py-3 pl-3 align-top text-[#57534E]">
                        Censo / escala + entrevistas
                      </td>
                    </tr>
                    <tr className="hover:bg-[#FBF9F5]">
                      <td className="py-3 pr-3 align-top">
                        <div className="font-semibold text-[#78350F]">Componentes</div>
                        <div className="text-[11px] font-mono text-[#78716C]">
                          Producto y cobertura
                        </div>
                      </td>
                      <td className="py-3 px-3 align-top text-[#292524] leading-relaxed">
                        100 % de los {activeCase.emlLevels.componentes.length} servicios entregados
                        con perspectiva de género y sin barreras de acceso
                      </td>
                      <td className="py-3 px-3 align-top text-[#57534E]">
                        Partes de asistencia, actas y encuestas anónimas
                      </td>
                      <td className="py-3 pl-3 align-top text-[#57534E]">
                        Matrices participativas + observación
                      </td>
                    </tr>
                    <tr className="hover:bg-[#FBF9F5]">
                      <td className="py-3 pr-3 align-top">
                        <div className="font-semibold text-[#1C1917]">Actividades</div>
                        <div className="text-[11px] font-mono text-[#78716C]">
                          Realización y eficiencia
                        </div>
                      </td>
                      <td className="py-3 px-3 align-top text-[#292524] leading-relaxed">
                        ≥ 95 % del cronograma cumplido y ratio coste por participante dentro del
                        presupuesto
                      </td>
                      <td className="py-3 px-3 align-top text-[#57534E]">
                        Contabilidad por actividades, facturas y monitoreo
                      </td>
                      <td className="py-3 pl-3 align-top text-[#57534E]">
                        Análisis coste-efectividad
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </div>

        {/* Control Deck */}
        <div className="lg:col-span-5 p-6 lg:p-8 bg-[#FBF9F5] space-y-6">
          <div>
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-2.5">
              1. Caso práctico de referencia
            </div>
            <div className="space-y-2">
              {PROBLEM_TREE_CASES.map((item) => {
                const selected = item.id === activeCase.id;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => handleSelectCase(item.id)}
                    className={`w-full text-left px-3.5 py-2.5 rounded-lg border text-sm transition-colors cursor-pointer ${
                      selected
                        ? 'bg-white border-[#14532D] text-[#1C1917] font-medium'
                        : 'bg-transparent border-[#E7E2D8] text-[#57534E] hover:bg-white hover:text-[#1C1917]'
                    }`}
                  >
                    {item.title}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="pt-4 border-t border-[#E7E2D8] space-y-2.5">
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
              2. Destinatarios caracterizados (sin etiquetas vagas)
            </div>
            <div className="text-xs space-y-2 text-[#292524]">
              <p>
                <span className="font-semibold text-[#1C1917]">Directos:</span>{' '}
                {activeCase.directBeneficiaries}
              </p>
              <p>
                <span className="font-semibold text-[#1C1917]">Indirectos:</span>{' '}
                {activeCase.indirectBeneficiaries}
              </p>
            </div>
          </div>

          <div className="pt-4 border-t border-[#E7E2D8] space-y-3">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                3. Auditoría SMART ({smartCount}/5)
              </span>
              <span
                className={`inline-flex items-center gap-1.5 text-xs font-medium ${
                  isSmartComplete ? 'text-[#14532D]' : 'text-[#9A3412]'
                }`}
              >
                {isSmartComplete ? (
                  <>
                    <Check className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>VÁLIDO</span>
                  </>
                ) : (
                  <>
                    <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>REVISAR CRITERIOS</span>
                  </>
                )}
              </span>
            </div>

            <div className="space-y-1.5">
              {smartItems.map((criterion) => {
                const checked = state.smartChecks[criterion.key];
                return (
                  <label
                    key={criterion.key}
                    className="flex items-start gap-3 p-2.5 rounded-md bg-white border border-[#E7E2D8] cursor-pointer hover:border-[#D6CEBE] transition-colors"
                  >
                    <input
                      type="checkbox"
                      checked={checked}
                      onChange={(e) =>
                        onUpdate({
                          smartChecks: {
                            ...state.smartChecks,
                            [criterion.key]: e.target.checked,
                          },
                        })
                      }
                      className="mt-0.5 accent-[#14532D] w-4 h-4 shrink-0"
                    />
                    <div className="text-xs leading-snug">
                      <span className="font-semibold text-[#1C1917]">
                        {criterion.letter} · {criterion.label}:{' '}
                      </span>
                      <span className="text-[#57534E]">{criterion.question}</span>
                    </div>
                  </label>
                );
              })}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
