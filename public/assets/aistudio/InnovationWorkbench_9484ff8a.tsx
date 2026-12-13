import { useState } from 'react';
import { FlaskConical, Plus, Trash2, CheckCircle2 } from 'lucide-react';
import { INNOVATION_CHECKLIST_ITEMS } from '../../data/socialProjectData';
import { InnovationPilotItem, ProjectWorkspaceState } from '../../types/project';
import { computeWorkspaceMetrics, formatEuro } from '../../utils/projectMetrics';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

const INNOVATION_TYPES: ProjectWorkspaceState['innovationType'][] = [
  'Metodológica / Servicio',
  'Digital / Tecnológica',
  'Organizativa / Gobernanza',
  'Alianzas / Financiación',
];

const READINESS_LEVELS = [
  { level: 1, title: '1. Exploración', note: 'Investigación de brecha y vigilancia' },
  { level: 2, title: '2. Prototipo', note: 'Co-diseño de PMV social' },
  { level: 3, title: '3. Piloto real', note: 'Prueba acotada (6–12 semanas)' },
  { level: 4, title: '4. Validado', note: 'Evidencia frente a línea base' },
  { level: 5, title: '5. Transferible', note: 'Manual abierto y escalado' },
];

const PILOT_STATUSES: InnovationPilotItem['status'][] = [
  'En diseño',
  'En piloto',
  'Validado',
  'Descartado',
];

