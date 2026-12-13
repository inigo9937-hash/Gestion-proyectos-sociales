import { useState } from 'react';
import {
  FileSpreadsheet,
  Download,
  Plus,
  Trash2,
  CheckCircle2,
  AlertTriangle,
} from 'lucide-react';
import {
  ActivityLineItem,
  InnovationPilotItem,
  ProjectWorkspaceState,
  StaffMember,
} from '../types/project';
import {
  calcStaffTotalCost,
  computeWorkspaceMetrics,
  formatEuro,
} from '../utils/projectMetrics';
import { GOVERNANCE_CHECKLIST_ITEMS } from '../data/socialProjectData';

interface Props {
  state: ProjectWorkspaceState;
  onUpdate: (patch: Partial<ProjectWorkspaceState>) => void;
}

type SheetId = 'resumen' | 'actividades' | 'rrhh' | 'doble_entrada' | 'idi';

const SHEETS: { id: SheetId; label: string; tabCode: string }[] = [
  { id: 'resumen', label: '1. Resumen Ejecutivo', tabCode: 'RESUMEN' },
  { id: 'actividades', label: '2. Presupuesto Actividades', tabCode: 'ACTIVIDADES' },
  { id: 'rrhh', label: '3. Plantilla RR. HH.', tabCode: 'RRHH' },
  { id: 'doble_entrada', label: '4. Doble Entrada', tabCode: 'DOBLE_ENTRADA' },
  { id: 'idi', label: '5. I+D+i y Retorno', tabCode: 'IDI_RETORNO' },
];

const escapeXml = (str: string | number) =>
  String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');

const escapeCsv = (val: string | number) => `"${String(val).replace(/"/g, '""')}"`;

