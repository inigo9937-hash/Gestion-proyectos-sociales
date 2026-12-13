import { useState } from 'react';
import {
  Plus,
  Trash2,
  CheckCircle2,
  AlertTriangle,
  Landmark,
  Download,
  ExternalLink,
} from 'lucide-react';
import {
  ActivityLineItem,
  MaterialResource,
  ProjectWorkspaceState,
  StaffMember,
} from '../../types/project';
import {
  calcStaffTotalCost,
  computeWorkspaceMetrics,
  formatEuro,
} from '../../utils/projectMetrics';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

const SPANISH_SUBSIDY_LINES = [
  {
    id: 'irpf-estatal',
    name: '0,7 % IRPF — Tramo Estatal (20 %)',
    organism: 'Ministerio de Derechos Sociales, Consumo y Agenda 2030',
    scope: 'Proyectos supraterritoriales (>1 CC. AA.), innovación o transferencia estatal.',
    requirements:
      'Entidad del Tercer Sector (Ley 43/2015), ámbito estatal, antigüedad mínima habitual de 3 años y solvencia técnica/financiera.',
    justification:
      'Cuenta justificativa auditada o con aportación de justificantes de gasto + pago bancario; sujeción a convenio de intervención social.',
    links: [
      {
        label: 'Portal 0,7 % Ministerio de Derechos Sociales',
        url: 'https://www.dsca.gob.es/es/index.php/servicios/ayudas-becas-subvenciones-y-premios/subvenciones-07',
        domain: 'dsca.gob.es',
      },
      {
        label: 'Aplicación de tramitación estatal (SIGES)',
        url: 'https://siges.mscbs.es/',
        domain: 'siges.mscbs.es',
      },
      {
        label: 'Ley 43/2015 del Tercer Sector (BOE)',
        url: 'https://www.boe.es/buscar/act.php?id=BOE-A-2015-10922',
        domain: 'boe.es',
      },
    ],
  },
  {
    id: 'irpf-autonomico',
    name: '0,7 % IRPF — Tramo Autonómico (80 %)',
    organism: 'Consejerías de Bienestar / Derechos Sociales de cada CC. AA.',
    scope: 'Proyectos ejecutados íntegramente dentro de una Comunidad Autónoma.',
    requirements:
      'Entidad sin ánimo de lucro inscrita en el registro autonómico (antigüedad habitual 1–3 años según CC. AA.), al corriente con AEAT/TGSS.',
    justification:
      'Publicación obligatoria en BDNS y boletín autonómico; memoria técnica de actuación + memoria económica por partidas.',
    links: [
      {
        label: 'Buscador autonómico en BDNS (SNPSAP)',
        url: 'https://www.infosubvenciones.es/bdnstrans',
        domain: 'infosubvenciones.es',
      },
      {
        label: 'Seguimiento 0,7 % (Plataforma Tercer Sector)',
        url: 'https://www.plataformatercersector.es',
        domain: 'plataformatercersector.es',
      },
    ],
  },
  {
    id: 'diputaciones-comarcas',
    name: 'Diputaciones Provinciales y Consejos Comarcales',
    organism: 'Áreas de Acción Social y Cooperación Municipal',
    scope: 'Proximidad territorial, especialmente municipios pequeños y comarcas rurales.',
    requirements:
      'Sede o delegación en la provincia/comarca, fines estatutarios sociales y sin deudas con la entidad local convocante (LGS 38/2003).',
    justification:
      'Cuenta justificativa ordinaria, simplificada o por módulos + obligación de incluir logos institucionales en cartelería y web.',
    links: [
      {
        label: 'Filtrar entidades locales en BDNS',
        url: 'https://www.infosubvenciones.es/bdnstrans',
        domain: 'infosubvenciones.es',
      },
      {
        label: 'FEMP · Fondos y cooperación local',
        url: 'https://femp-fondos-europa.es',
        domain: 'femp-fondos-europa.es',
      },
      {
        label: 'Ley 38/2003 General de Subvenciones (BOE)',
        url: 'https://www.boe.es/buscar/act.php?id=BOE-A-2003-20977',
        domain: 'boe.es',
      },
    ],
  },
  {
    id: 'bdns-concierto',
    name: 'BDNS, Concierto Social y Licitaciones / UE',
    organism: 'Base de Datos Nacional de Subvenciones / Entes contratantes',
    scope: 'Seguimiento oficial de extractos, plazos, resoluciones, conciertos y fondos europeos.',
    requirements:
      'Certificado digital de representante, cumplimiento de transparencia, plan de igualdad o protección a la infancia según actividad.',
    justification:
      'Plazo habitual de subsanación de 10 días hábiles; prohibición de pagos en efectivo por encima del límite legal vigente.',
    links: [
      {
        label: 'Buscador oficial BDNS / SNPSAP',
        url: 'https://www.infosubvenciones.es/bdnstrans',
        domain: 'infosubvenciones.es',
      },
      {
        label: 'Fondo Social Europeo Plus (UAFSE · MITES)',
        url: 'https://www.mites.gob.es/UAFSE/',
        domain: 'mites.gob.es',
      },
      {
        label: 'Secretaría General de Fondos Europeos',
        url: 'https://fondoseuropeos.hacienda.gob.es',
        domain: 'fondoseuropeos.hacienda.gob.es',
      },
    ],
  },
];

