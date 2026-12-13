import { useEffect, useState } from 'react';
import { X, Copy, Check, RotateCcw } from 'lucide-react';
import {
  GOVERNANCE_CHECKLIST_ITEMS,
  PROBLEM_TREE_CASES,
} from '../data/socialProjectData';
import { ProjectWorkspaceState } from '../types/project';
import { computeWorkspaceMetrics, formatEuro } from '../utils/projectMetrics';

interface Props {
  isOpen: boolean;
  onClose: () => void;
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
  onReset: () => void;
}

export function ProjectDossierModal({ isOpen, onClose, state, onUpdate, onReset }: Props) {
  const [copied, setCopied] = useState(false);

  useEffect(() => {
    if (!isOpen) return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [isOpen, onClose]);

  if (!isOpen) return null;

  const activeCase =
    PROBLEM_TREE_CASES.find((c) => c.id === state.selectedCaseId) ?? PROBLEM_TREE_CASES[0];

  const metrics = computeWorkspaceMetrics(state);
  const governanceScore = GOVERNANCE_CHECKLIST_ITEMS.filter(
    (item) => state.governanceChecklist[item.id]
  ).length;
  const filingReady = Object.values(state.filingChecks).filter(Boolean).length;

  const handleCopySummary = async () => {
    const text = [
      `FICHA DE PROYECTO SOCIAL: ${state.projectName}`,
      `0. FASE PREVIA — SENSIBILIZACIÓN Y VOLUNTARIADO`,
      `- Espacios sensibilizados (${state.awarenessTargets.length}) · ${state.awarenessSessionsCount} sesiones previas (${formatEuro(metrics.awarenessBudget)})`,
      `- Voluntariado previsto: ${metrics.totalVolunteersCount} personas (${metrics.totalPlannedVolunteerHours} h/año)`,
      `1. INTERVENCIÓN (${activeCase.title})`,
      `- Problema central: ${state.customCentralProblem}`,
      `- Objetivo SMART: ${state.customSmartObjective}`,
      `- Indicador CCT: ${activeCase.indicatorCCT.cantidad} · ${activeCase.indicatorCCT.calidad} · ${activeCase.indicatorCCT.tiempo}`,
      `- Evaluación: modalidad ${state.evaluatorType}`,
      `2. RECURSOS Y PRESUPUESTO`,
      `- Plantilla remunerada: ${state.staff.length} perfiles (${formatEuro(metrics.totalStaffCost)}/año) + ${state.volunteerHoursTotal} h voluntariado`,
      `- Evaluación y línea de base: ${formatEuro(metrics.evaluationCost)}`,
      `- Presupuesto total: ${formatEuro(metrics.grandTotalBudget)} (Indirectos ${state.indirectRatePct}% · Imprevistos ${state.contingencyRatePct}%)`,
      `- Requisitos convocatoria pública marcados: ${filingReady}/7`,
      `3. MARKETING Y FUNDRAISING`,
      `- Canales activos (${state.marketingChannels.length}): ${state.marketingChannels.join('; ')}`,
      `- Captación privada bruta estimada: ${formatEuro(metrics.grossFundraising)}/año (neto ${formatEuro(metrics.netFundraising)})`,
      `4. DIRECCIÓN Y GOBERNANZA`,
      `- Controles de calidad y rendición de cuentas activos: ${governanceScore}/${GOVERNANCE_CHECKLIST_ITEMS.length}`,
      `5. I+D+i SOCIAL`,
      `- Tipología Oslo: ${state.innovationType} (Madurez ${state.innovationReadiness}/5)`,
      `- Pilotos activos: ${formatEuro(metrics.totalInnovationCost)} (${metrics.validatedPilotsCount}/${state.innovationPilots.length} validados)`,
    ].join('\n');

    try {
      await navigator.clipboard.writeText(text);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch {
      setCopied(false);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/45 p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="dossier-modal-title"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="bg-[#FBF9F5] border border-[#D6CEBE] rounded-xl max-w-3xl w-full max-h-[88vh] overflow-y-auto shadow-lg">
        <div className="px-6 py-5 border-b border-[#E7E2D8] flex items-center justify-between gap-4 bg-white sticky top-0">
          <div>
            <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
              Ficha Ejecutiva Consolidada
            </p>
            <h3 id="dossier-modal-title" className="text-xl font-serif font-semibold text-[#1C1917]">
              Resumen Integral del Proyecto Social
            </h3>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Cerrar resumen"
            className="p-2 rounded-lg text-[#57534E] hover:text-[#1C1917] hover:bg-[#F2EFE9] cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="p-6 space-y-6">
          <div>
            <label htmlFor="project-title-edit" className="block text-xs font-mono text-[#57534E] mb-1.5">
              Nombre del proyecto en tu taller
            </label>
            <input
              id="project-title-edit"
              type="text"
              value={state.projectName}
              onChange={(e) => onUpdate({ projectName: e.target.value })}
              className="w-full px-3.5 py-2.5 text-base font-serif font-medium bg-white border border-[#D6CEBE] rounded-lg text-[#1C1917]"
            />
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2 md:col-span-2">
              <div className="text-xs font-mono uppercase text-[#0F766E]">
                00 · Fase Previa: Sensibilización y Captación de Voluntariado
              </div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Sensibilización comunitaria:</strong>{' '}
                {state.awarenessTargets.length} espacios locales ·{' '}
                <span className="font-mono tabular-nums">
                  {state.awarenessSessionsCount} sesiones ({formatEuro(metrics.awarenessBudget)})
                </span>
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Voluntariado previsto (Ley 45/2015):</strong>{' '}
                <span className="font-mono tabular-nums">
                  {metrics.totalVolunteersCount} personas · {metrics.totalPlannedVolunteerHours}{' '}
                  h/año
                </span>
              </p>
            </div>

            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2">
              <div className="text-xs font-mono uppercase text-[#14532D]">01 · Intervención</div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Problema:</strong> {state.customCentralProblem}
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Objetivo SMART:</strong> {state.customSmartObjective}
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Modalidad evaluadora:</strong> {state.evaluatorType}
              </p>
            </div>

            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2">
              <div className="text-xs font-mono uppercase text-[#78350F]">
                02 · Recursos y Presupuesto
              </div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Presupuesto total:</strong>{' '}
                <span className="font-mono tabular-nums">{formatEuro(metrics.grandTotalBudget)}</span>
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Equipo:</strong> {state.staff.length} perfiles
                remunerados + {state.volunteerHoursTotal} h voluntariado
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Estructura:</strong> Indirectos{' '}
                {state.indirectRatePct.toFixed(1)}% · Imprevistos {state.contingencyRatePct.toFixed(1)}%
              </p>
            </div>

            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2">
              <div className="text-xs font-mono uppercase text-[#9A3412]">
                03 · Marketing y Fundraising
              </div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Canales activos:</strong>{' '}
                {state.marketingChannels.length} seleccionados
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Captación bruta / neta:</strong>{' '}
                <span className="font-mono tabular-nums">
                  {formatEuro(metrics.grossFundraising)} / {formatEuro(metrics.netFundraising)}
                </span>
              </p>
            </div>

            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2">
              <div className="text-xs font-mono uppercase text-[#1E3A8A]">
                04 · Dirección y Gobernanza
              </div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Controles de calidad activos:</strong>{' '}
                <span className="font-mono tabular-nums">
                  {governanceScore} de {GOVERNANCE_CHECKLIST_ITEMS.length}
                </span>
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Trámite convocatoria pública:</strong>{' '}
                <span className="font-mono tabular-nums">{filingReady}/7 requisitos marcados</span>
              </p>
            </div>

            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-2 md:col-span-2">
              <div className="text-xs font-mono uppercase text-[#4C1D95]">
                05 · Investigación, Desarrollo e Innovación (I+D+i Social)
              </div>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Tipología y madurez:</strong>{' '}
                {state.innovationType} · Nivel{' '}
                <span className="font-mono tabular-nums">{state.innovationReadiness}/5</span>
              </p>
              <p className="text-xs text-[#57534E]">
                <strong className="text-[#1C1917]">Cartera piloto:</strong>{' '}
                <span className="font-mono tabular-nums">
                  {metrics.validatedPilotsCount}/{state.innovationPilots.length} validados ·{' '}
                  {formatEuro(metrics.totalInnovationCost)} asignados
                </span>
              </p>
            </div>
          </div>
        </div>

        <div className="px-6 py-4 border-t border-[#E7E2D8] bg-white flex flex-wrap items-center justify-between gap-3">
          <button
            type="button"
            onClick={onReset}
            className="inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium text-[#57534E] hover:text-[#1C1917] border border-[#D6CEBE] rounded-lg cursor-pointer whitespace-nowrap shrink-0"
          >
            <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Restablecer valores base</span>
          </button>

          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={handleCopySummary}
              className="inline-flex items-center gap-2 px-4 py-2 text-xs font-medium text-white bg-[#1E3A8A] hover:bg-[#172D6B] rounded-lg transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              {copied ? (
                <>
                  <Check className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Resumen copiado</span>
                </>
              ) : (
                <>
                  <Copy className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Copiar ficha técnica</span>
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