export function InnovationWorkbench({ state, onUpdate }: Props) {
  const [newTitle, setNewTitle] = useState('');
  const [newFocus, setNewFocus] = useState('');
  const [newMetric, setNewMetric] = useState('');
  const [newCost, setNewCost] = useState(850);

  const { totalInnovationCost, validatedPilotsCount, grandTotalBudget } =
    computeWorkspaceMetrics(state);

  const checklistScore = INNOVATION_CHECKLIST_ITEMS.filter(
    (item) => state.innovationChecklist?.[item.id]
  ).length;

  const handleAddPilot = () => {
    if (!newTitle.trim()) return;
    const next: InnovationPilotItem = {
      id: `pil-${Date.now()}`,
      title: newTitle.trim(),
      focus: newFocus.trim() || 'Mejora de cobertura o adherencia',
      validationMetric: newMetric.trim() || 'Comparativa frente a cohorte base',
      pilotCost: Math.max(0, newCost),
      status: 'En diseño',
    };
    onUpdate({ innovationPilots: [...state.innovationPilots, next] });
    setNewTitle('');
    setNewFocus('');
    setNewMetric('');
  };

  const handleUpdatePilot = (id: string, patch: Partial<InnovationPilotItem>) => {
    onUpdate({
      innovationPilots: state.innovationPilots.map((p) => (p.id === id ? { ...p, ...patch } : p)),
    });
  };

  const handleRemovePilot = (id: string) => {
    if (state.innovationPilots.length <= 1) return;
    onUpdate({
      innovationPilots: state.innovationPilots.filter((p) => p.id !== id),
    });
  };

  const innovationSharePct =
    grandTotalBudget > 0 ? ((totalInnovationCost / grandTotalBudget) * 100).toFixed(1) : '0.0';

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Laboratorio I+D+i Social · Experimentación y Transferencia
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Hipótesis de Innovación, Cartera de Pilotos y Madurez (Manual de Oslo)
          </h4>
        </div>

        <div className="flex items-center gap-4 text-xs font-mono tabular-nums text-[#57534E]">
          <span>
            Pilotos validados:{' '}
            <strong className="text-[#14532D]">
              {validatedPilotsCount}/{state.innovationPilots.length}
            </strong>
          </span>
          <span>
            Inversión I+D+i:{' '}
            <strong className="text-[#4C1D95]">
              {formatEuro(totalInnovationCost)} ({innovationSharePct}%)
            </strong>
          </span>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12">
        {/* Main Laboratory Stage */}
        <div className="lg:col-span-8 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8] space-y-6">
          {/* Oslo Innovation Type & Hypothesis */}
          <div className="space-y-3">
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
              1. Tipología de innovación social (Manual de Oslo)
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2">
              {INNOVATION_TYPES.map((type) => {
                const active = state.innovationType === type;
                return (
                  <button
                    key={type}
                    type="button"
                    onClick={() => onUpdate({ innovationType: type })}
                    className={`px-3 py-2.5 text-left text-xs font-medium rounded-lg border transition-colors cursor-pointer ${
                      active
                        ? 'bg-[#4C1D95] text-white border-[#4C1D95]'
                        : 'bg-[#FBF9F5] text-[#1C1917] border-[#E7E2D8] hover:bg-white'
                    }`}
                  >
                    {type}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="space-y-2">
            <label
              htmlFor="innovation-hypothesis-input"
              className="block text-xs font-mono uppercase tracking-wider text-[#57534E]"
            >
              2. Hipótesis verificable del proyecto («Si introducimos X, mediremos Y mejora»)
            </label>
            <textarea
              id="innovation-hypothesis-input"
              rows={2}
              value={state.innovationHypothesis}
              onChange={(e) => onUpdate({ innovationHypothesis: e.target.value })}
              className="w-full px-3.5 py-2.5 text-sm bg-[#FBF9F5] border border-[#D6CEBE] rounded-lg text-[#1C1917] focus:outline-none focus-visible:ring-2 focus-visible:ring-[#4C1D95]"
            />
          </div>

          {/* Readiness Ladder (1-5) */}
          <div className="space-y-2.5">
            <div className="flex items-center justify-between text-xs">
              <span className="font-mono uppercase tracking-wider text-[#57534E]">
                3. Escala de madurez y transferibilidad (nivel {state.innovationReadiness}/5)
              </span>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-5 gap-2">
              {READINESS_LEVELS.map((item) => {
                const selected = state.innovationReadiness === item.level;
                const reached = state.innovationReadiness >= item.level;
                return (
                  <button
                    key={item.level}
                    type="button"
                    onClick={() => onUpdate({ innovationReadiness: item.level })}
                    className={`p-3 rounded-lg border text-left transition-colors cursor-pointer ${
                      selected
                        ? 'bg-[#4C1D95] text-white border-[#4C1D95]'
                        : reached
                          ? 'bg-[#4C1D95]/8 text-[#1C1917] border-[#4C1D95]/30'
                          : 'bg-[#FBF9F5] text-[#57534E] border-[#E7E2D8] hover:bg-white'
                    }`}
                  >
                    <div className="text-xs font-semibold">{item.title}</div>
                    <div
                      className={`text-[11px] mt-1 leading-snug ${
                        selected ? 'text-white/85' : 'text-[#78716C]'
                      }`}
                    >
                      {item.note}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>

          {/* Pilot Portfolio Table */}
          <div className="space-y-3 pt-2">
            <div className="flex items-center justify-between">
              <span className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                4. Cartera de prototipos y pilotos (sincronizada con presupuesto y Excel)
              </span>
              <span className="text-xs font-mono tabular-nums font-semibold text-[#1C1917]">
                Activos: {formatEuro(totalInnovationCost)}
              </span>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse text-xs">
                <thead>
                  <tr className="border-b border-[#E7E2D8] font-mono text-[11px] uppercase tracking-wider text-[#57534E]">
                    <th className="py-2 pr-3 font-medium">Prototipo / Foco</th>
                    <th className="py-2 px-2 font-medium">Métrica de validación</th>
                    <th className="py-2 px-2 font-medium">Estado</th>
                    <th className="py-2 px-2 font-medium text-right">Coste (€)</th>
                    <th className="py-2 pl-2 font-medium text-right">Acción</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#EBE6DF]">
                  {state.innovationPilots.map((pilot) => (
                    <tr key={pilot.id} className="hover:bg-[#FBF9F5]">
                      <td className="py-3 pr-3">
                        <div className="font-medium text-[#1C1917]">{pilot.title}</div>
                        <div className="text-[11px] text-[#78716C] mt-0.5">{pilot.focus}</div>
                      </td>
                      <td className="py-3 px-2 text-[#57534E]">{pilot.validationMetric}</td>
                      <td className="py-3 px-2">
                        <select
                          value={pilot.status}
                          onChange={(e) =>
                            handleUpdatePilot(pilot.id, {
                              status: e.target.value as InnovationPilotItem['status'],
                            })
                          }
                          aria-label={`Estado de ${pilot.title}`}
                          className="px-2 py-1 text-xs bg-white border border-[#D6CEBE] rounded-sm text-[#1C1917]"
                        >
                          {PILOT_STATUSES.map((st) => (
                            <option key={st} value={st}>
                              {st}
                            </option>
                          ))}
                        </select>
                      </td>
                      <td className="py-3 px-2 text-right">
                        <input
                          type="number"
                          min={0}
                          step={50}
                          value={pilot.pilotCost}
                          onChange={(e) =>
                            handleUpdatePilot(pilot.id, {
                              pilotCost: Math.max(0, Number(e.target.value) || 0),
                            })
                          }
                          aria-label={`Coste de ${pilot.title}`}
                          className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm"
                        />
                      </td>
                      <td className="py-3 pl-2 text-right">
                        <button
                          type="button"
                          onClick={() => handleRemovePilot(pilot.id)}
                          disabled={state.innovationPilots.length <= 1}
                          aria-label={`Eliminar ${pilot.title}`}
                          className="p-1.5 text-[#78716C] hover:text-[#9A3412] disabled:opacity-30 cursor-pointer"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Add pilot form */}
            <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
              <div className="sm:col-span-4">
                <label className="block text-xs text-[#57534E] mb-1">Nuevo piloto I+D+i</label>
                <input
                  type="text"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  placeholder="Ej. APP seguimiento post-inserción"
                  className="w-full px-3 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                />
              </div>
              <div className="sm:col-span-3">
                <label className="block text-xs text-[#57534E] mb-1">Foco</label>
                <input
                  type="text"
                  value={newFocus}
                  onChange={(e) => setNewFocus(e.target.value)}
                  placeholder="Ej. Empleabilidad 6 meses"
                  className="w-full px-3 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                />
              </div>
              <div className="sm:col-span-3">
                <label className="block text-xs text-[#57534E] mb-1">Métrica de prueba</label>
                <input
                  type="text"
                  value={newMetric}
                  onChange={(e) => setNewMetric(e.target.value)}
                  placeholder="Ej. +15 % permanencia"
                  className="w-full px-3 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                />
              </div>
              <div className="sm:col-span-2 flex gap-2 items-end">
                <div className="flex-1 min-w-0">
                  <label className="block text-xs text-[#57534E] mb-1">Coste (€)</label>
                  <input
                    type="number"
                    min={0}
                    step={50}
                    value={newCost}
                    onChange={(e) => setNewCost(Number(e.target.value) || 0)}
                    className="w-full px-2 py-2 text-xs font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <button
                  type="button"
                  onClick={handleAddPilot}
                  aria-label="Añadir piloto I+D+i"
                  className="inline-flex items-center justify-center p-2 text-white bg-[#4C1D95] hover:bg-[#3B1575] rounded-md transition-colors shrink-0 cursor-pointer"
                >
                  <Plus className="w-4 h-4" aria-hidden="true" />
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* Right Ethics & Control Deck */}
        <div className="lg:col-span-4 p-6 lg:p-8 bg-[#FBF9F5] space-y-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-xs font-mono uppercase tracking-wider text-[#57534E]">
              <FlaskConical className="w-4 h-4 text-[#4C1D95]" aria-hidden="true" />
              <span>Control Ético y Transferencia</span>
            </div>
            <span className="font-mono tabular-nums text-xs font-semibold text-[#14532D]">
              {checklistScore}/{INNOVATION_CHECKLIST_ITEMS.length}
            </span>
          </div>

          <div className="space-y-2.5">
            {INNOVATION_CHECKLIST_ITEMS.map((item) => {
              const checked = Boolean(state.innovationChecklist?.[item.id]);
              return (
                <label
                  key={item.id}
                  className="flex items-start gap-3 p-3 bg-white border border-[#E7E2D8] rounded-lg cursor-pointer hover:border-[#4C1D95]/40 transition-colors"
                >
                  <input
                    type="checkbox"
                    checked={checked}
                    onChange={(e) =>
                      onUpdate({
                        innovationChecklist: {
                          ...state.innovationChecklist,
                          [item.id]: e.target.checked,
                        },
                      })
                    }
                    className="mt-0.5 accent-[#4C1D95] w-4 h-4 shrink-0"
                  />
                  <div className="text-xs leading-relaxed">
                    <span className="font-mono text-[#4C1D95] mr-1.5">{item.area} ·</span>
                    <span className={checked ? 'text-[#1C1917] font-medium' : 'text-[#57534E]'}>
                      {item.label}
                    </span>
                  </div>
                </label>
              );
            })}
          </div>

          <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2 text-xs">
            <div className="flex items-center gap-1.5 font-semibold text-[#1C1917]">
              <CheckCircle2 className="w-4 h-4 text-[#14532D]" aria-hidden="true" />
              <span>Conexión directa con el presupuesto</span>
            </div>
            <p className="text-[#57534E] leading-relaxed">
              Los pilotos marcados como <em>Descartado</em> dejan automáticamente de sumar en el
              presupuesto y en la Hoja de Excel, conservando su registro como aprendizaje
              documentado.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