const SPANISH_OFFICIAL_DIRECTORY = [
  {
    category: 'Convocatorias y Fondos',
    items: [
      {
        title: 'BDNS / SNPSAP — Buscador nacional de subvenciones',
        note: 'Convocatorias estatales, autonómicas, diputaciones y alertas.',
        url: 'https://www.infosubvenciones.es/bdnstrans',
        domain: 'infosubvenciones.es',
      },
      {
        title: '0,7 % IRPF Tramo Estatal (Ministerio de Derechos Sociales)',
        note: 'Bases reguladoras, resoluciones y calendario estatal.',
        url: 'https://www.dsca.gob.es/es/index.php/servicios/ayudas-becas-subvenciones-y-premios/subvenciones-07',
        domain: 'dsca.gob.es',
      },
      {
        title: 'Fondo Social Europeo Plus (FSE+ · UAFSE)',
        note: 'Programas operativos de empleo e inclusión social 2021–2027.',
        url: 'https://www.mites.gob.es/UAFSE/',
        domain: 'mites.gob.es',
      },
      {
        title: 'FEMP — Portal de fondos para entidades locales y diputaciones',
        note: 'Guías para ayuntamientos, diputaciones y consejos comarcales.',
        url: 'https://femp-fondos-europa.es',
        domain: 'femp-fondos-europa.es',
      },
    ],
  },
  {
    category: 'Normativa y Firma Electrónica',
    items: [
      {
        title: 'Ley 38/2003, General de Subvenciones (Texto consolidado BOE)',
        note: 'Requisitos Art. 13, concurrencia, gastos subvencionables y reintegro.',
        url: 'https://www.boe.es/buscar/act.php?id=BOE-A-2003-20977',
        domain: 'boe.es',
      },
      {
        title: 'Ley 43/2015, del Tercer Sector de Acción Social (BOE)',
        note: 'Reconocimiento jurídico, diálogo civil y medidas de fomento.',
        url: 'https://www.boe.es/buscar/act.php?id=BOE-A-2015-10922',
        domain: 'boe.es',
      },
      {
        title: 'Certificado de Representante de Persona Jurídica (FNMT)',
        note: 'Imprescindible para presentar solicitudes en nombre de la entidad.',
        url: 'https://www.sede.fnmt.gob.es/certificados/certificado-de-representante/persona-juridica',
        domain: 'sede.fnmt.gob.es',
      },
      {
        title: 'AutoFirma — Descarga oficial de firma electrónica',
        note: 'Requerido en sedes electrónicas estatales, diputaciones y SIGES.',
        url: 'https://firmaelectronica.gob.es/Home/Descargas.html',
        domain: 'firmaelectronica.gob.es',
      },
    ],
  },
];

const SPANISH_FILING_CHECKLIST = [
  {
    id: 'fil-certificado',
    group: 'Sede Electrónica',
    label:
      'Certificado Electrónico de Representante de Persona Jurídica (FNMT) y Autofirma instalados (no usar DNI personal)',
  },
  {
    id: 'fil-art13',
    group: 'Jurídico (Art. 13 LGS)',
    label:
      'Declaración responsable Art. 13 Ley 38/2003 y certificados al corriente con Hacienda (AEAT), Seguridad Social (TGSS) y ente local',
  },
  {
    id: 'fil-poderes',
    group: 'Jurídico / Entidad',
    label:
      'NIF, estatutos inscritos, acreditación de poderes de representación y certificado de titularidad bancaria',
  },
  {
    id: 'fil-formulario',
    group: 'Documental / Técnico',
    label:
      'Memoria técnica adaptada estrictamente al formulario oficial + dossier institucional separado',
  },
  {
    id: 'fil-anexos',
    group: 'Condiciones previas',
    label:
      'Anexos con actas/cesiones de locales, cartas de apoyo local y objetivos verificables (EML / SMART)',
  },
  {
    id: 'fil-proforma',
    group: 'Presupuesto',
    label:
      'Gastos respaldados con facturas pro forma, anexo de valorización en especie y gastos indirectos ≤ 10 %',
  },
  {
    id: 'fil-csv',
    group: 'Registro final',
    label:
      'Presentación dentro del plazo (15–30 días hábiles en BOP/BDNS) y descarga del resguardo de registro con CSV',
  },
];

