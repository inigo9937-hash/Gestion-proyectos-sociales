import { useState } from 'react';
import { Check, Megaphone, Coins, Eye, CheckCircle2, AlertTriangle } from 'lucide-react';
import { ProjectWorkspaceState } from '../../types/project';
import { computeWorkspaceMetrics } from '../../utils/projectMetrics';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

const CHANNEL_LIBRARY = [
  {
    name: 'Folletos en lectura fácil y cartelería de barrio',
    audience: 'Personas destinatarias',
    contentFocus: 'Qué ofrece el proyecto, requisitos simples y punto físico de acogida.',
    format: 'Presencial / Proximidad',
    impactNote:
      'Asegura canales adaptados al colectivo sin brecha digital ni lenguaje técnico excluyente.',
  },
  {
    name: 'Alianza con institutos y servicios sociales derivadores',
    audience: 'Red técnica y decisores',
    contentFocus: 'Documento del proyecto como carta de presentación y criterios de derivación.',
    format: 'Circulación selectiva',
    impactNote:
      'Convierte el documento técnico en argumento ante administraciones y entidades afines.',
  },
  {
    name: 'Campaña digital segmentada y microcontenidos en redes',
    audience: 'Público amplio y donantes',
    contentFocus: 'Hallazgos clave de evaluación, infografías en blog y llamadas a colaborar.',
    format: 'Microcontenido digital',
    impactNote:
      'Multiplica visibilidad institucional y transparencia pública de avances reales.',
  },
  {
    name: 'Vídeos testimoniales con consentimiento informado',
    audience: 'Comunidad y financiadores',
    contentFocus: 'Logros alcanzados narrados en primera persona por participantes.',
    format: 'Audiovisual ético',
    impactNote:
      'Humaniza la rendición de cuentas manteniendo dignidad y revisión previa de protagonistas.',
  },
  {
    name: 'Seminario de cierre con pymes y administración',
    audience: 'Sector e instituciones',
    contentFocus: 'Resultados de evaluación, aprendizajes transferibles y perspectivas futuras.',
    format: 'Evento / Mesa redonda + Prensa',
    impactNote:
      'Posiciona a la entidad como referente sectorial y facilita que otras repliquen buenas prácticas.',
  },
  {
    name: 'Mercadillo solidario, sorteo benéfico o evento cultural',
    audience: 'Comunidad local y particulares',
    contentFocus: 'Fiestas, sorteos, venta de productos, colectas o teatro comunitario.',
    format: 'Captación y formato creativo',
    impactNote:
      'Genera recursos propios no finalistas y acerca la causa al vecindario de forma abierta.',
  },
];

const VISIBILITY_AUDIT_QUESTIONS = [
  {
    id: 'vis-difusion',
    label: 'Difusión dual verificada',
    question: '¿Las acciones difunden tanto el proyecto concreto como el rol social de la entidad?',
  },
  {
    id: 'vis-canales',
    label: 'Adecuación de canales',
    question:
      '¿Los instrumentos (folletos, medios, web, presencial) están adaptados a las personas beneficiarias?',
  },
  {
    id: 'vis-referente',
    label: 'Posicionamiento sectorial',
    question:
      '¿Los seminarios, notas de prensa e informes consolidan a la entidad como referente fiable?',
  },
];

const currency = (value: number) =>
  new Intl.NumberFormat('es-ES', {
    style: 'currency',
    currency: 'EUR',
    maximumFractionDigits: 0,
  }).format(value);

