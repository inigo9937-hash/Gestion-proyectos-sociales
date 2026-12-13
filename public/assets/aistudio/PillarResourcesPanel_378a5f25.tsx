import { useState } from 'react';
import { Check, Copy, Download, ExternalLink, FileText, Globe } from 'lucide-react';
import { PillarDefinition, ProjectLifecycleStage, ProjectWorkspaceState } from '../types/project';
import { EXTERNAL_RESOURCE_LINKS, INTERNAL_RESOURCE_KITS } from '../data/pillarResourcesData';
import { buildInternalResourceContent, downloadInternalResource } from '../utils/resourceDownloads';

interface Props {
  pillar: PillarDefinition;
  state: ProjectWorkspaceState;
}

const STAGE_FILTERS: { id: 'all' | ProjectLifecycleStage; label: string }[] = [
  { id: 'all', label: 'Todas las fases' },
  { id: 'Elaboración', label: 'Elaboración' },
  { id: 'Desarrollo', label: 'Desarrollo' },
  { id: 'Evaluación', label: 'Evaluación' },
];

export function PillarResourcesPanel({ pillar, state }: Props) {
  const [stageFilter, setStageFilter] = useState<'all' | ProjectLifecycleStage>('all');
  const [copiedId, setCopiedId] = useState<string | null>(null);

  const internalKits = INTERNAL_RESOURCE_KITS.filter(
    (kit) =>
      kit.pillarId === pillar.id && (stageFilter === 'all' || kit.stage === stageFilter)
  );
  const externalLinks = EXTERNAL_RESOURCE_LINKS.filter(
    (link) =>
      link.pillarId === pillar.id && (stageFilter === 'all' || link.stage === stageFilter)
  );

  const handleCopyKit = async (kitId: string) => {
    try {
      const { content } = buildInternalResourceContent(kitId, state);
      await navigator.clipboard.writeText(content);
      setCopiedId(kitId);
      setTimeout(() => {
        setCopiedId((prev) => (prev === kitId ? null : prev));
      }, 1800);
    } catch {
      downloadInternalResource(kitId, state);
    }
  };

  return (
    <div className="bg-[#FBF9F5] border border-[#E7E2D8] rounded-xl overflow-hidden">
      <div className="px-6 py-4 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/70">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Caja de Herramientas · Bloque {pillar.order}
          </p>
          <h4 className="text-lg font-serif font-semibold text-[#1C1917] mt-0.5">
            Recursos propios y externos para elaborar, desarrollar y evaluar
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg overflow-x-auto">
          {STAGE_FILTERS.map((filter) => {
            const active = stageFilter === filter.id;
            return (
              <button
                key={filter.id}
                type="button"
                onClick={() => setStageFilter(filter.id)}
                className={`px-3 py-1.5 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                  active
                    ? 'bg-white text-[#1C1917] shadow-xs'
                    : 'text-[#57534E] hover:text-[#1C1917]'
                }`}
              >
                {filter.label}
              </button>
            );
          })}
        </div>
      </div>

      <div className="p-6 grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Column 1: Internal Live Templates */}
        <div className="space-y-3">
          <div className="flex items-center gap-2 text-xs font-mono uppercase tracking-wider text-[#57534E]">
            <FileText className={`w-3.5 h-3.5 ${pillar.accentClass}`} aria-hidden="true" />
            <span>Recursos propios del manual (con tus datos actuales)</span>
          </div>

          {internalKits.length === 0 ? (
            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg text-xs text-[#57534E]">
              Para esta fase concreta encontrarás los kits propios completos al seleccionar «Todas
              las fases» o consultar las guías externas contiguas.
            </div>
          ) : (
            <div className="space-y-3">
              {internalKits.map((kit) => {
                const isCopied = copiedId === kit.id;
                return (
                  <div
                    key={kit.id}
                    className="p-4 bg-white border border-[#E7E2D8] rounded-lg space-y-3"
                  >
                    <div className="space-y-1">
                      <div className="text-[11px] font-mono text-[#78716C]">
                        <span className={`font-semibold ${pillar.accentClass}`}>{kit.stage}</span>
                        <span aria-hidden="true"> · </span>
                        <span>{kit.formatLabel}</span>
                      </div>
                      <h5 className="text-sm font-semibold text-[#1C1917]">{kit.title}</h5>
                      <p className="text-xs text-[#57534E] leading-relaxed">{kit.description}</p>
                    </div>

                    <div className="flex flex-wrap items-center gap-2 pt-1">
                      <button
                        type="button"
                        onClick={() => downloadInternalResource(kit.id, state)}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-white bg-[#1C1917] hover:bg-[#292524] rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                      >
                        <Download className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>Descargar .{kit.fileExtension}</span>
                      </button>

                      <button
                        type="button"
                        onClick={() => handleCopyKit(kit.id)}
                        className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-[#1C1917] bg-[#F7F4EE] hover:bg-[#EBE6DF] border border-[#D6CEBE] rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                      >
                        {isCopied ? (
                          <>
                            <Check className="w-3.5 h-3.5 text-[#14532D]" aria-hidden="true" />
                            <span>Copiado</span>
                          </>
                        ) : (
                          <>
                            <Copy className="w-3.5 h-3.5" aria-hidden="true" />
                            <span>Copiar contenido</span>
                          </>
                        )}
                      </button>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>

        {/* Column 2: Verified External Links */}
        <div className="space-y-3">
          <div className="flex items-center gap-2 text-xs font-mono uppercase tracking-wider text-[#57534E]">
            <Globe className={`w-3.5 h-3.5 ${pillar.accentClass}`} aria-hidden="true" />
            <span>Recursos externos verificados (guías, normativa y portales)</span>
          </div>

          {externalLinks.length === 0 ? (
            <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg text-xs text-[#57534E]">
              Sin enlaces externos específicos para esta fase; selecciona «Todas las fases» para
              ver la biblioteca completa del bloque.
            </div>
          ) : (
            <div className="space-y-3">
              {externalLinks.map((ext) => (
                <a
                  key={ext.id}
                  href={ext.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="block p-4 bg-white border border-[#E7E2D8] hover:border-[#1C1917] rounded-lg transition-colors group"
                >
                  <div className="flex items-start justify-between gap-3">
                    <div className="space-y-1 min-w-0">
                      <div className="text-[11px] font-mono text-[#78716C]">
                        <span className={`font-semibold ${pillar.accentClass}`}>{ext.stage}</span>
                        <span aria-hidden="true"> · </span>
                        <span>{ext.organization}</span>
                      </div>
                      <h5 className="text-sm font-semibold text-[#1C1917] group-hover:text-[#1E3A8A] group-hover:underline">
                        {ext.title}
                      </h5>
                      <p className="text-xs text-[#57534E] leading-relaxed">{ext.description}</p>
                    </div>
                    <div className="flex items-center gap-1 shrink-0 pt-0.5 text-[11px] font-mono text-[#78716C] group-hover:text-[#1C1917]">
                      <span className="hidden sm:inline">{ext.domain}</span>
                      <ExternalLink className="w-3.5 h-3.5" aria-hidden="true" />
                    </div>
                  </div>
                </a>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
