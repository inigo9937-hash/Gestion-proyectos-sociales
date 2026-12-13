import { useState } from 'react';
import { ShieldCheck, AlertCircle, Layers, Users } from 'lucide-react';
import {
  GOVERNANCE_CHECKLIST_ITEMS,
  GOVERNANCE_SCENARIOS,
} from '../../data/socialProjectData';
import { ProjectWorkspaceState } from '../../types/project';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

const STAKEHOLDERS_MAP = [
  {
    actor: 'Servicios Sociales Municipales y Centros Educativos',
    position: 'Aliado clave',
    strength: 'Alta',
    purpose: 'Derivación temprana de participantes y validación conjunta de itinerarios.',
    mechanism: 'Mesa técnica bilateral mensual + actas de seguimiento.',
  },
  {
    actor: 'Entidad Financiadora / Administración Pública',
    position: 'Aliado normativo',
    strength: 'Muy alta',
    purpose: 'Aprobación de reformulaciones, seguimiento físico-financiero y rendición.',
    mechanism: 'Informes semestrales de avance y auditoría de cierre.',
  },
  {
    actor: 'Comunidad destinataria y asociaciones vecinales',
    position: 'Protagonista (evitar escaparate)',
    strength: 'Media-Alta',
    purpose: 'Codiseño de horarios, detección de barreras reales y apropiación del proyecto.',
    mechanism: 'Asamblea trimestral participativa y comisión mixta.',
  },
  {
    actor: 'Sectores opositores o escépticos locales',
    position: 'Resistencia / Desconfianza',
    strength: 'Media',
    purpose: 'Prevenir rumores y conflictos vecinales mediante información transparente.',
    mechanism: 'Puertas abiertas, comunicación clara de resultados y mediación comunitaria.',
  },
];

