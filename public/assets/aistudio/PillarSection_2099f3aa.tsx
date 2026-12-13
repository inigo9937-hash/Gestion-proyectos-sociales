import { useState } from 'react';
import { ChevronDown, ChevronUp } from 'lucide-react';
import { PillarDefinition, ProjectWorkspaceState } from '../types/project';
import { EditorialFigure } from './EditorialFigure';
import { InterventionWorkbench } from './workbenches/InterventionWorkbench';
import { ResourcesFinanceWorkbench } from './workbenches/ResourcesFinanceWorkbench';
import { MarketingFundraisingWorkbench } from './workbenches/MarketingFundraisingWorkbench';
import { GovernanceWorkbench } from './workbenches/GovernanceWorkbench';
import { InnovationWorkbench } from './workbenches/InnovationWorkbench';
import { AwarenessVolunteerWorkbench } from './workbenches/AwarenessVolunteerWorkbench';
import { PillarResourcesPanel } from './PillarResourcesPanel';

interface Props {
  pillar: PillarDefinition;
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

export function PillarSection({ pillar, state, onUpdate }: Props) {
  const [expandedModuleId, setExpandedModuleId] = useState<string>(pillar.modules[0].id);

  return (
    <section
      id={`bloque-${pillar.id}`}
      className="py-16 lg:py-20 border-t border-[#E7E2D8] scroll-mt-20"
    >
      <div className="max-w-[1200px] mx-auto px-6 space-y-12">
        {/* Editorial Chapter Lead */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-8 lg:gap-12 items-start">
          <div className={pillar.image ? 'lg:col-span-7 space-y-4' : 'lg:col-span-9 space-y-4'}>
            <div className="flex items-center gap-2.5 text-xs font-mono text-[#57534E]">
              <span className={`font-semibold ${pillar.accentClass}`}>
                Bloque {pillar.order}
              </span>
              <span aria-hidden="true">·</span>
              <span>{pillar.shortName}</span>
            </div>

            <h2 className="text-3xl lg:text-4xl font-serif font-medium text-[#1C1917] tracking-tight leading-tight">
              {pillar.title}
            </h2>

            <p className="text-base text-[#57534E] leading-relaxed max-w-prose">
              {pillar.leadSummary}
            </p>
          </div>

          {pillar.image && (
            <div className="lg:col-span-5">
              <EditorialFigure
                src={pillar.image.src}
                alt={pillar.image.alt}
                caption={pillar.image.caption}
                aspectClass="aspect-[4/3]"
              />
            </div>
          )}
        </div>

        {/* Curated Knowledge Modules (clean hairline accordion/index without card clutter) */}
        <div className="border-t border-[#E7E2D8]">
          {pillar.modules.map((mod) => {
            const isOpen = expandedModuleId === mod.id;
            return (
              <div key={mod.id} className="border-b border-[#E7E2D8]">
                <button
                  type="button"
                  onClick={() => setExpandedModuleId(isOpen ? '' : mod.id)}
                  aria-expanded={isOpen}
                  className="w-full py-5 flex items-start justify-between gap-6 text-left group cursor-pointer"
                >
                  <div className="flex items-baseline gap-4 lg:gap-6">
                    <span className="font-mono text-sm font-medium text-[#78716C] shrink-0">
                      {mod.indexLabel}
                    </span>
                    <div>
                      <div className="flex flex-wrap items-baseline gap-2.5">
                        <h3 className="text-xl font-serif font-medium text-[#1C1917] group-hover:text-[#1E3A8A] transition-colors">
                          {mod.title}
                        </h3>
                        {mod.isExpandedDepth && (
                          <span className="text-xs font-mono text-[#57534E]">
                            · Ampliación operativa
                          </span>
                        )}
                      </div>
                      <p className="text-sm text-[#57534E] mt-1 max-w-3xl leading-relaxed">
                        {mod.summary}
                      </p>
                    </div>
                  </div>
                  <span className="p-1.5 text-[#57534E] shrink-0 mt-0.5">
                    {isOpen ? (
                      <ChevronUp className="w-4 h-4" aria-hidden="true" />
                    ) : (
                      <ChevronDown className="w-4 h-4" aria-hidden="true" />
                    )}
                  </span>
                </button>

                {isOpen && (
                  <div className="pb-8 pl-0 lg:pl-12 space-y-6">
                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                      {mod.keyPoints.map((kp) => (
                        <div key={kp.heading} className="space-y-1.5">
                          <h4 className="text-sm font-semibold text-[#1C1917] font-sans">
                            {kp.heading}
                          </h4>
                          <p className="text-sm text-[#57534E] leading-relaxed">{kp.detail}</p>
                        </div>
                      ))}
                    </div>

                    <div className="pt-4 border-t border-[#EBE6DF] flex flex-col sm:flex-row sm:items-baseline gap-2">
                      <span className="text-xs font-mono uppercase tracking-wider text-[#1C1917] shrink-0">
                        Criterio práctico:
                      </span>
                      <p className="text-sm text-[#292524] leading-relaxed">
                        {mod.operationalTip}
                      </p>
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>

        {/* Interactive Simulation Workbench for this Pillar */}
        <div>
          {pillar.id === 'sensibilizacion' && (
            <AwarenessVolunteerWorkbench state={state} onUpdate={onUpdate} />
          )}
          {pillar.id === 'intervencion' && (
            <InterventionWorkbench state={state} onUpdate={onUpdate} />
          )}
          {pillar.id === 'recursos' && (
            <ResourcesFinanceWorkbench state={state} onUpdate={onUpdate} />
          )}
          {pillar.id === 'marketing' && (
            <MarketingFundraisingWorkbench state={state} onUpdate={onUpdate} />
          )}
          {pillar.id === 'direccion' && (
            <GovernanceWorkbench state={state} onUpdate={onUpdate} />
          )}
          {pillar.id === 'innovacion' && (
            <InnovationWorkbench state={state} onUpdate={onUpdate} />
          )}
        </div>

        {/* Internal & External Resources for Elaboration, Development and Evaluation */}
        <PillarResourcesPanel pillar={pillar} state={state} />
      </div>
    </section>
  );
}
