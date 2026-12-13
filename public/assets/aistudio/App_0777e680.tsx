import { useEffect, useState } from 'react';
import { ArrowDownRight, FileText } from 'lucide-react';
import {
  GOVERNANCE_CHECKLIST_ITEMS,
  INITIAL_WORKSPACE_STATE,
  PILLARS,
} from './data/socialProjectData';
import { PillarId, ProjectWorkspaceState } from './types/project';
import { PillarSection } from './components/PillarSection';
import { ProjectDossierModal } from './components/ProjectDossierModal';
import { EditorialFigure } from './components/EditorialFigure';
import { ExcelWorkbookSection } from './components/ExcelWorkbookSection';
import { computeWorkspaceMetrics, formatEuro } from './utils/projectMetrics';

const STORAGE_KEY = 'atlas_proyectos_sociales_v1';

export default function App() {
  const [workspace, setWorkspace] = useState<ProjectWorkspaceState>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        return {
          ...INITIAL_WORKSPACE_STATE,
          ...parsed,
          smartChecks: { ...INITIAL_WORKSPACE_STATE.smartChecks, ...(parsed.smartChecks ?? {}) },
          fundingMix: { ...INITIAL_WORKSPACE_STATE.fundingMix, ...(parsed.fundingMix ?? {}) },
          filingChecks: { ...INITIAL_WORKSPACE_STATE.filingChecks, ...(parsed.filingChecks ?? {}) },
          visibilityChecks: {
            ...INITIAL_WORKSPACE_STATE.visibilityChecks,
            ...(parsed.visibilityChecks ?? {}),
          },
          governanceChecklist: {
            ...INITIAL_WORKSPACE_STATE.governanceChecklist,
            ...(parsed.governanceChecklist ?? {}),
          },
          innovationChecklist: {
            ...INITIAL_WORKSPACE_STATE.innovationChecklist,
            ...(parsed.innovationChecklist ?? {}),
          },
          volunteerComplianceChecks: {
            ...INITIAL_WORKSPACE_STATE.volunteerComplianceChecks,
            ...(parsed.volunteerComplianceChecks ?? {}),
          },
          awarenessTargets: Array.isArray(parsed.awarenessTargets)
            ? parsed.awarenessTargets
            : INITIAL_WORKSPACE_STATE.awarenessTargets,
          volunteerRoles:
            Array.isArray(parsed.volunteerRoles) && parsed.volunteerRoles.length > 0
              ? parsed.volunteerRoles
              : INITIAL_WORKSPACE_STATE.volunteerRoles,
          innovationPilots:
            Array.isArray(parsed.innovationPilots) && parsed.innovationPilots.length > 0
              ? parsed.innovationPilots
              : INITIAL_WORKSPACE_STATE.innovationPilots,
        };
      }
    } catch {
      // Fallback to initial state if storage is unavailable
    }
    return INITIAL_WORKSPACE_STATE;
  });

  const [isDossierOpen, setIsDossierOpen] = useState(false);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(workspace));
    } catch {
      // Ignore storage quota errors
    }
  }, [workspace]);

  const handleUpdateWorkspace = (patch: Partial<ProjectWorkspaceState>) => {
    setWorkspace((prev) => ({ ...prev, ...patch }));
  };

  const handleResetWorkspace = () => {
    setWorkspace(INITIAL_WORKSPACE_STATE);
    try {
      localStorage.removeItem(STORAGE_KEY);
    } catch {
      // Ignore
    }
  };

  const metrics = computeWorkspaceMetrics(workspace);

  const governanceControlsActive = GOVERNANCE_CHECKLIST_ITEMS.filter(
    (item) => workspace.governanceChecklist[item.id]
  ).length;

  const pillarLiveMetrics: Record<PillarId, string> = {
    sensibilizacion: `${metrics.totalVolunteersCount} voluntarios · ${workspace.awarenessSessionsCount} sesiones previas`,
    intervencion: `${metrics.smartValidCount}/5 criterios SMART · Eval. ${workspace.evaluatorType}`,
    recursos: `${formatEuro(metrics.grandTotalBudget)} presupuesto · ${workspace.staff.length} perfiles`,
    marketing: `${workspace.marketingChannels.length} canales · ${formatEuro(metrics.grossFundraising)} captación`,
    direccion: `${governanceControlsActive}/${GOVERNANCE_CHECKLIST_ITEMS.length} controles de gobernanza`,
    innovacion: `Madurez ${workspace.innovationReadiness}/5 · ${formatEuro(metrics.totalInnovationCost)} pilotos`,
  };

  return (
    <div className="min-h-screen bg-[#FBF9F5] text-[#1C1917] flex flex-col">
      {/* Strictly 3-Zone Top Bar Contract */}
      <header className="sticky top-0 z-30 bg-[#FBF9F5]/95 backdrop-blur-xs border-b border-[#E7E2D8]">
        <div className="max-w-[1200px] mx-auto px-6 h-14 flex items-center justify-between gap-8">
          {/* Zone 1: Single-element Wordmark */}
          <a
            href="#inicio"
            className="text-lg font-serif font-semibold tracking-tight text-[#1C1917] whitespace-nowrap shrink-0"
          >
            Atlas Social
          </a>

          {/* Zone 2: 7 concise single-line nav links */}
          <nav
            aria-label="Áreas del proyecto social"
            className="hidden md:flex items-center gap-4 lg:gap-5 text-xs lg:text-sm font-medium text-[#57534E]"
          >
            <a
              href="#bloque-sensibilizacion"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Sensibilización
            </a>
            <a
              href="#bloque-intervencion"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Intervención
            </a>
            <a
              href="#bloque-recursos"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Finanzas
            </a>
            <a
              href="#bloque-marketing"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Marketing
            </a>
            <a
              href="#bloque-direccion"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Dirección
            </a>
            <a
              href="#bloque-innovacion"
              className="hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              I+D+i
            </a>
            <a
              href="#hoja-calculo"
              className="text-[#14532D] hover:text-[#1C1917] hover:underline underline-offset-4 transition-colors whitespace-nowrap shrink-0"
            >
              Hoja Excel
            </a>
          </nav>

          {/* Zone 3: 1 primary CTA */}
          <div className="flex items-center shrink-0">
            <button
              type="button"
              onClick={() => setIsDossierOpen(true)}
              className="inline-flex items-center gap-2 px-4 py-2 text-xs font-medium text-white bg-[#1E3A8A] hover:bg-[#172D6B] rounded-lg transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              <FileText className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Ficha del proyecto</span>
            </button>
          </div>
        </div>
      </header>

      <main className="flex-1">
        {/* Hero Split */}
        <section id="inicio" className="pt-12 pb-14 lg:pt-16 lg:pb-16">
          <div className="max-w-[1200px] mx-auto px-6 space-y-12">
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-stretch">
              <div className="lg:col-span-6 flex flex-col justify-between space-y-6 py-2">
                <div className="space-y-5">
                  <div className="text-xs font-mono text-[#57534E]">
                    Manual vivo del Tercer Sector · 6 áreas integradas · Hoja Excel en vivo
                  </div>

                  <h1 className="text-4xl lg:text-[3.1rem] font-serif font-medium text-[#1C1917] leading-[1.1] tracking-tight">
                    Cómo se sensibilizan, diseñan, financian, innovan y dirigen proyectos sociales
                  </h1>

                  <p className="text-base text-[#57534E] leading-relaxed max-w-xl">
                    Un proyecto social sólido arranca antes de intervenir con la sensibilización
                    comunitaria y la captación ética de voluntariado, y coordina el diseño técnico,
                    el presupuesto real, el marketing, la gobernanza y la I+D+i en una hoja viva.
                  </p>
                </div>

                <div className="flex flex-wrap items-center gap-4 pt-2">
                  <a
                    href="#bloque-sensibilizacion"
                    className="inline-flex items-center gap-2 px-5 py-2.5 text-sm font-medium text-white bg-[#1C1917] hover:bg-[#292524] rounded-lg transition-colors whitespace-nowrap shrink-0"
                  >
                    <span>Comenzar por la fase previa</span>
                    <ArrowDownRight className="w-4 h-4" aria-hidden="true" />
                  </a>
                  <a
                    href="#hoja-calculo"
                    className="inline-flex items-center gap-2 px-5 py-2.5 text-sm font-medium text-[#14532D] bg-white border border-[#D6CEBE] hover:bg-[#F2EFE9] rounded-lg transition-colors whitespace-nowrap shrink-0"
                  >
                    <span>Ir a la Hoja de Excel</span>
                  </a>
                </div>
              </div>

              <div className="lg:col-span-6">
                <EditorialFigure
                  src="/src/assets/images/hero_social_impact_1797138806282.jpg"
                  alt="Mesa de trabajo de un equipo multidisciplinar diseñando un proyecto social con mapas, presupuestos y cuadernos"
                  caption="Fig. 0 — La arquitectura de un proyecto social une el territorio, las finanzas, la comunicación, la gobernanza y la I+D+i en un mismo plano operativo."
                  aspectClass="aspect-[16/10] lg:h-full"
                />
              </div>
            </div>

            {/* Full-width 6-Area Structural Index Grid below Hero Split */}
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-px bg-[#E7E2D8] border border-[#E7E2D8] rounded-xl overflow-hidden">
              {PILLARS.map((pillar) => (
                <a
                  key={pillar.id}
                  href={`#bloque-${pillar.id}`}
                  className="bg-white p-5 hover:bg-[#F7F4EE] transition-colors flex flex-col justify-between gap-3 group"
                >
                  <div className="space-y-1.5">
                    <div className="flex items-center justify-between text-xs font-mono">
                      <span className={pillar.accentClass}>
                        {pillar.id === 'sensibilizacion'
                          ? `Fase previa · ${pillar.order}`
                          : `Bloque ${pillar.order}`}
                      </span>
                      <span className="text-[#78716C] group-hover:text-[#1C1917] transition-colors">
                        Ir →
                      </span>
                    </div>
                    <h2 className="text-lg font-serif font-medium text-[#1C1917]">
                      {pillar.shortName}
                    </h2>
                    <p className="text-xs text-[#57534E] leading-relaxed">{pillar.subtitle}</p>
                  </div>
                  <div className="pt-3 border-t border-[#EBE6DF] text-xs font-mono tabular-nums text-[#292524]">
                    {pillarLiveMetrics[pillar.id]}
                  </div>
                </a>
              ))}
            </div>
          </div>
        </section>

        {/* 6 Integrated Pillars with Curriculum + Interactive Workbenches */}
        {PILLARS.map((pillar) => (
          <PillarSection
            key={pillar.id}
            pillar={pillar}
            state={workspace}
            onUpdate={handleUpdateWorkspace}
          />
        ))}

        {/* Two-Way Synced Multi-Sheet Excel Workbook */}
        <ExcelWorkbookSection state={workspace} onUpdate={handleUpdateWorkspace} />
      </main>

      {/* Clean Institutional Footer */}
      <footer className="border-t border-[#E7E2D8] bg-white py-10">
        <div className="max-w-[1200px] mx-auto px-6 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 text-xs text-[#57534E]">
          <div>
            <span className="font-serif font-medium text-[#1C1917] text-sm">Atlas Social</span>
            <span className="mx-2" aria-hidden="true">
              ·
            </span>
            <span>
              Guía práctica de sensibilización, diseño, economía, marketing, gobernanza e I+D+i social
            </span>
          </div>
          <div className="flex flex-wrap items-center gap-5">
            <a href="#bloque-sensibilizacion" className="hover:text-[#1C1917]">
              Sensibilización
            </a>
            <a href="#bloque-intervencion" className="hover:text-[#1C1917]">
              Intervención
            </a>
            <a href="#bloque-recursos" className="hover:text-[#1C1917]">
              Finanzas y RR. HH.
            </a>
            <a href="#bloque-marketing" className="hover:text-[#1C1917]">
              Marketing
            </a>
            <a href="#bloque-direccion" className="hover:text-[#1C1917]">
              Dirección
            </a>
            <a href="#bloque-innovacion" className="hover:text-[#1C1917]">
              I+D+i
            </a>
            <a href="#hoja-calculo" className="hover:text-[#14532D] font-medium">
              Hoja Excel
            </a>
          </div>
        </div>
      </footer>

      {/* Consolidated Project Dossier Modal */}
      <ProjectDossierModal
        isOpen={isDossierOpen}
        onClose={() => setIsDossierOpen(false)}
        state={workspace}
        onUpdate={handleUpdateWorkspace}
        onReset={handleResetWorkspace}
      />
    </div>
  );
}