export function ExcelWorkbookSection({ state, onUpdate }: Props) {
  const [activeSheet, setActiveSheet] = useState<SheetId>('actividades');
  const [selectedCell, setSelectedCell] = useState<{ coord: string; formula: string }>({
    coord: 'F2',
    formula: '=D2*E2',
  });

  const metrics = computeWorkspaceMetrics(state);
  const fundingSum =
    state.fundingMix.publicGrantPct +
    state.fundingMix.ownContributionPct +
    state.fundingMix.privateFundraisingPct +
    state.fundingMix.beneficiaryValuedPct;

  const governanceScore = GOVERNANCE_CHECKLIST_ITEMS.filter(
    (item) => state.governanceChecklist[item.id]
  ).length;

  const matrixRows = [
    { key: 'rrhh', label: '1. Recursos humanos (salarios, SS, formación)', total: metrics.totalStaffCost },
    { key: 'mat', label: '2. Recursos materiales y servicios', total: metrics.nonAidMaterialsCost },
    { key: 'aid', label: '3. Ayudas directas y becas a participantes', total: metrics.directAidCost },
    { key: 'eval', label: '4. Seguimiento, evaluación y línea de base', total: metrics.evaluationCost },
    { key: 'sen', label: '5. Sensibilización previa y acogida voluntariado', total: metrics.awarenessBudget },
    { key: 'idi', label: '6. Pilotos e I+D+i social (activos)', total: metrics.totalInnovationCost },
    {
      key: 'ind',
      label: `7. Gastos indirectos (${state.indirectRatePct.toFixed(1)} %)`,
      total: metrics.indirectCosts,
    },
    {
      key: 'imp',
      label: `8. Imprevistos (${state.contingencyRatePct.toFixed(1)} %)`,
      total: metrics.contingencyCosts,
    },
  ];

  // Handlers for two-way live spreadsheet edits
  const updateActivity = (id: string, patch: Partial<ActivityLineItem>) => {
    onUpdate({
      activityItems: state.activityItems.map((item) =>
        item.id === id ? { ...item, ...patch } : item
      ),
    });
  };

  const addActivityRow = () => {
    const next: ActivityLineItem = {
      id: `act-${Date.now()}`,
      resultGroup: 'R2 · Atención directa e itinerarios',
      activity: 'Nueva actividad o taller operativo',
      unit: 'Horas técnicas',
      quantity: 10,
      unitCost: 25,
    };
    onUpdate({ activityItems: [...state.activityItems, next] });
    setSelectedCell({ coord: `B${state.activityItems.length + 2}`, formula: next.activity });
  };

  const removeActivityRow = (id: string) => {
    if (state.activityItems.length <= 1) return;
    onUpdate({ activityItems: state.activityItems.filter((a) => a.id !== id) });
  };

  const updateStaffRow = (id: string, patch: Partial<StaffMember>) => {
    onUpdate({
      staff: state.staff.map((m) => (m.id === id ? { ...m, ...patch } : m)),
    });
  };

  const addStaffRow = () => {
    const next: StaffMember = {
      id: `st-${Date.now()}`,
      role: 'Nuevo perfil técnico / apoyo',
      contractType: 'Convenio Intervención Social',
      hoursPerWeek: 20,
      grossMonthlySalary: 1400,
      employerSocialSecurityPct: 31.5,
      months: 12,
    };
    onUpdate({ staff: [...state.staff, next] });
  };

  const removeStaffRow = (id: string) => {
    if (state.staff.length <= 1) return;
    onUpdate({ staff: state.staff.filter((s) => s.id !== id) });
  };

  const updatePilotRow = (id: string, patch: Partial<InnovationPilotItem>) => {
    onUpdate({
      innovationPilots: state.innovationPilots.map((p) => (p.id === id ? { ...p, ...patch } : p)),
    });
  };

  const addPilotRow = () => {
    const next: InnovationPilotItem = {
      id: `pil-${Date.now()}`,
      title: 'Nuevo experimento piloto I+D+i',
      focus: 'Mejora metodológica o digital',
      validationMetric: 'Indicador comparativo frente a base',
      pilotCost: 600,
      status: 'En diseño',
    };
    onUpdate({ innovationPilots: [...state.innovationPilots, next] });
  };

  const removePilotRow = (id: string) => {
    if (state.innovationPilots.length <= 1) return;
    onUpdate({ innovationPilots: state.innovationPilots.filter((p) => p.id !== id) });
  };

  const updateFundingMix = (key: keyof ProjectWorkspaceState['fundingMix'], val: number) => {
    onUpdate({
      fundingMix: {
        ...state.fundingMix,
        [key]: Math.max(0, Math.min(100, val)),
      },
    });
  };

  // Multi-sheet Microsoft Excel XML (.xls) workbook export with live formulas
  const handleDownloadExcelWorkbook = () => {
    const ownR = state.fundingMix.ownContributionPct / 100;
    const benR = state.fundingMix.beneficiaryValuedPct / 100;
    const actR = state.fundingMix.privateFundraisingPct / 100;
    const pubR = state.fundingMix.publicGrantPct / 100;

    const makeCell = (val: string | number, type: 'String' | 'Number', styleId = 'Default', formula?: string) => {
      const fAttr = formula ? ` ss:Formula="${escapeXml(formula)}"` : '';
      return `<Cell ss:StyleID="${styleId}"${fAttr}><Data ss:Type="${type}">${escapeXml(val)}</Data></Cell>`;
    };

    const makeRow = (cells: string[]) => `<Row>${cells.join('')}</Row>`;

    const sheetResumen = `
      <Worksheet ss:Name="1_Resumen_Ejecutivo">
        <Table>
          <Column ss:Width="170"/><Column ss:Width="260"/><Column ss:Width="140"/>
          ${makeRow([
            makeCell('Bloque del Manual', 'String', 'Header'),
            makeCell('Indicador o Partida Viva', 'String', 'Header'),
            makeCell('Valor Actual', 'String', 'Header'),
          ])}
          ${makeRow([makeCell('Proyecto', 'String'), makeCell('Denominación del taller', 'String'), makeCell(state.projectName, 'String')])}
          ${makeRow([makeCell('00. Sensibilización y Voluntariado', 'String'), makeCell('Voluntariado previsto (personas / horas)', 'String'), makeCell(`${metrics.totalVolunteersCount} pers. / ${metrics.totalPlannedVolunteerHours} h`, 'String')])}
          ${makeRow([makeCell('00. Sensibilización y Voluntariado', 'String'), makeCell('Presupuesto sensibilización previa (EUR)', 'String'), makeCell(Math.round(metrics.awarenessBudget), 'Number')])}
          ${makeRow([makeCell('01. Intervención', 'String'), makeCell('Criterios SMART validados (sobre 5)', 'String'), makeCell(metrics.smartValidCount, 'Number')])}
          ${makeRow([makeCell('02. Finanzas y RR. HH.', 'String'), makeCell('Coste laboral anual equipo (EUR)', 'String'), makeCell(Math.round(metrics.totalStaffCost), 'Number')])}
          ${makeRow([makeCell('02. Finanzas y RR. HH.', 'String'), makeCell('Materiales, servicios y ayudas (EUR)', 'String'), makeCell(Math.round(metrics.totalMaterialsCost), 'Number')])}
          ${makeRow([makeCell('02. Finanzas y RR. HH.', 'String'), makeCell('Evaluación y línea de base (EUR)', 'String'), makeCell(Math.round(metrics.evaluationCost), 'Number')])}
          ${makeRow([makeCell('05. I+D+i Social', 'String'), makeCell('Inversión en pilotos activos (EUR)', 'String'), makeCell(Math.round(metrics.totalInnovationCost), 'Number')])}
          ${makeRow([makeCell('02. Finanzas y RR. HH.', 'String'), makeCell('Presupuesto Total Consolidado (EUR)', 'String', 'Total'), makeCell(Math.round(metrics.grandTotalBudget), 'Number', 'Total')])}
          ${makeRow([makeCell('03. Marketing y Fundraising', 'String'), makeCell('Retorno neto estimado campaña (EUR)', 'String'), makeCell(Math.round(metrics.netFundraising), 'Number')])}
          ${makeRow([makeCell('04. Dirección y Gobernanza', 'String'), makeCell('Controles de gobernanza activos', 'String'), makeCell(`${governanceScore}/${GOVERNANCE_CHECKLIST_ITEMS.length}`, 'String')])}
        </Table>
      </Worksheet>`;

    const actCount = state.activityItems.length;
    const sheetActividades = `
      <Worksheet ss:Name="2_Presupuesto_Actividades">
        <Table>
          <Column ss:Width="190"/><Column ss:Width="240"/><Column ss:Width="110"/><Column ss:Width="80"/><Column ss:Width="95"/><Column ss:Width="105"/>
          ${makeRow([
            makeCell('Resultado', 'String', 'Header'),
            makeCell('Actividad / Tarea', 'String', 'Header'),
            makeCell('Unidad', 'String', 'Header'),
            makeCell('Cantidad', 'String', 'Header'),
            makeCell('Coste Unitario (EUR)', 'String', 'Header'),
            makeCell('Coste Total (EUR)', 'String', 'Header'),
          ])}
          ${state.activityItems
            .map((item) =>
              makeRow([
                makeCell(item.resultGroup, 'String'),
                makeCell(item.activity, 'String'),
                makeCell(item.unit, 'String'),
                makeCell(item.quantity, 'Number'),
                makeCell(item.unitCost, 'Number'),
                makeCell(item.quantity * item.unitCost, 'Number', 'Default', '=RC[-2]*RC[-1]'),
              ])
            )
            .join('')}
          ${makeRow([
            makeCell('TOTAL ACTIVIDADES', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell(metrics.totalActivitiesCost, 'Number', 'Total', `=SUM(R[-${actCount}]C:R[-1]C)`),
          ])}
        </Table>
      </Worksheet>`;

    const staffCount = state.staff.length;
    const sheetRRHH = `
      <Worksheet ss:Name="3_Plantilla_RRHH">
        <Table>
          <Column ss:Width="220"/><Column ss:Width="170"/><Column ss:Width="70"/><Column ss:Width="90"/><Column ss:Width="80"/><Column ss:Width="70"/><Column ss:Width="110"/>
          ${makeRow([
            makeCell('Puesto / Perfil', 'String', 'Header'),
            makeCell('Convenio', 'String', 'Header'),
            makeCell('H/sem', 'String', 'Header'),
            makeCell('Bruto/mes', 'String', 'Header'),
            makeCell('SS (%)', 'String', 'Header'),
            makeCell('Meses', 'String', 'Header'),
            makeCell('Coste Anual (EUR)', 'String', 'Header'),
          ])}
          ${state.staff
            .map((m) =>
              makeRow([
                makeCell(m.role, 'String'),
                makeCell(m.contractType, 'String'),
                makeCell(m.hoursPerWeek, 'Number'),
                makeCell(m.grossMonthlySalary, 'Number'),
                makeCell(m.employerSocialSecurityPct, 'Number'),
                makeCell(m.months, 'Number'),
                makeCell(
                  Math.round(calcStaffTotalCost(m)),
                  'Number',
                  'Default',
                  '=RC[-3]*(1+RC[-2]/100)*RC[-1]'
                ),
              ])
            )
            .join('')}
          ${makeRow([
            makeCell('TOTAL COSTES LABORALES', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell(Math.round(metrics.totalStaffCost), 'Number', 'Total', `=SUM(R[-${staffCount}]C:R[-1]C)`),
          ])}
        </Table>
      </Worksheet>`;

    const sheetDobleEntrada = `
      <Worksheet ss:Name="4_Doble_Entrada">
        <Table>
          <Column ss:Width="250"/><Column ss:Width="95"/><Column ss:Width="95"/><Column ss:Width="95"/><Column ss:Width="95"/><Column ss:Width="105"/>
          ${makeRow([
            makeCell('Partida de Gasto', 'String', 'Header'),
            makeCell(`Propia (${state.fundingMix.ownContributionPct}%)`, 'String', 'Header'),
            makeCell(`Benefic. (${state.fundingMix.beneficiaryValuedPct}%)`, 'String', 'Header'),
            makeCell(`Activid. (${state.fundingMix.privateFundraisingPct}%)`, 'String', 'Header'),
            makeCell(`Externa (${state.fundingMix.publicGrantPct}%)`, 'String', 'Header'),
            makeCell('Total Partida (EUR)', 'String', 'Header'),
          ])}
          ${matrixRows
            .map((row) =>
              makeRow([
                makeCell(row.label, 'String'),
                makeCell(Math.round(row.total * ownR), 'Number'),
                makeCell(Math.round(row.total * benR), 'Number'),
                makeCell(Math.round(row.total * actR), 'Number'),
                makeCell(Math.round(row.total * pubR), 'Number'),
                makeCell(Math.round(row.total), 'Number', 'Default', '=SUM(RC[-4]:RC[-1])'),
              ])
            )
            .join('')}
          ${makeRow([
            makeCell('TOTAL GENERAL PROYECTO', 'String', 'Total'),
            makeCell(Math.round(metrics.grandTotalBudget * ownR), 'Number', 'Total', `=SUM(R[-${matrixRows.length}]C:R[-1]C)`),
            makeCell(Math.round(metrics.grandTotalBudget * benR), 'Number', 'Total', `=SUM(R[-${matrixRows.length}]C:R[-1]C)`),
            makeCell(Math.round(metrics.grandTotalBudget * actR), 'Number', 'Total', `=SUM(R[-${matrixRows.length}]C:R[-1]C)`),
            makeCell(Math.round(metrics.grandTotalBudget * pubR), 'Number', 'Total', `=SUM(R[-${matrixRows.length}]C:R[-1]C)`),
            makeCell(Math.round(metrics.grandTotalBudget), 'Number', 'Total', `=SUM(R[-${matrixRows.length}]C:R[-1]C)`),
          ])}
        </Table>
      </Worksheet>`;

    const sheetIdi = `
      <Worksheet ss:Name="5_IDi_y_Retorno">
        <Table>
          <Column ss:Width="230"/><Column ss:Width="170"/><Column ss:Width="220"/><Column ss:Width="100"/><Column ss:Width="105"/>
          ${makeRow([
            makeCell('Piloto / Experimento I+D+i', 'String', 'Header'),
            makeCell('Foco de mejora', 'String', 'Header'),
            makeCell('Métrica de validación', 'String', 'Header'),
            makeCell('Estado', 'String', 'Header'),
            makeCell('Coste Piloto (EUR)', 'String', 'Header'),
          ])}
          ${state.innovationPilots
            .map((p) =>
              makeRow([
                makeCell(p.title, 'String'),
                makeCell(p.focus, 'String'),
                makeCell(p.validationMetric, 'String'),
                makeCell(p.status, 'String'),
                makeCell(p.pilotCost, 'Number'),
              ])
            )
            .join('')}
          ${makeRow([
            makeCell('TOTAL PILOTOS ACTIVOS (sin descartados)', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell('', 'String', 'Total'),
            makeCell(Math.round(metrics.totalInnovationCost), 'Number', 'Total'),
          ])}
        </Table>
      </Worksheet>`;

    const workbookXml = `<?xml version="1.0" encoding="UTF-8"?>
<?mso-application progid="Excel.Sheet"?>
<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet"
 xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">
  <Styles>
    <Style ss:ID="Default"><Font ss:FontName="Calibri" ss:Size="10"/></Style>
    <Style ss:ID="Header"><Font ss:FontName="Calibri" ss:Size="10" ss:Bold="1" ss:Color="#FFFFFF"/><Interior ss:Color="#1C1917" ss:Pattern="Solid"/></Style>
    <Style ss:ID="Total"><Font ss:FontName="Calibri" ss:Size="10" ss:Bold="1"/><Interior ss:Color="#F2EFE9" ss:Pattern="Solid"/></Style>
  </Styles>
  ${sheetResumen}
  ${sheetActividades}
  ${sheetRRHH}
  ${sheetDobleEntrada}
  ${sheetIdi}
</Workbook>`;

    const blob = new Blob([workbookXml], { type: 'application/vnd.ms-excel;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = 'atlas_social_libro_integral.xls';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  const handleDownloadActiveCsv = () => {
    let rows: string[] = [];
    if (activeSheet === 'actividades') {
      rows = [
        'Resultado;Actividad;Unidad;Cantidad;Coste Unitario (EUR);Total (EUR)',
        ...state.activityItems.map(
          (i) =>
            `${escapeCsv(i.resultGroup)};${escapeCsv(i.activity)};${escapeCsv(i.unit)};${i.quantity};${i.unitCost};${i.quantity * i.unitCost}`
        ),
        `TOTAL;;;;;${metrics.totalActivitiesCost}`,
      ];
    } else if (activeSheet === 'rrhh') {
      rows = [
        'Puesto;Convenio;Horas/sem;Bruto/mes;SS (%);Meses;Coste Anual (EUR)',
        ...state.staff.map(
          (m) =>
            `${escapeCsv(m.role)};${escapeCsv(m.contractType)};${m.hoursPerWeek};${m.grossMonthlySalary};${m.employerSocialSecurityPct};${m.months};${Math.round(calcStaffTotalCost(m))}`
        ),
        `TOTAL;;;;;;${Math.round(metrics.totalStaffCost)}`,
      ];
    } else if (activeSheet === 'doble_entrada') {
      const ownR = state.fundingMix.ownContributionPct / 100;
      const benR = state.fundingMix.beneficiaryValuedPct / 100;
      const actR = state.fundingMix.privateFundraisingPct / 100;
      const pubR = state.fundingMix.publicGrantPct / 100;
      rows = [
        'Partida;Propia (EUR);Beneficiarios (EUR);Actividades (EUR);Externa (EUR);Total (EUR)',
        ...matrixRows.map(
          (r) =>
            `${escapeCsv(r.label)};${Math.round(r.total * ownR)};${Math.round(r.total * benR)};${Math.round(r.total * actR)};${Math.round(r.total * pubR)};${Math.round(r.total)}`
        ),
      ];
    } else if (activeSheet === 'idi') {
      rows = [
        'Piloto;Foco;Metrica;Estado;Coste (EUR)',
        ...state.innovationPilots.map(
          (p) =>
            `${escapeCsv(p.title)};${escapeCsv(p.focus)};${escapeCsv(p.validationMetric)};${escapeCsv(p.status)};${p.pilotCost}`
        ),
      ];
    } else {
      rows = [
        'Bloque;Concepto;Valor',
        `Proyecto;Denominacion;${escapeCsv(state.projectName)}`,
        `00. Sensibilizacion;Voluntariado y presupuesto previo;${metrics.totalVolunteersCount} pers. (${metrics.totalPlannedVolunteerHours} h) / ${Math.round(metrics.awarenessBudget)} EUR`,
        `01. Intervencion;SMART validos;${metrics.smartValidCount}/5`,
        `02. Finanzas;Presupuesto Total;${Math.round(metrics.grandTotalBudget)}`,
        `03. Marketing;Retorno neto fundraising;${Math.round(metrics.netFundraising)}`,
        `04. Direccion;Controles gobernanza;${governanceScore}/${GOVERNANCE_CHECKLIST_ITEMS.length}`,
        `05. I+D+i;Inversion pilotos activos;${Math.round(metrics.totalInnovationCost)}`,
      ];
    }

    const blob = new Blob(['\uFEFF' + rows.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `atlas_social_${activeSheet}.csv`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(url);
  };

  return (
    <section
      id="hoja-calculo"
      className="py-16 lg:py-20 border-t border-[#E7E2D8] bg-[#F7F4EE]/65 scroll-mt-20"
    >
      <div className="max-w-[1200px] mx-auto px-6 space-y-8">
        {/* Section Editorial Lead */}
        <div className="flex flex-col lg:flex-row lg:items-end justify-between gap-6">
          <div className="space-y-3 max-w-2xl">
            <div className="flex items-center gap-2 text-xs font-mono text-[#14532D]">
              <FileSpreadsheet className="w-4 h-4" aria-hidden="true" />
              <span className="font-semibold uppercase tracking-wider">
                Libro de Cálculo Sincronizado · 5 Hojas Enlazadas
              </span>
            </div>
            <h2 className="text-3xl lg:text-4xl font-serif font-medium text-[#1C1917] tracking-tight">
              Hoja de Excel en sintonía con el Atlas Social
            </h2>
            <p className="text-sm lg:text-base text-[#57534E] leading-relaxed">
              Edita cualquier celda de actividades, salarios, cofinanciación o pilotos I+D+i
              directamente en la rejilla: todos los totales y los seis bloques del manual se
              actualizan al instante en ambos sentidos.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2.5 shrink-0">
            <button
              type="button"
              onClick={handleDownloadExcelWorkbook}
              className="inline-flex items-center gap-2 px-4 py-2.5 text-xs font-medium text-white bg-[#14532D] hover:bg-[#0F3F22] rounded-lg transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              <Download className="w-4 h-4" aria-hidden="true" />
              <span>Descargar Libro Excel (.xls)</span>
            </button>
            <button
              type="button"
              onClick={handleDownloadActiveCsv}
              className="inline-flex items-center gap-2 px-4 py-2.5 text-xs font-medium text-[#1C1917] bg-white border border-[#D6CEBE] hover:bg-[#F2EFE9] rounded-lg transition-colors cursor-pointer whitespace-nowrap shrink-0"
            >
              <Download className="w-4 h-4" aria-hidden="true" />
              <span>Exportar hoja (.csv)</span>
            </button>
          </div>
        </div>

        {/* Spreadsheet Frame */}
        <div className="bg-white border border-[#D6CEBE] rounded-xl overflow-hidden shadow-xs">
          {/* Excel Sheet Tabs Header */}
          <div className="px-4 pt-3 bg-[#EBE6DF] border-b border-[#D6CEBE] flex items-center justify-between gap-4 overflow-x-auto">
            <div className="flex items-end gap-1">
              {SHEETS.map((sheet) => {
                const active = activeSheet === sheet.id;
                return (
                  <button
                    key={sheet.id}
                    type="button"
                    onClick={() => setActiveSheet(sheet.id)}
                    className={`px-3.5 py-2 text-xs font-medium rounded-t-md border-t border-x transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                      active
                        ? 'bg-white text-[#1C1917] border-[#D6CEBE] -mb-px pb-2.5 font-semibold'
                        : 'bg-[#E2DCD3] text-[#57534E] border-transparent hover:bg-[#EFEBE5]'
                    }`}
                  >
                    {sheet.label}
                  </button>
                );
              })}
            </div>

            <div className="hidden lg:flex items-center gap-3 pb-2 text-[11px] font-mono tabular-nums text-[#57534E] shrink-0">
              <span>Presupuesto Total:</span>
              <strong className="text-[#1C1917]">{formatEuro(metrics.grandTotalBudget)}</strong>
            </div>
          </div>

          {/* Excel Formula Bar (fx) */}
          <div className="px-4 py-2 bg-[#FBF9F5] border-b border-[#E7E2D8] flex items-center gap-3 text-xs">
            <span className="px-2 py-0.5 bg-white border border-[#D6CEBE] rounded-sm font-mono font-semibold text-[#1C1917] min-w-[3.2rem] text-center">
              {selectedCell.coord}
            </span>
            <span className="font-mono italic font-semibold text-[#14532D] select-none">fx</span>
            <div className="flex-1 px-3 py-1 bg-white border border-[#E7E2D8] rounded-sm font-mono text-[#292524] truncate">
              {selectedCell.formula}
            </div>
          </div>

          {/* Active Worksheet Canvas */}
          <div className="overflow-x-auto">
            {activeSheet === 'resumen' && (
              <table className="w-full border-collapse text-xs">
                <thead>
                  <tr className="bg-[#F2EFE9] border-b border-[#D6CEBE] font-mono text-[11px] text-[#57534E]">
                    <th className="w-10 py-2 px-2 border-r border-[#E7E2D8] text-center">#</th>
                    <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">A · Bloque</th>
                    <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">B · Magnitud del Proyecto</th>
                    <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">C · Fórmula / Origen</th>
                    <th className="py-2 px-3 text-right">D · Valor Editable / Vivo</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-[#E7E2D8]">
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">2</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#57534E]">General</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-medium">Nombre del proyecto social</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">Entrada directa</td>
                    <td className="py-1.5 px-2 text-right">
                      <input
                        type="text"
                        value={state.projectName}
                        onFocus={() => setSelectedCell({ coord: 'D2', formula: state.projectName })}
                        onChange={(e) => onUpdate({ projectName: e.target.value })}
                        className="w-full px-2 py-1 text-right bg-white border border-[#D6CEBE] rounded-xs font-medium"
                      />
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">3</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#14532D]">01. Intervención</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Criterios SMART cumplidos</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">=CONTAR.SI(SMART;VERDADERO)</td>
                    <td
                      onClick={() => setSelectedCell({ coord: 'D3', formula: '=CONTAR.SI(SMART;VERDADERO)' })}
                      className="py-2 px-3 text-right font-mono tabular-nums font-medium cursor-pointer"
                    >
                      {metrics.smartValidCount} / 5
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">4</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78350F]">02. Finanzas</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Coste laboral total (RR. HH.)</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">=SUMA(RRHH!G:G)</td>
                    <td
                      onClick={() => setSelectedCell({ coord: 'D4', formula: '=SUMA(RRHH!G2:G20)' })}
                      className="py-2 px-3 text-right font-mono tabular-nums font-medium cursor-pointer"
                    >
                      {formatEuro(metrics.totalStaffCost)}
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">5</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78350F]">02. Finanzas</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Coste evaluación y línea de base (€)</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">Entrada directa</td>
                    <td className="py-1.5 px-2 text-right">
                      <input
                        type="number"
                        min={0}
                        step={50}
                        value={state.evaluationCost}
                        onFocus={() => setSelectedCell({ coord: 'D5', formula: String(state.evaluationCost) })}
                        onChange={(e) => onUpdate({ evaluationCost: Math.max(0, Number(e.target.value) || 0) })}
                        className="w-28 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">6</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#0F766E]">00. Fase Previa</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Sensibilización previa y acogida voluntariado (€)</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">Entrada directa</td>
                    <td className="py-1.5 px-2 text-right">
                      <input
                        type="number"
                        min={0}
                        step={50}
                        value={state.awarenessBudget}
                        onFocus={() => setSelectedCell({ coord: 'D6', formula: String(state.awarenessBudget) })}
                        onChange={(e) => onUpdate({ awarenessBudget: Math.max(0, Number(e.target.value) || 0) })}
                        className="w-28 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">7</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#4C1D95]">05. I+D+i</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Pilotos I+D+i activos en presupuesto</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">=SUMAR.SI(IDI!D:D;"&lt;&gt;Descartado";IDI!E:E)</td>
                    <td
                      onClick={() => setSelectedCell({ coord: 'D6', formula: '=SUMAR.SI(IDI!D2:D20;"<>Descartado";IDI!E2:E20)' })}
                      className="py-2 px-3 text-right font-mono tabular-nums font-medium text-[#4C1D95] cursor-pointer"
                    >
                      {formatEuro(metrics.totalInnovationCost)}
                    </td>
                  </tr>
                  <tr className="hover:bg-[#FBF9F5]">
                    <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">7</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#9A3412]">03. Fundraising</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8]">Retorno neto estimado captación</td>
                    <td className="py-2 px-3 border-r border-[#E7E2D8] font-mono text-[#78716C]">=MAX(0;IngresosBrutos-InversionCampana)</td>
                    <td
                      onClick={() => setSelectedCell({ coord: 'D7', formula: '=MAX(0;IngresosBrutos-InversionCampana)' })}
                      className="py-2 px-3 text-right font-mono tabular-nums font-medium cursor-pointer"
                    >
                      {formatEuro(metrics.netFundraising)}
                    </td>
                  </tr>
                  <tr className="bg-[#F2EFE9] font-semibold">
                    <td className="py-2.5 px-2 border-r border-[#D6CEBE] text-center font-mono text-[#57534E]">8</td>
                    <td className="py-2.5 px-3 border-r border-[#D6CEBE]">TOTAL</td>
                    <td className="py-2.5 px-3 border-r border-[#D6CEBE]">Presupuesto Consolidado del Proyecto</td>
                    <td className="py-2.5 px-3 border-r border-[#D6CEBE] font-mono text-[#57534E]">=Directos*(1+Indirectos%+Imprevistos%)</td>
                    <td
                      onClick={() => setSelectedCell({ coord: 'D8', formula: '=DOBLE_ENTRADA!F9' })}
                      className="py-2.5 px-3 text-right font-mono tabular-nums text-sm text-[#1C1917] cursor-pointer"
                    >
                      {formatEuro(metrics.grandTotalBudget)}
                    </td>
                  </tr>
                </tbody>
              </table>
            )}

            {activeSheet === 'actividades' && (
              <div>
                <table className="w-full border-collapse text-xs">
                  <thead>
                    <tr className="bg-[#F2EFE9] border-b border-[#D6CEBE] font-mono text-[11px] text-[#57534E]">
                      <th className="w-10 py-2 px-2 border-r border-[#E7E2D8] text-center">#</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">A · Resultado</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">B · Actividad o Tarea</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">C · Unidad</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">D · Cantidad</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">E · Unitario (€)</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">F · Total (=D*E)</th>
                      <th className="w-10 py-2 px-2 text-center">·</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E7E2D8]">
                    {state.activityItems.map((item, idx) => {
                      const rowNum = idx + 2;
                      return (
                        <tr key={item.id} className="hover:bg-[#FBF9F5]">
                          <td className="py-1.5 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">
                            {rowNum}
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={item.resultGroup}
                              onFocus={() => setSelectedCell({ coord: `A${rowNum}`, formula: item.resultGroup })}
                              onChange={(e) => updateActivity(item.id, { resultGroup: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs font-mono text-[11px] text-[#78350F]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={item.activity}
                              onFocus={() => setSelectedCell({ coord: `B${rowNum}`, formula: item.activity })}
                              onChange={(e) => updateActivity(item.id, { activity: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs text-[#1C1917] font-medium"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={item.unit}
                              onFocus={() => setSelectedCell({ coord: `C${rowNum}`, formula: item.unit })}
                              onChange={(e) => updateActivity(item.id, { unit: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs text-[#57534E]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={0}
                              value={item.quantity}
                              onFocus={() => setSelectedCell({ coord: `D${rowNum}`, formula: String(item.quantity) })}
                              onChange={(e) =>
                                updateActivity(item.id, { quantity: Math.max(0, Number(e.target.value) || 0) })
                              }
                              className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] focus:border-[#14532D] rounded-xs"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={0}
                              value={item.unitCost}
                              onFocus={() => setSelectedCell({ coord: `E${rowNum}`, formula: String(item.unitCost) })}
                              onChange={(e) =>
                                updateActivity(item.id, { unitCost: Math.max(0, Number(e.target.value) || 0) })
                              }
                              className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] focus:border-[#14532D] rounded-xs"
                            />
                          </td>
                          <td
                            onClick={() => setSelectedCell({ coord: `F${rowNum}`, formula: `=D${rowNum}*E${rowNum}` })}
                            className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums font-semibold text-[#1C1917] bg-[#FBF9F5]/70 cursor-pointer"
                          >
                            {formatEuro(item.quantity * item.unitCost)}
                          </td>
                          <td className="py-1 px-2 text-center">
                            <button
                              type="button"
                              onClick={() => removeActivityRow(item.id)}
                              disabled={state.activityItems.length <= 1}
                              aria-label={`Eliminar fila ${rowNum}`}
                              className="p-1 text-[#78716C] hover:text-[#9A3412] disabled:opacity-30 cursor-pointer"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                    <tr className="bg-[#F2EFE9] font-semibold">
                      <td className="py-2.5 px-2 border-r border-[#D6CEBE] text-center font-mono text-[#57534E]">
                        {state.activityItems.length + 2}
                      </td>
                      <td colSpan={5} className="py-2.5 px-3 border-r border-[#D6CEBE] text-[#1C1917]">
                        TOTAL PRESUPUESTO POR ACTIVIDADES (Eficiencia por resultado)
                      </td>
                      <td
                        onClick={() =>
                          setSelectedCell({
                            coord: `F${state.activityItems.length + 2}`,
                            formula: `=SUMA(F2:F${state.activityItems.length + 1})`,
                          })
                        }
                        className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums text-sm text-[#1C1917] cursor-pointer"
                      >
                        {formatEuro(metrics.totalActivitiesCost)}
                      </td>
                      <td />
                    </tr>
                  </tbody>
                </table>
                <div className="px-4 py-2.5 bg-[#FBF9F5] border-t border-[#E7E2D8] flex items-center justify-between">
                  <button
                    type="button"
                    onClick={addActivityRow}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-[#14532D] bg-white border border-[#D6CEBE] hover:border-[#14532D] rounded-md cursor-pointer"
                  >
                    <Plus className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>Insertar fila de actividad</span>
                  </button>
                  <span className="text-[11px] text-[#57534E]">
                    Los cambios aquí se sincronizan con la pestaña «Por Actividades» de Finanzas y RR. HH.
                  </span>
                </div>
              </div>
            )}

            {activeSheet === 'rrhh' && (
              <div>
                <table className="w-full border-collapse text-xs">
                  <thead>
                    <tr className="bg-[#F2EFE9] border-b border-[#D6CEBE] font-mono text-[11px] text-[#57534E]">
                      <th className="w-10 py-2 px-2 border-r border-[#E7E2D8] text-center">#</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">A · Puesto / Rol</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">B · Convenio</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">C · H/sem</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">D · Bruto/mes</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">E · SS (%)</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">F · Meses</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">G · Anual (=D*(1+E%)*F)</th>
                      <th className="w-10 py-2 px-2 text-center">·</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E7E2D8]">
                    {state.staff.map((m, idx) => {
                      const rowNum = idx + 2;
                      return (
                        <tr key={m.id} className="hover:bg-[#FBF9F5]">
                          <td className="py-1.5 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">
                            {rowNum}
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={m.role}
                              onFocus={() => setSelectedCell({ coord: `A${rowNum}`, formula: m.role })}
                              onChange={(e) => updateStaffRow(m.id, { role: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs font-medium text-[#1C1917]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <select
                              value={m.contractType}
                              onFocus={() => setSelectedCell({ coord: `B${rowNum}`, formula: m.contractType })}
                              onChange={(e) =>
                                updateStaffRow(m.id, {
                                  contractType: e.target.value as StaffMember['contractType'],
                                })
                              }
                              className="w-full px-2 py-1 bg-white border border-[#E7E2D8] rounded-xs text-[11px]"
                            >
                              <option value="Convenio Intervención Social">Convenio Intervención Social</option>
                              <option value="Convenio Oficinas y Despachos">Convenio Oficinas y Despachos</option>
                              <option value="Autónomo / Colaboración">Autónomo / Colaboración</option>
                            </select>
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={1}
                              max={40}
                              step={0.5}
                              value={m.hoursPerWeek}
                              onFocus={() => setSelectedCell({ coord: `C${rowNum}`, formula: String(m.hoursPerWeek) })}
                              onChange={(e) =>
                                updateStaffRow(m.id, { hoursPerWeek: Math.max(1, Number(e.target.value) || 1) })
                              }
                              className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] rounded-xs"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={0}
                              step={50}
                              value={m.grossMonthlySalary}
                              onFocus={() =>
                                setSelectedCell({ coord: `D${rowNum}`, formula: String(m.grossMonthlySalary) })
                              }
                              onChange={(e) =>
                                updateStaffRow(m.id, {
                                  grossMonthlySalary: Math.max(0, Number(e.target.value) || 0),
                                })
                              }
                              className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] rounded-xs"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={0}
                              max={60}
                              step={0.5}
                              value={m.employerSocialSecurityPct}
                              onFocus={() =>
                                setSelectedCell({ coord: `E${rowNum}`, formula: String(m.employerSocialSecurityPct) })
                              }
                              onChange={(e) =>
                                updateStaffRow(m.id, {
                                  employerSocialSecurityPct: Math.max(0, Number(e.target.value) || 0),
                                })
                              }
                              className="w-16 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] rounded-xs"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={1}
                              max={24}
                              value={m.months}
                              onFocus={() => setSelectedCell({ coord: `F${rowNum}`, formula: String(m.months) })}
                              onChange={(e) =>
                                updateStaffRow(m.id, { months: Math.max(1, Number(e.target.value) || 1) })
                              }
                              className="w-14 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] rounded-xs"
                            />
                          </td>
                          <td
                            onClick={() =>
                              setSelectedCell({
                                coord: `G${rowNum}`,
                                formula: `=D${rowNum}*(1+E${rowNum}/100)*F${rowNum}`,
                              })
                            }
                            className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums font-semibold bg-[#FBF9F5]/70 cursor-pointer"
                          >
                            {formatEuro(calcStaffTotalCost(m))}
                          </td>
                          <td className="py-1 px-2 text-center">
                            <button
                              type="button"
                              onClick={() => removeStaffRow(m.id)}
                              disabled={state.staff.length <= 1}
                              aria-label={`Eliminar perfil ${rowNum}`}
                              className="p-1 text-[#78716C] hover:text-[#9A3412] disabled:opacity-30 cursor-pointer"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                    <tr className="bg-[#F2EFE9] font-semibold">
                      <td className="py-2.5 px-2 border-r border-[#D6CEBE] text-center font-mono text-[#57534E]">
                        {state.staff.length + 2}
                      </td>
                      <td colSpan={6} className="py-2.5 px-3 border-r border-[#D6CEBE]">
                        TOTAL COSTES LABORALES DE PLANTILLA (Con Seguridad Social patronal)
                      </td>
                      <td
                        onClick={() =>
                          setSelectedCell({
                            coord: `G${state.staff.length + 2}`,
                            formula: `=SUMA(G2:G${state.staff.length + 1})`,
                          })
                        }
                        className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums text-sm cursor-pointer"
                      >
                        {formatEuro(metrics.totalStaffCost)}
                      </td>
                      <td />
                    </tr>
                  </tbody>
                </table>
                <div className="px-4 py-2.5 bg-[#FBF9F5] border-t border-[#E7E2D8] flex flex-wrap items-center justify-between gap-3">
                  <button
                    type="button"
                    onClick={addStaffRow}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-[#14532D] bg-white border border-[#D6CEBE] hover:border-[#14532D] rounded-md cursor-pointer"
                  >
                    <Plus className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>Insertar puesto en plantilla</span>
                  </button>
                  <div className="flex items-center gap-2 text-xs">
                    <span className="text-[#57534E]">Horas anuales voluntariado complementario:</span>
                    <input
                      type="number"
                      min={0}
                      step={20}
                      value={state.volunteerHoursTotal}
                      onChange={(e) =>
                        onUpdate({ volunteerHoursTotal: Math.max(0, Number(e.target.value) || 0) })
                      }
                      className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                    />
                  </div>
                </div>
              </div>
            )}

            {activeSheet === 'doble_entrada' && (
              <div className="space-y-0">
                <div className="px-4 py-3 bg-[#FBF9F5] border-b border-[#E7E2D8] flex flex-wrap items-center justify-between gap-4 text-xs">
                  <div className="flex flex-wrap items-center gap-4">
                    <label className="flex items-center gap-1.5">
                      <span className="text-[#57534E]">Propia %:</span>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        value={state.fundingMix.ownContributionPct}
                        onChange={(e) => updateFundingMix('ownContributionPct', Number(e.target.value) || 0)}
                        className="w-14 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </label>
                    <label className="flex items-center gap-1.5">
                      <span className="text-[#57534E]">Benefic. %:</span>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        value={state.fundingMix.beneficiaryValuedPct}
                        onChange={(e) => updateFundingMix('beneficiaryValuedPct', Number(e.target.value) || 0)}
                        className="w-14 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </label>
                    <label className="flex items-center gap-1.5">
                      <span className="text-[#57534E]">Activid. %:</span>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        value={state.fundingMix.privateFundraisingPct}
                        onChange={(e) => updateFundingMix('privateFundraisingPct', Number(e.target.value) || 0)}
                        className="w-14 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </label>
                    <label className="flex items-center gap-1.5">
                      <span className="text-[#57534E]">Externa %:</span>
                      <input
                        type="number"
                        min={0}
                        max={100}
                        value={state.fundingMix.publicGrantPct}
                        onChange={(e) => updateFundingMix('publicGrantPct', Number(e.target.value) || 0)}
                        className="w-14 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#D6CEBE] rounded-xs"
                      />
                    </label>
                  </div>

                  <span
                    className={`inline-flex items-center gap-1.5 font-mono font-medium ${
                      fundingSum === 100 ? 'text-[#14532D]' : 'text-[#9A3412]'
                    }`}
                  >
                    {fundingSum === 100 ? (
                      <>
                        <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>Cuadre: 100 %</span>
                      </>
                    ) : (
                      <>
                        <AlertTriangle className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>Suma actual: {fundingSum} %</span>
                      </>
                    )}
                  </span>
                </div>

                <table className="w-full border-collapse text-xs">
                  <thead>
                    <tr className="bg-[#F2EFE9] border-b border-[#D6CEBE] font-mono text-[11px] text-[#57534E]">
                      <th className="w-10 py-2 px-2 border-r border-[#E7E2D8] text-center">#</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">A · Partida de Gasto</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">B · Propia</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">C · Benefic.</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">D · Activid.</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">E · Externa</th>
                      <th className="py-2 px-3 text-right">F · Total (=SUMA(B:E))</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E7E2D8]">
                    {matrixRows.map((row, idx) => {
                      const rowNum = idx + 2;
                      return (
                        <tr key={row.key} className="hover:bg-[#FBF9F5]">
                          <td className="py-2 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">
                            {rowNum}
                          </td>
                          <td className="py-2 px-3 border-r border-[#E7E2D8] font-medium text-[#1C1917]">
                            {row.label}
                          </td>
                          <td className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums text-[#57534E]">
                            {formatEuro((row.total * state.fundingMix.ownContributionPct) / 100)}
                          </td>
                          <td className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums text-[#57534E]">
                            {formatEuro((row.total * state.fundingMix.beneficiaryValuedPct) / 100)}
                          </td>
                          <td className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums text-[#57534E]">
                            {formatEuro((row.total * state.fundingMix.privateFundraisingPct) / 100)}
                          </td>
                          <td className="py-2 px-3 border-r border-[#E7E2D8] text-right font-mono tabular-nums text-[#1E3A8A]">
                            {formatEuro((row.total * state.fundingMix.publicGrantPct) / 100)}
                          </td>
                          <td
                            onClick={() =>
                              setSelectedCell({
                                coord: `F${rowNum}`,
                                formula: `=SUMA(B${rowNum}:E${rowNum})`,
                              })
                            }
                            className="py-2 px-3 text-right font-mono tabular-nums font-semibold bg-[#FBF9F5]/70 cursor-pointer"
                          >
                            {formatEuro(row.total)}
                          </td>
                        </tr>
                      );
                    })}
                    <tr className="bg-[#F2EFE9] font-semibold">
                      <td className="py-2.5 px-2 border-r border-[#D6CEBE] text-center font-mono text-[#57534E]">
                        {matrixRows.length + 2}
                      </td>
                      <td className="py-2.5 px-3 border-r border-[#D6CEBE]">TOTAL GENERAL PRESUPUESTO</td>
                      <td className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums">
                        {formatEuro((metrics.grandTotalBudget * state.fundingMix.ownContributionPct) / 100)}
                      </td>
                      <td className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums">
                        {formatEuro((metrics.grandTotalBudget * state.fundingMix.beneficiaryValuedPct) / 100)}
                      </td>
                      <td className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums">
                        {formatEuro((metrics.grandTotalBudget * state.fundingMix.privateFundraisingPct) / 100)}
                      </td>
                      <td className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums text-[#1E3A8A]">
                        {formatEuro((metrics.grandTotalBudget * state.fundingMix.publicGrantPct) / 100)}
                      </td>
                      <td
                        onClick={() =>
                          setSelectedCell({
                            coord: `F${matrixRows.length + 2}`,
                            formula: `=SUMA(F2:F${matrixRows.length + 1})`,
                          })
                        }
                        className="py-2.5 px-3 text-right font-mono tabular-nums text-sm cursor-pointer"
                      >
                        {formatEuro(metrics.grandTotalBudget)}
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
            )}

            {activeSheet === 'idi' && (
              <div>
                <table className="w-full border-collapse text-xs">
                  <thead>
                    <tr className="bg-[#F2EFE9] border-b border-[#D6CEBE] font-mono text-[11px] text-[#57534E]">
                      <th className="w-10 py-2 px-2 border-r border-[#E7E2D8] text-center">#</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">A · Piloto I+D+i</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">B · Foco</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">C · Métrica de validación</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-left">D · Estado</th>
                      <th className="py-2 px-3 border-r border-[#E7E2D8] text-right">E · Coste (€)</th>
                      <th className="w-10 py-2 px-2 text-center">·</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-[#E7E2D8]">
                    {state.innovationPilots.map((pilot, idx) => {
                      const rowNum = idx + 2;
                      return (
                        <tr key={pilot.id} className="hover:bg-[#FBF9F5]">
                          <td className="py-1.5 px-2 bg-[#F7F4EE] border-r border-[#E7E2D8] text-center font-mono text-[#78716C]">
                            {rowNum}
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={pilot.title}
                              onFocus={() => setSelectedCell({ coord: `A${rowNum}`, formula: pilot.title })}
                              onChange={(e) => updatePilotRow(pilot.id, { title: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs font-medium text-[#1C1917]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={pilot.focus}
                              onFocus={() => setSelectedCell({ coord: `B${rowNum}`, formula: pilot.focus })}
                              onChange={(e) => updatePilotRow(pilot.id, { focus: e.target.value })}
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs text-[#57534E]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <input
                              type="text"
                              value={pilot.validationMetric}
                              onFocus={() =>
                                setSelectedCell({ coord: `C${rowNum}`, formula: pilot.validationMetric })
                              }
                              onChange={(e) =>
                                updatePilotRow(pilot.id, { validationMetric: e.target.value })
                              }
                              className="w-full px-2 py-1 bg-transparent focus:bg-white border border-transparent focus:border-[#D6CEBE] rounded-xs text-[#57534E]"
                            />
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8]">
                            <select
                              value={pilot.status}
                              onFocus={() => setSelectedCell({ coord: `D${rowNum}`, formula: pilot.status })}
                              onChange={(e) =>
                                updatePilotRow(pilot.id, {
                                  status: e.target.value as InnovationPilotItem['status'],
                                })
                              }
                              className="w-full px-2 py-1 bg-white border border-[#E7E2D8] rounded-xs"
                            >
                              <option value="En diseño">En diseño</option>
                              <option value="En piloto">En piloto</option>
                              <option value="Validado">Validado</option>
                              <option value="Descartado">Descartado</option>
                            </select>
                          </td>
                          <td className="py-1 px-2 border-r border-[#E7E2D8] text-right">
                            <input
                              type="number"
                              min={0}
                              step={50}
                              value={pilot.pilotCost}
                              onFocus={() => setSelectedCell({ coord: `E${rowNum}`, formula: String(pilot.pilotCost) })}
                              onChange={(e) =>
                                updatePilotRow(pilot.id, {
                                  pilotCost: Math.max(0, Number(e.target.value) || 0),
                                })
                              }
                              className="w-20 px-2 py-1 text-right font-mono tabular-nums bg-white border border-[#E7E2D8] rounded-xs"
                            />
                          </td>
                          <td className="py-1 px-2 text-center">
                            <button
                              type="button"
                              onClick={() => removePilotRow(pilot.id)}
                              disabled={state.innovationPilots.length <= 1}
                              aria-label={`Eliminar piloto ${rowNum}`}
                              className="p-1 text-[#78716C] hover:text-[#9A3412] disabled:opacity-30 cursor-pointer"
                            >
                              <Trash2 className="w-3.5 h-3.5" />
                            </button>
                          </td>
                        </tr>
                      );
                    })}
                    <tr className="bg-[#F2EFE9] font-semibold">
                      <td className="py-2.5 px-2 border-r border-[#D6CEBE] text-center font-mono text-[#57534E]">
                        {state.innovationPilots.length + 2}
                      </td>
                      <td colSpan={4} className="py-2.5 px-3 border-r border-[#D6CEBE]">
                        TOTAL INVERSIÓN I+D+i ACTIVA (excluye pilotos en estado Descartado)
                      </td>
                      <td
                        onClick={() =>
                          setSelectedCell({
                            coord: `E${state.innovationPilots.length + 2}`,
                            formula: `=SUMAR.SI(D2:D${state.innovationPilots.length + 1};"<>Descartado";E2:E${state.innovationPilots.length + 1})`,
                          })
                        }
                        className="py-2.5 px-3 border-r border-[#D6CEBE] text-right font-mono tabular-nums text-sm text-[#4C1D95] cursor-pointer"
                      >
                        {formatEuro(metrics.totalInnovationCost)}
                      </td>
                      <td />
                    </tr>
                  </tbody>
                </table>
                <div className="px-4 py-2.5 bg-[#FBF9F5] border-t border-[#E7E2D8] flex flex-wrap items-center justify-between gap-3">
                  <button
                    type="button"
                    onClick={addPilotRow}
                    className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-medium text-[#4C1D95] bg-white border border-[#D6CEBE] hover:border-[#4C1D95] rounded-md cursor-pointer"
                  >
                    <Plus className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>Insertar piloto I+D+i</span>
                  </button>
                  <span className="text-[11px] font-mono tabular-nums text-[#57534E]">
                    Fundraising Neto: {formatEuro(metrics.netFundraising)} · Madurez I+D+i: Nivel{' '}
                    {state.innovationReadiness}/5
                  </span>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </section>
  );
}