export function GovernanceWorkbench({ state, onUpdate }: Props) {
  const [viewMode, setViewMode] = useState<'niveles' | 'actores'>('niveles');
  const [selectedScenarioId, setSelectedScenarioId] = useState(GOVERNANCE_SCENARIOS[0].id);
  const scenario =
    GOVERNANCE_SCENARIOS.find((s) => s.id === selectedScenarioId) ?? GOVERNANCE_SCENARIOS[0];

  const completedCount = GOVERNANCE_CHECKLIST_ITEMS.filter(
    (item) => state.governanceChecklist[item.id]
  ).length;

  const toggleCheck = (id: string) => {
    onUpdate({
      governanceChecklist: {
        ...state.governanceChecklist,
        [id]: !state.governanceChecklist[id],
      },
    });
  };

  const levels = [
    {
      name: 'Estratégico (Patronato / Junta)',
      role: 'Nivel estratégico y normativo',
      scope:
        'Identidad, grandes prioridades, planes estratégicos de largo plazo y capacidad institucional.',
    },
    {
      name: 'Programático (Dirección Técnica)',
      role: 'Nivel programático (bisagra táctica)',
      scope:
        'Conecta la cúspide con el terreno: cartera de programas, control físico-financiero y supuestos.',
    },
    {
      name: 'Operativo (Coordinación)',
      role: 'Nivel operativo',
      scope:
        'Diseño y ejecución diaria acotada en plazo y presupuesto, contratación supervisada y equipo.',
    },
  ];

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Simulador de Gobernanza, Riesgos y Actores · Área Directiva
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Niveles de Decisión, Control Proactivo y Mapeo de Stakeholders
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg">
          <button
            type="button"
            onClick={() => setViewMode('niveles')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              viewMode === 'niveles'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Layers className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Niveles y Desviaciones</span>
          </button>
          <button
            type="button"
            onClick={() => setViewMode('actores')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              viewMode === 'actores'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Users className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Actores y Participación</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12">
        {/* Interactive Stage */}
        <div className="lg:col-span-7 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8] space-y-6">
          {viewMode === 'niveles' ? (
            <>
              <div>
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs font-mono uppercase tracking-wider text-[#57534E] mb-3">
                  <span>Coordinación vertical y horizontal (3 niveles)</span>
                  <span className="text-[#1E3A8A]">Capacidad real primero</span>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  {levels.map((lvl) => {
                    const isPrimary = scenario.primaryLevel === lvl.name;
                    return (
                      <div
                        key={lvl.name}
                        className={`p-3.5 rounded-lg border transition-colors ${
                          isPrimary
                            ? 'bg-[#1E3A8A]/6 border-[#1E3A8A]'
                            : 'bg-[#FBF9F5] border-[#E7E2D8]'
                        }`}
                      >
                        <div className="text-[11px] font-mono text-[#57534E] mb-0.5">
                          {lvl.role}
                        </div>
                        <div className="text-xs font-semibold text-[#1C1917] mb-1.5">
                          {lvl.name}
                        </div>
                        <p className="text-xs text-[#57534E] leading-relaxed">{lvl.scope}</p>
                        {isPrimary && (
                          <div className="mt-2 pt-2 border-t border-[#1E3A8A]/20 text-[11px] font-mono text-[#1E3A8A]">
                            DECISOR PRINCIPAL AQUÍ
                          </div>
                        )}
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* Scenario selector */}
              <div>
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-2.5">
                  Escenarios críticos de ejecución y supuestos externos
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {GOVERNANCE_SCENARIOS.map((item) => {
                    const selected = item.id === scenario.id;
                    return (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => setSelectedScenarioId(item.id)}
                        className={`text-left p-3 rounded-lg border text-xs transition-colors cursor-pointer ${
                          selected
                            ? 'bg-[#1E3A8A] text-white border-[#1E3A8A]'
                            : 'bg-[#FBF9F5] text-[#1C1917] border-[#E7E2D8] hover:bg-white'
                        }`}
                      >
                        <div className="font-medium leading-snug">{item.title}</div>
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Scenario protocol response */}
              <div className="p-5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-3.5">
                <div className="flex items-start gap-2.5">
                  <AlertCircle
                    className="w-4 h-4 text-[#9A3412] shrink-0 mt-0.5"
                    aria-hidden="true"
                  />
                  <div className="text-xs leading-relaxed text-[#292524]">
                    <span className="font-semibold text-[#1C1917]">Señal de alerta: </span>
                    {scenario.trigger}
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 pt-3 border-t border-[#E7E2D8]">
                  <div>
                    <div className="text-[11px] font-mono uppercase text-[#1E3A8A] mb-1">
                      Acción correctiva proactiva
                    </div>
                    <p className="text-xs text-[#292524] leading-relaxed">
                      {scenario.earlyCorrectiveAction}
                    </p>
                  </div>
                  <div>
                    <div className="text-[11px] font-mono uppercase text-[#14532D] mb-1">
                      Control de calidad
                    </div>
                    <p className="text-xs text-[#292524] leading-relaxed">
                      {scenario.qualityCheck}
                    </p>
                  </div>
                  <div>
                    <div className="text-[11px] font-mono uppercase text-[#78350F] mb-1">
                      Evidencia y Accountability
                    </div>
                    <p className="text-xs text-[#292524] leading-relaxed">
                      {scenario.accountabilityOutput}
                    </p>
                  </div>
                </div>
              </div>
            </>
          ) : (
            <div className="space-y-5">
              <div>
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-1.5">
                  Matriz de actores clave (Stakeholders) y coordinación externa
                </div>
                <p className="text-xs text-[#57534E] leading-relaxed">
                  Precisa con qué agentes se coordina la entidad, su posición e intensidad, para qué
                  y mediante qué mecanismo periódico, evitando la participación meramente simbólica.
                </p>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] text-[11px] font-mono uppercase tracking-wider text-[#57534E]">
                      <th className="py-2.5 pr-3 font-medium">Actor</th>
                      <th className="py-2.5 px-3 font-medium">Posición / Fuerza</th>
                      <th className="py-2.5 px-3 font-medium">Para qué</th>
                      <th className="py-2.5 pl-3 font-medium">Mecanismo y frecuencia</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF] text-xs">
                    {STAKEHOLDERS_MAP.map((row) => (
                      <tr key={row.actor} className="hover:bg-[#FBF9F5]">
                        <td className="py-3 pr-3 font-medium text-[#1C1917]">{row.actor}</td>
                        <td className="py-3 px-3 text-[#57534E]">
                          <div>{row.position}</div>
                          <div className="font-mono text-[11px] text-[#78716C]">
                            Fuerza: {row.strength}
                          </div>
                        </td>
                        <td className="py-3 px-3 text-[#292524] leading-relaxed">{row.purpose}</td>
                        <td className="py-3 pl-3 text-[#57534E] leading-relaxed">
                          {row.mechanism}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="p-4 bg-[#1E3A8A]/5 border border-[#1E3A8A]/25 rounded-lg text-xs text-[#292524] leading-relaxed">
                <span className="font-semibold text-[#1E3A8A]">
                  Principio de marco institucional:{' '}
                </span>
                El diseño y alcance del proyecto deben ajustarse a la capacidad real de gestión,
                contratación y seguimiento de la entidad anfitriona, y nunca a la inversa.
              </div>
            </div>
          )}
        </div>

        {/* Checklist Deck */}
        <div className="lg:col-span-5 p-6 lg:p-8 bg-[#FBF9F5] space-y-4">
          <div className="flex items-start justify-between gap-3">
            <div>
              <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                Auditoría de Gobernanza y Evidencia
              </div>
              <p className="text-xs text-[#57534E] mt-1">
                Verifica mecanismos internos de control, cuidado del equipo y rendición de cuentas.
              </p>
            </div>
            <div className="text-xs font-mono tabular-nums text-[#1E3A8A] flex items-center gap-1.5 shrink-0">
              <ShieldCheck className="w-4 h-4" aria-hidden="true" />
              <span>
                {completedCount}/{GOVERNANCE_CHECKLIST_ITEMS.length}
              </span>
            </div>
          </div>

          <div className="space-y-2">
            {GOVERNANCE_CHECKLIST_ITEMS.map((item) => {
              const checked = Boolean(state.governanceChecklist[item.id]);
              return (
                <label
                  key={item.id}
                  className="flex items-start gap-3 p-3 bg-white border border-[#E7E2D8] rounded-lg cursor-pointer hover:border-[#D6CEBE] transition-colors"
                >
                  <input
                    type="checkbox"
                    checked={checked}
                    onChange={() => toggleCheck(item.id)}
                    className="mt-0.5 accent-[#1E3A8A] w-4 h-4 shrink-0"
                  />
                  <div className="text-xs leading-relaxed">
                    <span className="font-mono text-[#1E3A8A] mr-1.5">{item.area} ·</span>
                    <span className={checked ? 'text-[#1C1917] font-medium' : 'text-[#57534E]'}>
                      {item.label}
                    </span>
                  </div>
                </label>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}