export function MarketingFundraisingWorkbench({ state, onUpdate }: Props) {
  const [mode, setMode] = useState<'difusion' | 'visibilidad' | 'fundraising'>('difusion');

  const toggleChannel = (channelName: string) => {
    const exists = state.marketingChannels.includes(channelName);
    const next = exists
      ? state.marketingChannels.filter((c) => c !== channelName)
      : [...state.marketingChannels, channelName];
    onUpdate({ marketingChannels: next });
  };

  const visibilityScore = Object.values(state.visibilityChecks).filter(Boolean).length;
  const {
    annualRecurringIncome,
    corporateIncome,
    grossFundraising,
    netFundraising,
  } = computeWorkspaceMetrics(state);
  const roiRatio =
    state.fundraisingBudget > 0 ? (grossFundraising / state.fundraisingBudget).toFixed(1) : '0.0';

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Planificador de Difusión, Visibilidad y Captación · Marketing Social
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Contenido · Público · Canal, Evaluación de Visibilidad y Fundraising
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg overflow-x-auto">
          <button
            type="button"
            onClick={() => setMode('difusion')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              mode === 'difusion'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Megaphone className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Plan de Difusión</span>
          </button>
          <button
            type="button"
            onClick={() => setMode('visibilidad')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              mode === 'visibilidad'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Eye className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Visibilidad (3 Criterios)</span>
          </button>
          <button
            type="button"
            onClick={() => setMode('fundraising')}
            className={`inline-flex items-center gap-2 px-3.5 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              mode === 'fundraising'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Coins className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Captación y Fundraising</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12">
        <div className="lg:col-span-7 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8]">
          {mode === 'difusion' && (
            <div className="space-y-4">
              <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#57534E]">
                <span>Activa instrumentos combinando Contenido, Público y Canal</span>
                <span className="font-mono tabular-nums">
                  {state.marketingChannels.length} de {CHANNEL_LIBRARY.length} activos
                </span>
              </div>

              <div className="space-y-2.5">
                {CHANNEL_LIBRARY.map((ch) => {
                  const active = state.marketingChannels.includes(ch.name);
                  return (
                    <button
                      key={ch.name}
                      type="button"
                      onClick={() => toggleChannel(ch.name)}
                      className={`w-full text-left p-4 rounded-lg border transition-colors cursor-pointer ${
                        active
                          ? 'bg-[#9A3412]/5 border-[#9A3412]/40'
                          : 'bg-[#FBF9F5] border-[#E7E2D8] hover:bg-white'
                      }`}
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <div className="text-sm font-medium text-[#1C1917]">{ch.name}</div>
                          <div className="text-xs text-[#57534E] mt-1">
                            Público: {ch.audience} · Soporte: {ch.format}
                          </div>
                        </div>
                        <span
                          className={`inline-flex items-center gap-1 text-xs font-mono shrink-0 ${
                            active ? 'text-[#9A3412] font-medium' : 'text-[#78716C]'
                          }`}
                        >
                          {active && <Check className="w-3.5 h-3.5" aria-hidden="true" />}
                          <span>{active ? 'ACTIVO' : 'INACTIVO'}</span>
                        </span>
                      </div>
                      <p className="text-xs text-[#292524] leading-relaxed mt-2">
                        <span className="font-semibold">Contenido: </span>
                        {ch.contentFocus}
                      </p>
                      <p className="text-xs text-[#57534E] leading-relaxed mt-1">{ch.impactNote}</p>
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {mode === 'visibilidad' && (
            <div className="space-y-6">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="text-sm text-[#57534E] leading-relaxed">
                  Evalúa la percepción de la población beneficiaria, la ciudadanía y otras entidades
                  sobre el proyecto y la fiabilidad de la organización:
                </p>
              </div>

              <div className="space-y-2.5">
                {VISIBILITY_AUDIT_QUESTIONS.map((item) => {
                  const checked = Boolean(state.visibilityChecks[item.id]);
                  return (
                    <label
                      key={item.id}
                      className="flex items-start gap-3 p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg cursor-pointer hover:bg-white transition-colors"
                    >
                      <input
                        type="checkbox"
                        checked={checked}
                        onChange={(e) =>
                          onUpdate({
                            visibilityChecks: {
                              ...state.visibilityChecks,
                              [item.id]: e.target.checked,
                            },
                          })
                        }
                        className="mt-0.5 accent-[#9A3412] w-4 h-4 shrink-0"
                      />
                      <div className="text-xs leading-relaxed">
                        <div className="font-semibold text-[#1C1917]">{item.label}</div>
                        <div className="text-[#57534E] mt-0.5">{item.question}</div>
                      </div>
                    </label>
                  );
                })}
              </div>

              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg flex flex-wrap items-center justify-between gap-3">
                <span className="text-xs font-medium text-[#1C1917]">
                  Estado de visibilidad institucional ({visibilityScore}/3 criterios)
                </span>
                <span
                  className={`inline-flex items-center gap-1.5 text-xs font-mono ${
                    visibilityScore === 3 ? 'text-[#14532D]' : 'text-[#9A3412]'
                  }`}
                >
                  {visibilityScore === 3 ? (
                    <>
                      <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>REFERENTE CONSOLIDADO</span>
                    </>
                  ) : (
                    <>
                      <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>REFORZAR CANALES / POSICIONAMIENTO</span>
                    </>
                  )}
                </span>
              </div>

              <div className="pt-3 border-t border-[#E7E2D8] space-y-2">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                  Circulación selectiva y formatos creativos de resultados
                </div>
                <p className="text-xs text-[#292524] leading-relaxed">
                  Adapta cada hallazgo al decisor que lo necesita: informes ejecutivos breves y
                  notas de prensa para administraciones y medios; seminarios para entidades afines;
                  vídeos testimoniales, blog o teatro comunitario para vecinos y participantes.
                </p>
              </div>
            </div>
          )}

          {mode === 'fundraising' && (
            <div className="space-y-6">
              <p className="text-sm text-[#57534E] leading-relaxed">
                Combina acciones propias tradicionales (eventos, sorteos, venta de productos,
                colectas) con captación recurrente digital y alianzas RSC para reducir la dependencia
                exclusiva de subvenciones.
              </p>

              <div className="space-y-4">
                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                  <div className="flex justify-between text-xs mb-2">
                    <span className="font-medium text-[#1C1917]">
                      Base de personas socias recurrentes: {state.recurringDonorsTarget} socios/as
                    </span>
                    <span className="font-mono tabular-nums text-[#9A3412]">
                      {currency(annualRecurringIncome)}/año
                    </span>
                  </div>
                  <input
                    type="range"
                    min={10}
                    max={300}
                    step={5}
                    value={state.recurringDonorsTarget}
                    onChange={(e) => onUpdate({ recurringDonorsTarget: Number(e.target.value) })}
                    aria-label="Número de socios recurrentes"
                    className="w-full accent-[#9A3412]"
                  />
                </div>

                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                  <div className="flex justify-between text-xs mb-2">
                    <span className="font-medium text-[#1C1917]">
                      Cuota media mensual por socio/a: {currency(state.averageMonthlyGift)}/mes
                    </span>
                    <span className="font-mono tabular-nums text-[#57534E]">Fidelización anual</span>
                  </div>
                  <input
                    type="range"
                    min={5}
                    max={50}
                    step={1}
                    value={state.averageMonthlyGift}
                    onChange={(e) => onUpdate({ averageMonthlyGift: Number(e.target.value) })}
                    aria-label="Cuota media mensual"
                    className="w-full accent-[#9A3412]"
                  />
                </div>

                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                  <div className="flex justify-between text-xs mb-2">
                    <span className="font-medium text-[#1C1917]">
                      Alianzas con empresas locales (RSC): {state.corporateSponsorsCount} convenios
                    </span>
                    <span className="font-mono tabular-nums text-[#9A3412]">
                      {currency(corporateIncome)}/año
                    </span>
                  </div>
                  <input
                    type="range"
                    min={0}
                    max={10}
                    step={1}
                    value={state.corporateSponsorsCount}
                    onChange={(e) => onUpdate({ corporateSponsorsCount: Number(e.target.value) })}
                    aria-label="Alianzas con empresas"
                    className="w-full accent-[#9A3412]"
                  />
                </div>

                <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg">
                  <div className="flex justify-between text-xs mb-2">
                    <span className="font-medium text-[#1C1917]">
                      Inversión en campaña y materiales de captación:{' '}
                      {currency(state.fundraisingBudget)}
                    </span>
                    <span className="font-mono tabular-nums text-[#57534E]">Coste captación</span>
                  </div>
                  <input
                    type="range"
                    min={300}
                    max={8000}
                    step={100}
                    value={state.fundraisingBudget}
                    onChange={(e) => onUpdate({ fundraisingBudget: Number(e.target.value) })}
                    aria-label="Presupuesto de campaña"
                    className="w-full accent-[#9A3412]"
                  />
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Deck */}
        <div className="lg:col-span-5 p-6 lg:p-8 bg-[#FBF9F5] space-y-6">
          <div>
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-3">
              Proyección de Retorno y Sostenibilidad
            </div>
            <div className="grid grid-cols-2 gap-3">
              <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg">
                <div className="text-xs text-[#57534E]">Captación bruta anual</div>
                <div className="text-xl font-serif font-semibold tabular-nums text-[#1C1917] mt-1">
                  {currency(grossFundraising)}
                </div>
              </div>
              <div className="p-4 bg-white border border-[#E7E2D8] rounded-lg">
                <div className="text-xs text-[#57534E]">Ingreso neto libre</div>
                <div className="text-xl font-serif font-semibold tabular-nums text-[#14532D] mt-1">
                  {currency(netFundraising)}
                </div>
              </div>
            </div>
            <div className="mt-3 p-3.5 bg-white border border-[#E7E2D8] rounded-lg flex items-center justify-between text-xs">
              <span className="text-[#57534E]">Retorno por cada euro invertido</span>
              <span className="font-mono tabular-nums font-semibold text-[#9A3412]">
                {roiRatio} € recaudados / 1 € invertido
              </span>
            </div>
          </div>

          <div className="pt-4 border-t border-[#E7E2D8] space-y-2.5">
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
              Principios de Comunicación y Transparencia
            </div>
            <ul className="space-y-2 text-xs text-[#292524] leading-relaxed">
              <li className="pb-2 border-b border-[#EBE6DF]">
                1. El propio documento técnico del proyecto sirve como carta de presentación ante
                patrocinadores.
              </li>
              <li className="pb-2 border-b border-[#EBE6DF]">
                2. Divulgar abiertamente los resultados evita suspicacias y multiplica la
                replicabilidad sectorial.
              </li>
              <li>
                3. Testimonios siempre con consentimiento informado revocable y enfoque digno de
                capacidades.
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
