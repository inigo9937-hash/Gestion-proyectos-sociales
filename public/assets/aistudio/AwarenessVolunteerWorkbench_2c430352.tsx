import { useState } from 'react';
import { HeartHandshake, Megaphone, Plus, Trash2, ShieldCheck } from 'lucide-react';
import {
  AWARENESS_TARGET_OPTIONS,
  VOLUNTEER_COMPLIANCE_ITEMS,
} from '../../data/socialProjectData';
import { ProjectWorkspaceState, VolunteerRolePlan } from '../../types/project';
import { computeWorkspaceMetrics, formatEuro } from '../../utils/projectMetrics';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

export function AwarenessVolunteerWorkbench({ state, onUpdate }: Props) {
  const [activeTab, setActiveTab] = useState<'sensibilizacion' | 'voluntariado'>('sensibilizacion');
  const [newRole, setNewRole] = useState('');
  const [newVolunteers, setNewVolunteers] = useState(4);
  const [newHoursPerPerson, setNewHoursPerPerson] = useState(25);
  const [newTraining, setNewTraining] = useState('Acogida básica y RGPD (4 h)');

  const { totalVolunteersCount, totalPlannedVolunteerHours, awarenessBudget } =
    computeWorkspaceMetrics(state);

  const complianceScore = VOLUNTEER_COMPLIANCE_ITEMS.filter(
    (item) => state.volunteerComplianceChecks?.[item.id]
  ).length;

  const toggleTarget = (target: string) => {
    const exists = state.awarenessTargets.includes(target);
    const next = exists
      ? state.awarenessTargets.filter((t) => t !== target)
      : [...state.awarenessTargets, target];
    onUpdate({ awarenessTargets: next });
  };

  const syncVolunteerRoles = (nextRoles: VolunteerRolePlan[]) => {
    const totalHours = nextRoles.reduce(
      (sum, r) => sum + r.volunteersCount * r.hoursPerVolunteerYear,
      0
    );
    onUpdate({
      volunteerRoles: nextRoles,
      volunteerHoursTotal: totalHours,
    });
  };

  const handleAddRole = () => {
    if (!newRole.trim()) return;
    const next: VolunteerRolePlan = {
      id: `vol-${Date.now()}`,
      role: newRole.trim(),
      volunteersCount: Math.max(1, newVolunteers),
      hoursPerVolunteerYear: Math.max(1, newHoursPerPerson),
      initialTraining: newTraining.trim() || 'Acogida inicial (4 h)',
      insured: true,
    };
    syncVolunteerRoles([...state.volunteerRoles, next]);
    setNewRole('');
  };

  const handleUpdateRole = (id: string, patch: Partial<VolunteerRolePlan>) => {
    syncVolunteerRoles(
      state.volunteerRoles.map((r) => (r.id === id ? { ...r, ...patch } : r))
    );
  };

  const handleRemoveRole = (id: string) => {
    if (state.volunteerRoles.length <= 1) return;
    syncVolunteerRoles(state.volunteerRoles.filter((r) => r.id !== id));
  };

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Taller Previo a la Intervención · Base Social y Voluntariado
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Campaña de Sensibilización y Plan de Captación de Voluntariado
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg overflow-x-auto">
          <button
            type="button"
            onClick={() => setActiveTab('sensibilizacion')}
            className={`inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'sensibilizacion'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Megaphone className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Sensibilización previa</span>
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('voluntariado')}
            className={`inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'voluntariado'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <HeartHandshake className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Captación voluntariado</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12">
        {/* Main Workshop Panel */}
        <div className="lg:col-span-8 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8]">
          {activeTab === 'sensibilizacion' && (
            <div className="space-y-6">
              <div className="space-y-2">
                <label
                  htmlFor="awareness-message-input"
                  className="block text-xs font-mono uppercase tracking-wider text-[#57534E]"
                >
                  1. Mensaje clave de sensibilización comunitaria (sin estigma ni asistencialismo)
                </label>
                <textarea
                  id="awareness-message-input"
                  rows={2}
                  value={state.awarenessMessage}
                  onChange={(e) => onUpdate({ awarenessMessage: e.target.value })}
                  className="w-full px-3.5 py-2.5 text-sm bg-[#FBF9F5] border border-[#D6CEBE] rounded-lg text-[#1C1917] focus:outline-none focus-visible:ring-2 focus-visible:ring-[#0F766E]"
                />
              </div>

              <div className="space-y-3">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                  2. Espacios y agentes locales activados antes de abrir inscripciones (
                  {state.awarenessTargets.length} activos)
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {AWARENESS_TARGET_OPTIONS.map((target) => {
                    const checked = state.awarenessTargets.includes(target);
                    return (
                      <label
                        key={target}
                        className={`flex items-start gap-3 p-3 rounded-lg border text-xs cursor-pointer transition-colors ${
                          checked
                            ? 'bg-[#0F766E]/6 border-[#0F766E]/35 text-[#1C1917]'
                            : 'bg-[#FBF9F5] border-[#E7E2D8] text-[#57534E] hover:bg-white'
                        }`}
                      >
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={() => toggleTarget(target)}
                          className="mt-0.5 accent-[#0F766E] w-4 h-4 shrink-0"
                        />
                        <span className="font-medium leading-snug">{target}</span>
                      </label>
                    );
                  })}
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-1">
                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-medium text-[#1C1917]">
                      Charlas y acciones previas
                    </span>
                    <span className="font-mono tabular-nums font-semibold text-[#0F766E]">
                      {state.awarenessSessionsCount} sesiones
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0}
                    max={24}
                    step={1}
                    value={state.awarenessSessionsCount}
                    onChange={(e) =>
                      onUpdate({ awarenessSessionsCount: Number(e.target.value) })
                    }
                    aria-label="Número de sesiones previas de sensibilización"
                    className="w-full accent-[#0F766E]"
                  />
                </div>

                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-medium text-[#1C1917]">
                      Presupuesto sensibilización previa
                    </span>
                    <span className="font-mono tabular-nums font-semibold text-[#1C1917]">
                      {formatEuro(awarenessBudget)}
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0}
                    max={3000}
                    step={50}
                    value={awarenessBudget}
                    onChange={(e) => onUpdate({ awarenessBudget: Number(e.target.value) })}
                    aria-label="Presupuesto de sensibilización previa"
                    className="w-full accent-[#0F766E]"
                  />
                </div>
              </div>
            </div>
          )}

          {activeTab === 'voluntariado' && (
            <div className="space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#57534E]">
                <span>
                  Define perfiles complementarios, horas y formación inicial antes del arranque
                  técnico (sincronizado con RR. HH. y la Hoja de Excel):
                </span>
                <span className="font-mono tabular-nums font-semibold text-[#0F766E]">
                  {totalVolunteersCount} voluntarios · {totalPlannedVolunteerHours} h/año
                </span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] font-mono text-[11px] uppercase tracking-wider text-[#57534E]">
                      <th className="py-2 pr-3 font-medium">Rol y formación de acogida</th>
                      <th className="py-2 px-2 font-medium text-right">Personas</th>
                      <th className="py-2 px-2 font-medium text-right">H/año c/u</th>
                      <th className="py-2 px-2 font-medium text-center">Seguro</th>
                      <th className="py-2 px-2 font-medium text-right">Total h</th>
                      <th className="py-2 pl-2 font-medium text-right">Acción</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF]">
                    {state.volunteerRoles.map((item) => (
                      <tr key={item.id} className="hover:bg-[#FBF9F5]">
                        <td className="py-3 pr-3">
                          <div className="font-medium text-[#1C1917]">{item.role}</div>
                          <div className="text-[11px] text-[#78716C] mt-0.5">
                            {item.initialTraining}
                          </div>
                        </td>
                        <td className="py-3 px-2 text-right">
                          <input
                            type="number"
                            min={1}
                            value={item.volunteersCount}
                            onChange={(e) =>
                              handleUpdateRole(item.id, {
                                volunteersCount: Math.max(1, Number(e.target.value) || 1),
                              })
                            }
                            aria-label={`Número de voluntarios para ${item.role}`}
                            className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm"
                          />
                        </td>
                        <td className="py-3 px-2 text-right">
                          <input
                            type="number"
                            min={1}
                            step={5}
                            value={item.hoursPerVolunteerYear}
                            onChange={(e) =>
                              handleUpdateRole(item.id, {
                                hoursPerVolunteerYear: Math.max(1, Number(e.target.value) || 1),
                              })
                            }
                            aria-label={`Horas anuales por persona para ${item.role}`}
                            className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm"
                          />
                        </td>
                        <td className="py-3 px-2 text-center">
                          <input
                            type="checkbox"
                            checked={item.insured}
                            onChange={(e) =>
                              handleUpdateRole(item.id, { insured: e.target.checked })
                            }
                            aria-label={`Seguro incluido para ${item.role}`}
                            className="accent-[#0F766E] w-4 h-4"
                          />
                        </td>
                        <td className="py-3 px-2 text-right font-mono tabular-nums font-semibold text-[#1C1917]">
                          {item.volunteersCount * item.hoursPerVolunteerYear} h
                        </td>
                        <td className="py-3 pl-2 text-right">
                          <button
                            type="button"
                            onClick={() => handleRemoveRole(item.id)}
                            disabled={state.volunteerRoles.length <= 1}
                            aria-label={`Eliminar ${item.role}`}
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

              {/* Add volunteer role */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
                <div className="sm:col-span-5">
                  <label className="block text-xs text-[#57534E] mb-1">
                    Añadir perfil voluntario
                  </label>
                  <input
                    type="text"
                    value={newRole}
                    onChange={(e) => setNewRole(e.target.value)}
                    placeholder="Ej. Apoyo en eventos y difusión vecinal"
                    className="w-full px-3 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-3">
                  <label className="block text-xs text-[#57534E] mb-1">Formación previa</label>
                  <input
                    type="text"
                    value={newTraining}
                    onChange={(e) => setNewTraining(e.target.value)}
                    className="w-full px-2.5 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-2">
                  <label className="block text-xs text-[#57534E] mb-1">Personas</label>
                  <input
                    type="number"
                    min={1}
                    value={newVolunteers}
                    onChange={(e) => setNewVolunteers(Number(e.target.value) || 1)}
                    className="w-full px-2 py-2 text-xs font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-2 flex gap-2 items-end">
                  <div className="flex-1 min-w-0">
                    <label className="block text-xs text-[#57534E] mb-1">H/año</label>
                    <input
                      type="number"
                      min={1}
                      value={newHoursPerPerson}
                      onChange={(e) => setNewHoursPerPerson(Number(e.target.value) || 1)}
                      className="w-full px-2 py-2 text-xs font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                    />
                  </div>
                  <button
                    type="button"
                    onClick={handleAddRole}
                    aria-label="Añadir perfil voluntario"
                    className="inline-flex items-center justify-center p-2 text-white bg-[#0F766E] hover:bg-[#0B5953] rounded-md transition-colors shrink-0 cursor-pointer"
                  >
                    <Plus className="w-4 h-4" aria-hidden="true" />
                  </button>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Right Compliance & Readiness Panel */}
        <div className="lg:col-span-4 p-6 lg:p-8 bg-[#FBF9F5] space-y-6">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-xs font-mono uppercase tracking-wider text-[#57534E]">
              <ShieldCheck className="w-4 h-4 text-[#0F766E]" aria-hidden="true" />
              <span>Control Ley 45/2015</span>
            </div>
            <span className="font-mono tabular-nums text-xs font-semibold text-[#14532D]">
              {complianceScore}/{VOLUNTEER_COMPLIANCE_ITEMS.length}
            </span>
          </div>

          <div className="space-y-2.5">
            {VOLUNTEER_COMPLIANCE_ITEMS.map((item) => {
              const checked = Boolean(state.volunteerComplianceChecks?.[item.id]);
              return (
                <label
                  key={item.id}
                  className="flex items-start gap-3 p-3 bg-white border border-[#E7E2D8] rounded-lg cursor-pointer hover:border-[#0F766E]/40 transition-colors"
                >
                  <input
                    type="checkbox"
                    checked={checked}
                    onChange={(e) =>
                      onUpdate({
                        volunteerComplianceChecks: {
                          ...state.volunteerComplianceChecks,
                          [item.id]: e.target.checked,
                        },
                      })
                    }
                    className="mt-0.5 accent-[#0F766E] w-4 h-4 shrink-0"
                  />
                  <div className="text-xs leading-relaxed">
                    <span className="font-mono text-[#0F766E] mr-1.5">{item.area} ·</span>
                    <span className={checked ? 'text-[#1C1917] font-medium' : 'text-[#57534E]'}>
                      {item.label}
                    </span>
                  </div>
                </label>
              );
            })}
          </div>

          <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2 text-xs">
            <div className="flex justify-between">
              <span className="text-[#57534E]">Personas voluntarias previstas</span>
              <strong className="font-mono tabular-nums text-[#1C1917]">
                {totalVolunteersCount}
              </strong>
            </div>
            <div className="flex justify-between">
              <span className="text-[#57534E]">Horas anuales sincronizadas</span>
              <strong className="font-mono tabular-nums text-[#0F766E]">
                {totalPlannedVolunteerHours} h/año
              </strong>
            </div>
            <div className="flex justify-between pt-2 border-t border-[#EBE6DF]">
              <span className="text-[#57534E]">Partida sensibilización previa</span>
              <strong className="font-mono tabular-nums text-[#1C1917]">
                {formatEuro(awarenessBudget)}
              </strong>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