export function ResourcesFinanceWorkbench({ state, onUpdate }: Props) {
  const [activeTab, setActiveTab] = useState<
    'plantilla' | 'materiales' | 'actividades' | 'financiacion' | 'espana'
  >('plantilla');
  const [selectedSubsidyId, setSelectedSubsidyId] = useState(SPANISH_SUBSIDY_LINES[0].id);
  const [newRole, setNewRole] = useState('');
  const [newGross, setNewGross] = useState(1600);
  const [newHours, setNewHours] = useState(20);
  const [newActivityResult, setNewActivityResult] = useState('R2 · Atención directa e itinerarios');
  const [newActivityName, setNewActivityName] = useState('');
  const [newActivityUnit, setNewActivityUnit] = useState('Horas técnicas');
  const [newActivityQty, setNewActivityQty] = useState(20);
  const [newActivityUnitCost, setNewActivityUnitCost] = useState(25);

  const {
    totalStaffCost,
    totalMaterialsCost,
    directAidCost,
    nonAidMaterialsCost,
    evaluationCost,
    awarenessBudget,
    totalInnovationCost,
    directCosts,
    indirectCosts,
    contingencyCosts,
    grandTotalBudget,
    totalActivitiesCost,
  } = computeWorkspaceMetrics(state);

  const indirectOk = state.indirectRatePct <= 10;
  const contingencyOk = state.contingencyRatePct <= 5;
  const fundingSum =
    state.fundingMix.publicGrantPct +
    state.fundingMix.ownContributionPct +
    state.fundingMix.privateFundraisingPct +
    state.fundingMix.beneficiaryValuedPct;

  const selectedSubsidy =
    SPANISH_SUBSIDY_LINES.find((s) => s.id === selectedSubsidyId) ?? SPANISH_SUBSIDY_LINES[0];

  const handleAddStaff = () => {
    if (!newRole.trim()) return;
    const next: StaffMember = {
      id: `st-${Date.now()}`,
      role: newRole.trim(),
      contractType: 'Convenio Intervención Social',
      hoursPerWeek: newHours,
      grossMonthlySalary: newGross,
      employerSocialSecurityPct: 31.5,
      months: 12,
    };
    onUpdate({ staff: [...state.staff, next] });
    setNewRole('');
  };

  const handleRemoveStaff = (id: string) => {
    if (state.staff.length <= 1) return;
    onUpdate({ staff: state.staff.filter((s) => s.id !== id) });
  };

  const handleUpdateMaterialOwnership = (id: string, ownership: MaterialResource['ownership']) => {
    onUpdate({
      materials: state.materials.map((m) =>
        m.id === id
          ? {
              ...m,
              ownership,
              estimatedCost:
                ownership === 'Cedido' || ownership === 'Propio' ? 0 : m.estimatedCost || 1200,
            }
          : m
      ),
    });
  };

  const handleUpdateMaterialCost = (id: string, estimatedCost: number) => {
    onUpdate({
      materials: state.materials.map((m) =>
        m.id === id ? { ...m, estimatedCost: Math.max(0, estimatedCost) } : m
      ),
    });
  };

  const handleAddActivity = () => {
    if (!newActivityName.trim()) return;
    const next: ActivityLineItem = {
      id: `act-${Date.now()}`,
      resultGroup: newActivityResult.trim() || 'R2 · Atención directa e itinerarios',
      activity: newActivityName.trim(),
      unit: newActivityUnit.trim() || 'Unidades',
      quantity: Math.max(0, newActivityQty),
      unitCost: Math.max(0, newActivityUnitCost),
    };
    onUpdate({ activityItems: [...state.activityItems, next] });
    setNewActivityName('');
  };

  const handleUpdateActivity = (id: string, patch: Partial<ActivityLineItem>) => {
    onUpdate({
      activityItems: state.activityItems.map((item) =>
        item.id === id ? { ...item, ...patch } : item
      ),
    });
  };

  const handleRemoveActivity = (id: string) => {
    if (state.activityItems.length <= 1) return;
    onUpdate({
      activityItems: state.activityItems.filter((item) => item.id !== id),
    });
  };

  const handleUpdateFundingSlice = (
    key: keyof ProjectWorkspaceState['fundingMix'],
    value: number
  ) => {
    onUpdate({
      fundingMix: {
        ...state.fundingMix,
        [key]: value,
      },
    });
  };

  const matrixRows = [
    { label: '1. Recursos humanos (salarios, SS, formación)', total: totalStaffCost },
    { label: '2. Recursos materiales y servicios', total: nonAidMaterialsCost },
    { label: '3. Recursos monetarios (ayudas directas/becas)', total: directAidCost },
    { label: '4. Seguimiento, evaluación y línea de base', total: evaluationCost },
    { label: '5. Sensibilización previa y voluntariado', total: awarenessBudget },
    { label: '6. Pilotos e I+D+i social', total: totalInnovationCost },
    {
      label: `7. Gastos indirectos (${state.indirectRatePct.toFixed(1)} %)`,
      total: indirectCosts,
    },
    {
      label: `8. Imprevistos y varios (${state.contingencyRatePct.toFixed(1)} %)`,
      total: contingencyCosts,
    },
  ];

  const handleDownloadSpreadsheet = () => {
    const ownRatio = state.fundingMix.ownContributionPct / 100;
    const benRatio = state.fundingMix.beneficiaryValuedPct / 100;
    const actRatio = state.fundingMix.privateFundraisingPct / 100;
    const pubRatio = state.fundingMix.publicGrantPct / 100;

    const lines: string[] = [
      `PLANTILLA PRESUPUESTARIA - ${state.projectName}`,
      '',
      '1. PRESUPUESTO POR ACTIVIDADES (EVALUACION DE EFICIENCIA)',
      'Resultado;Actividad / Tarea;Unidad de medida;Cantidad;Coste Unitario (EUR);Coste Total (EUR)',
      ...state.activityItems.map(
        (item) =>
          `"${item.resultGroup.replace(/"/g, '""')}";"${item.activity.replace(/"/g, '""')}";"${item.unit.replace(/"/g, '""')}";${item.quantity};${item.unitCost};${
            item.quantity * item.unitCost
          }`
      ),
      `TOTAL POR ACTIVIDADES;;;;;${totalActivitiesCost}`,
      '',
      '2. MATRIZ DE DOBLE ENTRADA POR PARTIDAS Y COFINANCIADORES',
      'Partida de Gasto;Total Partida (EUR);Aportacion Propia (EUR);Beneficiarios / Especie (EUR);Actividades Propias (EUR);Subvencion Externa (EUR)',
      ...matrixRows.map(
        (row) =>
          `"${row.label}";${Math.round(row.total)};${Math.round(row.total * ownRatio)};${Math.round(
            row.total * benRatio
          )};${Math.round(row.total * actRatio)};${Math.round(row.total * pubRatio)}`
      ),
      `TOTAL GENERAL;${Math.round(grandTotalBudget)};${Math.round(
        grandTotalBudget * ownRatio
      )};${Math.round(grandTotalBudget * benRatio)};${Math.round(
        grandTotalBudget * actRatio
      )};${Math.round(grandTotalBudget * pubRatio)}`,
    ];

    const csvContent = '\uFEFF' + lines.join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'presupuesto_proyecto_social.csv';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  return (
    <div className="bg-white border border-[#E7E2D8] rounded-xl overflow-hidden">
      {/* Header */}
      <div className="px-6 py-5 border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 bg-[#F7F4EE]/60">
        <div>
          <p className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
            Simulador Económico, Laboral y Convocatorias · Recursos y Finanzas
          </p>
          <h4 className="text-xl font-serif font-semibold text-[#1C1917] mt-1">
            Por Actividades, Matriz Doble Entrada, Regla 10 % / 5 % y España
          </h4>
        </div>

        <div className="flex items-center gap-1 p-1 bg-[#EBE6DF] rounded-lg overflow-x-auto">
          <button
            type="button"
            onClick={() => setActiveTab('plantilla')}
            className={`px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'plantilla'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            Plantilla RR. HH.
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('materiales')}
            className={`px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'materiales'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            Materiales y Eval.
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('actividades')}
            className={`px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'actividades'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            Por Actividades
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('financiacion')}
            className={`px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'financiacion'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            Doble Entrada
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('espana')}
            className={`inline-flex items-center gap-1.5 px-3 py-2 text-xs font-medium rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
              activeTab === 'espana'
                ? 'bg-white text-[#1C1917] shadow-xs'
                : 'text-[#57534E] hover:text-[#1C1917]'
            }`}
          >
            <Landmark className="w-3.5 h-3.5" aria-hidden="true" />
            <span>Subvenciones España</span>
          </button>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-12">
        {/* Interactive Stage */}
        <div className="lg:col-span-8 p-6 lg:p-8 border-b lg:border-b-0 lg:border-r border-[#E7E2D8]">
          {activeTab === 'plantilla' && (
            <div className="space-y-5">
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] text-xs font-mono uppercase tracking-wider text-[#57534E]">
                      <th className="py-2.5 pr-3 font-medium">Perfil y convenio</th>
                      <th className="py-2.5 px-3 font-medium text-right">H/sem</th>
                      <th className="py-2.5 px-3 font-medium text-right">Bruto/mes</th>
                      <th className="py-2.5 px-3 font-medium text-right">SS (%)</th>
                      <th className="py-2.5 px-3 font-medium text-right">Coste anual</th>
                      <th className="py-2.5 pl-2 font-medium text-right">Acción</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF] text-sm">
                    {state.staff.map((member) => (
                      <tr key={member.id} className="hover:bg-[#FBF9F5]">
                        <td className="py-3 pr-3">
                          <div className="font-medium text-[#1C1917]">{member.role}</div>
                          <div className="text-xs text-[#78716C]">{member.contractType}</div>
                        </td>
                        <td className="py-3 px-3 text-right font-mono tabular-nums text-xs">
                          {member.hoursPerWeek} h
                        </td>
                        <td className="py-3 px-3 text-right font-mono tabular-nums text-xs">
                          {formatEuro(member.grossMonthlySalary)}
                        </td>
                        <td className="py-3 px-3 text-right font-mono tabular-nums text-xs text-[#57534E]">
                          {member.employerSocialSecurityPct.toFixed(1)}%
                        </td>
                        <td className="py-3 px-3 text-right font-mono tabular-nums font-medium text-[#1C1917]">
                          {formatEuro(calcStaffTotalCost(member))}
                        </td>
                        <td className="py-3 pl-2 text-right">
                          <button
                            type="button"
                            onClick={() => handleRemoveStaff(member.id)}
                            disabled={state.staff.length <= 1}
                            aria-label={`Eliminar ${member.role}`}
                            className="p-1.5 text-[#78716C] hover:text-[#9A3412] disabled:opacity-30 cursor-pointer"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Add staff bar */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
                <div className="sm:col-span-5">
                  <label className="block text-xs text-[#57534E] mb-1">
                    Añadir puesto remunerado
                  </label>
                  <input
                    type="text"
                    value={newRole}
                    onChange={(e) => setNewRole(e.target.value)}
                    placeholder="Ej. Educador/a social"
                    className="w-full px-3 py-2 text-sm bg-white border border-[#D6CEBE] rounded-md focus:outline-none focus-visible:ring-2 focus-visible:ring-[#78350F]"
                  />
                </div>
                <div className="sm:col-span-2">
                  <label className="block text-xs text-[#57534E] mb-1">Horas/sem</label>
                  <input
                    type="number"
                    min={4}
                    max={40}
                    value={newHours}
                    onChange={(e) => setNewHours(Number(e.target.value) || 0)}
                    className="w-full px-3 py-2 text-sm font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-3">
                  <label className="block text-xs text-[#57534E] mb-1">Bruto mensual (€)</label>
                  <input
                    type="number"
                    min={300}
                    step={50}
                    value={newGross}
                    onChange={(e) => setNewGross(Number(e.target.value) || 0)}
                    className="w-full px-3 py-2 text-sm font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-2">
                  <button
                    type="button"
                    onClick={handleAddStaff}
                    className="w-full inline-flex items-center justify-center gap-1.5 px-3 py-2 text-xs font-medium text-white bg-[#78350F] hover:bg-[#5E280A] rounded-md transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                  >
                    <Plus className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>Añadir</span>
                  </button>
                </div>
              </div>

              {/* Voluntariado */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">
                    Voluntariado complementario (seguros y capacitación incluidos)
                  </div>
                  <div className="text-xs text-[#57534E] mt-0.5">
                    Valorizable en anexo documental si aplica, sin sustituir empleo de convenio
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <input
                    type="range"
                    min={0}
                    max={1200}
                    step={20}
                    value={state.volunteerHoursTotal}
                    onChange={(e) => onUpdate({ volunteerHoursTotal: Number(e.target.value) })}
                    aria-label="Horas anuales de voluntariado"
                    className="w-32 accent-[#78350F]"
                  />
                  <span className="font-mono tabular-nums text-sm font-medium text-[#1C1917] w-20 text-right">
                    {state.volunteerHoursTotal} h/año
                  </span>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'materiales' && (
            <div className="space-y-5">
              <p className="text-xs text-[#57534E]">
                Respalda los costes materiales con facturas pro forma y cambia el régimen de
                tenencia (Propio, Cedido, Alquilado o Adquirido) para ver el impacto presupuestario.
              </p>
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] text-xs font-mono uppercase tracking-wider text-[#57534E]">
                      <th className="py-2.5 pr-3 font-medium">Recurso / Partida</th>
                      <th className="py-2.5 px-3 font-medium">Tipo</th>
                      <th className="py-2.5 px-3 font-medium">Régimen</th>
                      <th className="py-2.5 pl-3 font-medium text-right">Coste imputado</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF] text-sm">
                    {state.materials.map((item) => (
                      <tr key={item.id} className="hover:bg-[#FBF9F5]">
                        <td className="py-3 pr-3 font-medium text-[#1C1917]">{item.name}</td>
                        <td className="py-3 px-3 text-xs text-[#57534E]">{item.category}</td>
                        <td className="py-3 px-3">
                          <select
                            value={item.ownership}
                            onChange={(e) =>
                              handleUpdateMaterialOwnership(
                                item.id,
                                e.target.value as MaterialResource['ownership']
                              )
                            }
                            aria-label={`Régimen de ${item.name}`}
                            className="px-2.5 py-1 text-xs bg-white border border-[#D6CEBE] rounded-md text-[#1C1917]"
                          >
                            <option value="Propio">Propio</option>
                            <option value="Cedido">Cedido</option>
                            <option value="Alquilado">Alquilado</option>
                            <option value="Adquirido">Adquirido</option>
                          </select>
                        </td>
                        <td className="py-3 pl-3 text-right font-mono tabular-nums font-medium">
                          {item.ownership === 'Propio' || item.ownership === 'Cedido' ? (
                            <span className="text-[#57534E]">{formatEuro(item.estimatedCost)}</span>
                          ) : (
                            <input
                              type="number"
                              min={0}
                              step={50}
                              value={item.estimatedCost}
                              onChange={(e) =>
                                handleUpdateMaterialCost(item.id, Number(e.target.value) || 0)
                              }
                              aria-label={`Coste imputado para ${item.name}`}
                              className="w-24 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm text-[#1C1917]"
                            />
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              {/* Costes de evaluación y línea de base */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg flex flex-wrap items-center justify-between gap-4">
                <div>
                  <div className="text-sm font-medium text-[#1C1917]">
                    Costes de evaluación, línea de base y verificación
                  </div>
                  <div className="text-xs text-[#57534E] mt-0.5">
                    Partida específica para encuestas, recogida de indicadores CCT o evaluación final
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <input
                    type="range"
                    min={0}
                    max={4000}
                    step={50}
                    value={evaluationCost}
                    onChange={(e) => onUpdate({ evaluationCost: Number(e.target.value) })}
                    aria-label="Coste de evaluación y verificación"
                    className="w-32 accent-[#78350F]"
                  />
                  <span className="font-mono tabular-nums text-sm font-medium text-[#1C1917] w-20 text-right">
                    {formatEuro(evaluationCost)}
                  </span>
                </div>
              </div>
            </div>
          )}

          {activeTab === 'actividades' && (
            <div className="space-y-5">
              <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#57534E]">
                <span>
                  Desglosa unidades de medida, cantidad y coste unitario para medir la eficiencia de
                  cada resultado:
                </span>
                <span className="font-mono tabular-nums font-semibold text-[#1C1917]">
                  Total actividades: {formatEuro(totalActivitiesCost)}
                </span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] text-[11px] font-mono uppercase tracking-wider text-[#57534E]">
                      <th className="py-2.5 pr-3 font-medium">Resultado / Actividad</th>
                      <th className="py-2.5 px-2 font-medium">Unidad</th>
                      <th className="py-2.5 px-2 font-medium text-right">Cant.</th>
                      <th className="py-2.5 px-2 font-medium text-right">Unitario (€)</th>
                      <th className="py-2.5 px-2 font-medium text-right">Total</th>
                      <th className="py-2.5 pl-2 font-medium text-right">Acción</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF] text-xs">
                    {state.activityItems.map((item) => (
                      <tr key={item.id} className="hover:bg-[#FBF9F5]">
                        <td className="py-3 pr-3">
                          <div className="font-mono text-[11px] text-[#78350F]">
                            {item.resultGroup}
                          </div>
                          <div className="font-medium text-[#1C1917] mt-0.5">{item.activity}</div>
                        </td>
                        <td className="py-3 px-2 text-[#57534E]">{item.unit}</td>
                        <td className="py-3 px-2 text-right">
                          <input
                            type="number"
                            min={0}
                            value={item.quantity}
                            onChange={(e) =>
                              handleUpdateActivity(item.id, {
                                quantity: Math.max(0, Number(e.target.value) || 0),
                              })
                            }
                            aria-label={`Cantidad para ${item.activity}`}
                            className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm"
                          />
                        </td>
                        <td className="py-3 px-2 text-right">
                          <input
                            type="number"
                            min={0}
                            value={item.unitCost}
                            onChange={(e) =>
                              handleUpdateActivity(item.id, {
                                unitCost: Math.max(0, Number(e.target.value) || 0),
                              })
                            }
                            aria-label={`Coste unitario para ${item.activity}`}
                            className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-sm"
                          />
                        </td>
                        <td className="py-3 px-2 text-right font-mono tabular-nums font-semibold text-[#1C1917]">
                          {formatEuro(item.quantity * item.unitCost)}
                        </td>
                        <td className="py-3 pl-2 text-right">
                          <button
                            type="button"
                            onClick={() => handleRemoveActivity(item.id)}
                            disabled={state.activityItems.length <= 1}
                            aria-label={`Eliminar ${item.activity}`}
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

              {/* Add activity row */}
              <div className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg grid grid-cols-1 sm:grid-cols-12 gap-3 items-end">
                <div className="sm:col-span-3">
                  <label className="block text-xs text-[#57534E] mb-1">Resultado</label>
                  <select
                    value={newActivityResult}
                    onChange={(e) => setNewActivityResult(e.target.value)}
                    aria-label="Grupo de resultado"
                    className="w-full px-2.5 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md text-[#1C1917]"
                  >
                    <option value="R1 · Diagnóstico y línea de base">R1 · Diagnóstico</option>
                    <option value="R2 · Atención directa e itinerarios">R2 · Atención directa</option>
                    <option value="R3 · Evaluación y cierre">R3 · Evaluación</option>
                  </select>
                </div>
                <div className="sm:col-span-4">
                  <label className="block text-xs text-[#57534E] mb-1">Actividad o tarea</label>
                  <input
                    type="text"
                    value={newActivityName}
                    onChange={(e) => setNewActivityName(e.target.value)}
                    placeholder="Ej. Sesiones grupales de alfabetización"
                    className="w-full px-3 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md focus:outline-none focus-visible:ring-2 focus-visible:ring-[#78350F]"
                  />
                </div>
                <div className="sm:col-span-2">
                  <label className="block text-xs text-[#57534E] mb-1">Unidad</label>
                  <input
                    type="text"
                    value={newActivityUnit}
                    onChange={(e) => setNewActivityUnit(e.target.value)}
                    placeholder="Horas"
                    className="w-full px-2.5 py-2 text-xs bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-1">
                  <label className="block text-xs text-[#57534E] mb-1">Cant.</label>
                  <input
                    type="number"
                    min={0}
                    value={newActivityQty}
                    onChange={(e) => setNewActivityQty(Number(e.target.value) || 0)}
                    className="w-full px-2 py-2 text-xs font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                  />
                </div>
                <div className="sm:col-span-2 flex gap-2 items-end">
                  <div className="flex-1 min-w-0">
                    <label className="block text-xs text-[#57534E] mb-1">€/ud.</label>
                    <input
                      type="number"
                      min={0}
                      value={newActivityUnitCost}
                      onChange={(e) => setNewActivityUnitCost(Number(e.target.value) || 0)}
                      className="w-full px-2 py-2 text-xs font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-md"
                    />
                  </div>
                  <button
                    type="button"
                    onClick={handleAddActivity}
                    aria-label="Añadir actividad"
                    className="inline-flex items-center justify-center p-2 text-white bg-[#78350F] hover:bg-[#5E280A] rounded-md transition-colors shrink-0 cursor-pointer"
                  >
                    <Plus className="w-4 h-4" aria-hidden="true" />
                  </button>
                </div>
              </div>

              <div className="p-3.5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg text-xs text-[#57534E] leading-relaxed">
                <span className="font-semibold text-[#1C1917]">Evaluación de eficiencia: </span>
                Sumando las actividades de un mismo resultado (R1, R2 o R3) conoces exactamente
                cuánto cuesta producir cada servicio o bien entregado.
              </div>
            </div>
          )}

          {activeTab === 'financiacion' && (
            <div className="space-y-6">
              <div className="p-3.5 bg-[#78350F]/6 border border-[#78350F]/25 rounded-lg text-xs text-[#292524] leading-relaxed">
                <span className="font-semibold text-[#78350F]">Regla de diseño financiero: </span>
                No empieces fijando el importe de la subvención externa para cuadrar después el
                resto. Calcula primero la aportación propia, local y de beneficiarios, y solicita
                fuera solo la brecha restante.
              </div>

              <div>
                <div className="flex items-center justify-between text-xs mb-2">
                  <span className="font-mono uppercase tracking-wider text-[#57534E]">
                    Matriz de doble entrada (Partidas × Cofinanciadores)
                  </span>
                  <span
                    className={`inline-flex items-center gap-1.5 font-medium tabular-nums ${
                      fundingSum === 100 ? 'text-[#14532D]' : 'text-[#9A3412]'
                    }`}
                  >
                    {fundingSum === 100 ? (
                      <>
                        <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>TOTAL CUBIERTO: 100 %</span>
                      </>
                    ) : (
                      <>
                        <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>SUMA ACTUAL: {fundingSum} % (AJUSTAR A 100 %)</span>
                      </>
                    )}
                  </span>
                </div>

                {/* Stacked visual bar */}
                <div className="h-3 w-full bg-[#EBE6DF] rounded-full overflow-hidden flex">
                  <div
                    style={{ width: `${Math.min(100, state.fundingMix.publicGrantPct)}%` }}
                    className="bg-[#1E3A8A] transition-all"
                  />
                  <div
                    style={{ width: `${Math.min(100, state.fundingMix.ownContributionPct)}%` }}
                    className="bg-[#78350F] transition-all"
                  />
                  <div
                    style={{ width: `${Math.min(100, state.fundingMix.privateFundraisingPct)}%` }}
                    className="bg-[#9A3412] transition-all"
                  />
                  <div
                    style={{ width: `${Math.min(100, state.fundingMix.beneficiaryValuedPct)}%` }}
                    className="bg-[#14532D] transition-all"
                  />
                </div>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                {[
                  {
                    key: 'ownContributionPct' as const,
                    label: '1. Aportación propia de la entidad',
                    note: 'Calcular primero (fondos propios y reservas)',
                    color: 'bg-[#78350F]',
                  },
                  {
                    key: 'beneficiaryValuedPct' as const,
                    label: '2. Beneficiarios (cuotas / especie valorizada)',
                    note: 'Valorizado a precio real de mercado en anexo',
                    color: 'bg-[#14532D]',
                  },
                  {
                    key: 'privateFundraisingPct' as const,
                    label: '3. Actividades propias y particulares',
                    note: 'Sorteos, fiestas, venta de productos, socios',
                    color: 'bg-[#9A3412]',
                  },
                  {
                    key: 'publicGrantPct' as const,
                    label: '4. Subvenciones públicas (IRPF / Diputación)',
                    note: 'Concurrencia competitiva BDNS o concierto',
                    color: 'bg-[#1E3A8A]',
                  },
                ].map((source) => {
                  const pct = state.fundingMix[source.key];
                  return (
                    <div
                      key={source.key}
                      className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-2"
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <span className={`w-2.5 h-2.5 rounded-xs ${source.color}`} />
                          <span className="text-sm font-medium text-[#1C1917]">{source.label}</span>
                        </div>
                        <span className="font-mono tabular-nums text-xs font-semibold text-[#1C1917]">
                          {pct}% · {formatEuro((grandTotalBudget * pct) / 100)}
                        </span>
                      </div>
                      <input
                        type="range"
                        min={0}
                        max={100}
                        value={pct}
                        onChange={(e) => handleUpdateFundingSlice(source.key, Number(e.target.value))}
                        aria-label={source.label}
                        className="w-full accent-[#78350F]"
                      />
                      <p className="text-xs text-[#78716C]">{source.note}</p>
                    </div>
                  );
                })}
              </div>

              {/* Real Double-Entry Matrix Table */}
              <div className="pt-2 overflow-x-auto">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-2">
                  Cuadro de doble entrada (8 partidas × 4 cofinanciadores)
                </div>
                <table className="w-full text-left border-collapse text-xs">
                  <thead>
                    <tr className="border-b border-[#E7E2D8] font-mono text-[11px] text-[#57534E]">
                      <th className="py-2 pr-2 font-medium">Partida</th>
                      <th className="py-2 px-2 font-medium text-right">Propia</th>
                      <th className="py-2 px-2 font-medium text-right">Benefic.</th>
                      <th className="py-2 px-2 font-medium text-right">Activid.</th>
                      <th className="py-2 px-2 font-medium text-right">Externa</th>
                      <th className="py-2 pl-2 font-medium text-right">Total</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#EBE6DF]">
                    {matrixRows.map((row) => (
                      <tr key={row.label} className="hover:bg-[#FBF9F5]">
                        <td className="py-2 pr-2 text-[#1C1917]">{row.label}</td>
                        <td className="py-2 px-2 text-right font-mono tabular-nums text-[#57534E]">
                          {formatEuro((row.total * state.fundingMix.ownContributionPct) / 100)}
                        </td>
                        <td className="py-2 px-2 text-right font-mono tabular-nums text-[#57534E]">
                          {formatEuro((row.total * state.fundingMix.beneficiaryValuedPct) / 100)}
                        </td>
                        <td className="py-2 px-2 text-right font-mono tabular-nums text-[#57534E]">
                          {formatEuro((row.total * state.fundingMix.privateFundraisingPct) / 100)}
                        </td>
                        <td className="py-2 px-2 text-right font-mono tabular-nums text-[#1E3A8A]">
                          {formatEuro((row.total * state.fundingMix.publicGrantPct) / 100)}
                        </td>
                        <td className="py-2 pl-2 text-right font-mono tabular-nums font-semibold text-[#1C1917]">
                          {formatEuro(row.total)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}

          {activeTab === 'espana' && (
            <div className="space-y-5">
              <div className="text-xs text-[#57534E] leading-relaxed">
                Compara las vías públicas más habituales en España para proyectos sociales (Ley
                38/2003 General de Subvenciones y Ley 43/2015 del Tercer Sector):
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                {SPANISH_SUBSIDY_LINES.map((line) => {
                  const active = line.id === selectedSubsidy.id;
                  return (
                    <button
                      key={line.id}
                      type="button"
                      onClick={() => setSelectedSubsidyId(line.id)}
                      className={`text-left p-3.5 rounded-lg border text-xs transition-colors cursor-pointer ${
                        active
                          ? 'bg-[#78350F] text-white border-[#78350F]'
                          : 'bg-[#FBF9F5] text-[#1C1917] border-[#E7E2D8] hover:bg-white'
                      }`}
                    >
                      <div className="font-semibold leading-snug">{line.name}</div>
                      <div
                        className={`mt-1 text-[11px] ${
                          active ? 'text-white/80' : 'text-[#57534E]'
                        }`}
                      >
                        {line.organism}
                      </div>
                    </button>
                  );
                })}
              </div>

              <div className="p-5 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-3.5">
                <h5 className="text-base font-serif font-semibold text-[#1C1917]">
                  {selectedSubsidy.name}
                </h5>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
                  <div className="p-3 bg-white border border-[#E7E2D8] rounded-md">
                    <span className="font-mono uppercase text-[11px] text-[#78350F] block mb-1">
                      Ámbito y objeto
                    </span>
                    <span className="text-[#292524] leading-relaxed">{selectedSubsidy.scope}</span>
                  </div>
                  <div className="p-3 bg-white border border-[#E7E2D8] rounded-md">
                    <span className="font-mono uppercase text-[11px] text-[#1E3A8A] block mb-1">
                      Requisitos habituales
                    </span>
                    <span className="text-[#292524] leading-relaxed">
                      {selectedSubsidy.requirements}
                    </span>
                  </div>
                  <div className="p-3 bg-white border border-[#E7E2D8] rounded-md">
                    <span className="font-mono uppercase text-[11px] text-[#14532D] block mb-1">
                      Justificación y control
                    </span>
                    <span className="text-[#292524] leading-relaxed">
                      {selectedSubsidy.justification}
                    </span>
                  </div>
                </div>

                {/* Direct official links for selected subsidy line */}
                <div className="pt-2 border-t border-[#E7E2D8]">
                  <div className="text-[11px] font-mono uppercase tracking-wider text-[#57534E] mb-2">
                    Accesos oficiales de esta línea
                  </div>
                  <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                    {selectedSubsidy.links.map((link) => (
                      <a
                        key={link.label}
                        href={link.url}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="flex items-center justify-between gap-2 px-3 py-2 bg-white border border-[#D6CEBE] hover:border-[#78350F] rounded-md text-xs text-[#1C1917] transition-colors group"
                      >
                        <div className="min-w-0">
                          <div className="font-medium truncate group-hover:text-[#78350F]">
                            {link.label}
                          </div>
                          <div className="font-mono text-[11px] text-[#78716C] truncate">
                            {link.domain}
                          </div>
                        </div>
                        <ExternalLink
                          className="w-3.5 h-3.5 text-[#78350F] shrink-0"
                          aria-hidden="true"
                        />
                      </a>
                    ))}
                  </div>
                </div>
              </div>

              {/* Official Spanish Portal & Legislation Directory */}
              <div className="pt-1 space-y-3">
                <div className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                  Directorio oficial de portales, normativa (BOE) y sede electrónica
                </div>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {SPANISH_OFFICIAL_DIRECTORY.map((group) => (
                    <div
                      key={group.category}
                      className="p-4 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg space-y-2.5"
                    >
                      <div className="font-mono text-[11px] uppercase tracking-wider text-[#78350F]">
                        {group.category}
                      </div>
                      <ul className="divide-y divide-[#EBE6DF]">
                        {group.items.map((item) => (
                          <li key={item.title} className="py-2 first:pt-0 last:pb-0">
                            <a
                              href={item.url}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="flex items-start justify-between gap-3 group"
                            >
                              <div className="min-w-0">
                                <div className="text-xs font-medium text-[#1C1917] group-hover:text-[#78350F] group-hover:underline">
                                  {item.title}
                                </div>
                                <div className="text-[11px] text-[#57534E] leading-snug mt-0.5">
                                  {item.note}
                                </div>
                              </div>
                              <div className="flex items-center gap-1 shrink-0 pt-0.5 text-[11px] font-mono text-[#78716C] group-hover:text-[#78350F]">
                                <span className="hidden sm:inline">{item.domain}</span>
                                <ExternalLink className="w-3.5 h-3.5" aria-hidden="true" />
                              </div>
                            </a>
                          </li>
                        ))}
                      </ul>
                    </div>
                  ))}
                </div>
              </div>

              {/* Interactive Pre-Submission Checklist */}
              <div className="pt-2 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-xs font-mono uppercase tracking-wider text-[#57534E]">
                    Lista de control previa al envío telemático (Estado, Diputación o Comarca)
                  </span>
                  <span className="font-mono tabular-nums text-xs font-medium text-[#14532D]">
                    {Object.values(state.filingChecks).filter(Boolean).length}/
                    {SPANISH_FILING_CHECKLIST.length} listos
                  </span>
                </div>
                <div className="grid grid-cols-1 gap-2">
                  {SPANISH_FILING_CHECKLIST.map((item) => {
                    const checked = Boolean(state.filingChecks[item.id]);
                    return (
                      <label
                        key={item.id}
                        className="flex items-start gap-3 p-3 bg-[#FBF9F5] border border-[#E7E2D8] rounded-lg cursor-pointer hover:bg-white transition-colors"
                      >
                        <input
                          type="checkbox"
                          checked={checked}
                          onChange={(e) =>
                            onUpdate({
                              filingChecks: {
                                ...state.filingChecks,
                                [item.id]: e.target.checked,
                              },
                            })
                          }
                          className="mt-0.5 accent-[#78350F] w-4 h-4 shrink-0"
                        />
                        <div className="text-xs leading-relaxed">
                          <span className="font-mono text-[#78350F] mr-1.5">{item.group} ·</span>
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
          )}
        </div>

        {/* Control & Summary Deck */}
        <div className="lg:col-span-4 p-6 lg:p-8 bg-[#FBF9F5] space-y-6">
          <div>
            <div className="text-xs font-mono uppercase tracking-wider text-[#57534E] mb-3">
              Resumen Presupuestario en Tiempo Real
            </div>
            <dl className="space-y-2.5 text-sm border-b border-[#E7E2D8] pb-4">
              <div className="flex justify-between">
                <dt className="text-[#57534E]">Coste laboral total (RR. HH.)</dt>
                <dd className="font-mono tabular-nums font-medium text-[#1C1917]">
                  {formatEuro(totalStaffCost)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">Materiales, servicios y ayudas</dt>
                <dd className="font-mono tabular-nums font-medium text-[#1C1917]">
                  {formatEuro(totalMaterialsCost)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">Evaluación y línea de base</dt>
                <dd className="font-mono tabular-nums font-medium text-[#1C1917]">
                  {formatEuro(evaluationCost)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">Sensibilización previa</dt>
                <dd className="font-mono tabular-nums font-medium text-[#0F766E]">
                  {formatEuro(awarenessBudget)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">Pilotos e I+D+i social</dt>
                <dd className="font-mono tabular-nums font-medium text-[#4C1D95]">
                  {formatEuro(totalInnovationCost)}
                </dd>
              </div>
              <div className="flex justify-between pt-2 border-t border-[#EBE6DF]">
                <dt className="font-medium text-[#1C1917]">Subtotal Gastos Directos</dt>
                <dd className="font-mono tabular-nums font-semibold text-[#1C1917]">
                  {formatEuro(directCosts)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">
                  Gastos indirectos ({state.indirectRatePct.toFixed(1)} %)
                </dt>
                <dd className="font-mono tabular-nums text-[#1C1917]">
                  {formatEuro(indirectCosts)}
                </dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-[#57534E]">
                  Imprevistos ({state.contingencyRatePct.toFixed(1)} %)
                </dt>
                <dd className="font-mono tabular-nums text-[#1C1917]">
                  {formatEuro(contingencyCosts)}
                </dd>
              </div>
            </dl>
            <div className="flex justify-between items-baseline pt-4">
              <span className="text-sm font-semibold text-[#1C1917]">Presupuesto Total</span>
              <span className="text-2xl font-serif font-semibold tabular-nums text-[#1C1917]">
                {formatEuro(grandTotalBudget)}
              </span>
            </div>
          </div>

          {/* Sliders for 10% / 5% rules */}
          <div className="pt-4 border-t border-[#E7E2D8] space-y-4">
            <div>
              <div className="flex items-center justify-between text-xs mb-1.5">
                <span className="font-medium text-[#1C1917]">
                  Gastos indirectos de gestión: {state.indirectRatePct.toFixed(1)} %
                </span>
                <span
                  className={`inline-flex items-center gap-1 font-mono ${
                    indirectOk ? 'text-[#14532D]' : 'text-[#9A3412]'
                  }`}
                >
                  {indirectOk ? (
                    <>
                      <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>DENTRO (≤10%)</span>
                    </>
                  ) : (
                    <>
                      <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>EXCEDE 10%</span>
                    </>
                  )}
                </span>
              </div>
              <input
                type="range"
                min={0}
                max={20}
                step={0.5}
                value={state.indirectRatePct}
                onChange={(e) => onUpdate({ indirectRatePct: Number(e.target.value) })}
                aria-label="Porcentaje de gastos indirectos"
                className="w-full accent-[#78350F]"
              />
            </div>

            <div>
              <div className="flex items-center justify-between text-xs mb-1.5">
                <span className="font-medium text-[#1C1917]">
                  Partida de imprevistos: {state.contingencyRatePct.toFixed(1)} %
                </span>
                <span
                  className={`inline-flex items-center gap-1 font-mono ${
                    contingencyOk ? 'text-[#14532D]' : 'text-[#9A3412]'
                  }`}
                >
                  {contingencyOk ? (
                    <>
                      <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>DENTRO (≤5%)</span>
                    </>
                  ) : (
                    <>
                      <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                      <span>EXCEDE 5%</span>
                    </>
                  )}
                </span>
              </div>
              <input
                type="range"
                min={0}
                max={12}
                step={0.5}
                value={state.contingencyRatePct}
                onChange={(e) => onUpdate({ contingencyRatePct: Number(e.target.value) })}
                aria-label="Porcentaje de imprevistos"
                className="w-full accent-[#78350F]"
              />
            </div>
          </div>

          {/* Export Spreadsheet Template */}
          <div className="pt-4 border-t border-[#E7E2D8] space-y-2.5">
            <button
              type="button"
              onClick={handleDownloadSpreadsheet}
              className="w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 text-xs font-medium text-white bg-[#78350F] hover:bg-[#5E280A] rounded-lg transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              <Download className="w-4 h-4" aria-hidden="true" />
              <span>Descargar plantilla CSV (Excel)</span>
            </button>
            <p className="text-[11px] text-[#57534E] leading-relaxed">
              Incluye ambas tablas editables: presupuesto por actividades y matriz de doble entrada
              por partidas y cofinanciadores.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
}
