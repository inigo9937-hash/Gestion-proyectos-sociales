package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

enum class AtlasPillarId(
    val order: String,
    val shortName: String,
    val title: String,
    val leadSummary: String,
    val isPrePhase: Boolean = false,
) {
    SENSIBILIZACION(
        order = "00",
        shortName = "Sensibilización y Voluntariado",
        title = "Fase previa: sensibilización comunitaria y base social voluntaria",
        leadSummary = "Antes de abrir inscripciones o ejecutar actividades, el proyecto construye legitimidad en el barrio, combate el estigma y forma un voluntariado complementario conforme a la Ley 45/2015.",
        isPrePhase = true,
    ),
    INTERVENCION(
        order = "01",
        shortName = "Intervención Técnica",
        title = "Árbol de problemas, Enfoque de Marco Lógico (EML), SMART y Ciclo de 4 Fases",
        leadSummary = "Transforma un déficit social real (nunca formulado como «falta de un servicio») en objetivos verificables CCT y una matriz de evaluación con triangulación.",
    ),
    RECURSOS(
        order = "02",
        shortName = "Recursos, Finanzas y Subvenciones",
        title = "Presupuesto por actividades, doble entrada, regla 10 % / 5 % y España",
        leadSummary = "Calcula el coste real del equipo, tenencia de recursos, cofinanciación por fuentes y requisitos jurídicos para concurrir a convocatorias públicas españolas.",
    ),
    MARKETING(
        order = "03",
        shortName = "Marketing y Fundraising",
        title = "Difusión dual, visibilidad en 3 criterios y captación sostenible",
        leadSummary = "Adapta cada mensaje al público destinatario o financiador y combina acciones de proximidad con base de socios recurrentes y alianzas RSC.",
    ),
    DIRECCION(
        order = "04",
        shortName = "Dirección y Gobernanza",
        title = "Niveles de decisión, control proactivo, actores y rendición de cuentas",
        leadSummary = "Alinea Patronato, Dirección Técnica y Coordinación operativa con la capacidad real de gestión, previniendo desviaciones y participación simbólica.",
    ),
    INNOVACION(
        order = "05",
        shortName = "I+D+i Social",
        title = "Hipótesis verificable, madurez Oslo (1–5) y cartera de pilotos",
        leadSummary = "Experimenta mejoras metodológicas, digitales o de alianzas de forma ética: los pilotos descartados dejan de sumar en presupuesto conservando el aprendizaje.",
    ),
}

data class AtlasKeyPoint(
    val heading: String,
    val detail: String,
)

data class AtlasModuleGuide(
    val id: String,
    val indexLabel: String,
    val title: String,
    val summary: String,
    val isExpandedDepth: Boolean,
    val keyPoints: List<AtlasKeyPoint>,
    val operationalTip: String,
)

data class AtlasExternalResource(
    val id: String,
    val pillarId: AtlasPillarId,
    val stage: String, // Elaboración, Desarrollo, Evaluación
    val organization: String,
    val title: String,
    val description: String,
    val domain: String,
    val url: String,
)

data class AtlasInternalKit(
    val id: String,
    val pillarId: AtlasPillarId,
    val stage: String,
    val formatLabel: String,
    val title: String,
    val description: String,
)

data class AtlasChecklistItem(
    val id: String,
    val area: String,
    val label: String,
)

data class VolunteerRolePlan(
    val id: String,
    val role: String,
    val volunteersCount: Int,
    val hoursPerVolunteerYear: Int,
    val initialTraining: String,
    val insured: Boolean,
)

data class AtlasStaffMember(
    val id: String,
    val role: String,
    val contractType: String,
    val hoursPerWeek: Int,
    val grossMonthlySalary: Double,
    val employerSocialSecurityPct: Double,
    val months: Int,
) {
    fun annualTotalCost(): Double {
        val ratio = (hoursPerWeek.coerceIn(1, 40) / 40.0)
        val monthlyEmployer = grossMonthlySalary * ratio * (1.0 + employerSocialSecurityPct / 100.0)
        return monthlyEmployer * months.coerceAtLeast(1)
    }
}

data class AtlasMaterialResource(
    val id: String,
    val name: String,
    val category: String, // Espacio, Equipamiento, Ayudas directas, Servicios
    val ownership: String, // Propio, Cedido, Alquilado, Adquirido
    val estimatedCost: Double,
)

data class AtlasActivityLineItem(
    val id: String,
    val resultGroup: String,
    val activity: String,
    val unit: String,
    val quantity: Int,
    val unitCost: Double,
) {
    val totalCost: Double get() = quantity * unitCost
}

data class AtlasFundingMix(
    val ownContributionPct: Int = 15,
    val beneficiaryValuedPct: Int = 5,
    val privateFundraisingPct: Int = 20,
    val publicGrantPct: Int = 60,
) {
    val totalPct: Int
        get() = ownContributionPct + beneficiaryValuedPct + privateFundraisingPct + publicGrantPct
}

data class AtlasPilotItem(
    val id: String,
    val title: String,
    val focus: String,
    val validationMetric: String,
    val pilotCost: Double,
    val status: String, // En diseño, En piloto, Validado, Descartado
)

data class AtlasCyclePhase(
    val step: String,
    val name: String,
    val focus: String,
    val deliverables: String,
)

data class AtlasSubsidyLink(
    val label: String,
    val url: String,
    val domain: String,
)

data class AtlasSubsidyLine(
    val id: String,
    val name: String,
    val organism: String,
    val scope: String,
    val requirements: String,
    val justification: String,
    val links: List<AtlasSubsidyLink>,
)

data class AtlasDirectoryGroup(
    val category: String,
    val items: List<AtlasDirectoryItem>,
)

data class AtlasDirectoryItem(
    val title: String,
    val note: String,
    val url: String,
    val domain: String,
)

data class AtlasMarketingChannel(
    val name: String,
    val audience: String,
    val contentFocus: String,
    val format: String,
    val impactNote: String,
)

data class AtlasVisibilityQuestion(
    val id: String,
    val label: String,
    val question: String,
)

data class AtlasGovernanceLevel(
    val name: String,
    val role: String,
    val scope: String,
)

data class AtlasGovernanceScenario(
    val id: String,
    val title: String,
    val primaryLevel: String,
    val trigger: String,
    val earlyCorrectiveAction: String,
    val qualityCheck: String,
    val accountabilityOutput: String,
)

data class AtlasStakeholderRow(
    val actor: String,
    val position: String,
    val strength: String,
    val purpose: String,
    val mechanism: String,
)

data class AtlasWorkspaceState(
    val projectId: String,
    val projectName: String,
    // 00 Sensibilización y Voluntariado
    val awarenessMessage: String = "",
    val awarenessTargets: List<String> = emptyList(),
    val awarenessSessionsCount: Int = 0,
    val awarenessBudget: Double = 0.0,
    val volunteerRoles: List<VolunteerRolePlan> = emptyList(),
    val volunteerComplianceChecks: Map<String, Boolean> = emptyMap(),
    // 01 Intervención Técnica
    val centralProblem: String = "",
    val serviceGapMistake: String = "",
    val causes: List<String> = emptyList(),
    val effects: List<String> = emptyList(),
    val physicalLocation: String = "",
    val territorialScope: String = "",
    val directBeneficiaries: String = "",
    val indirectBeneficiaries: String = "",
    val finObjective: String = "",
    val smartObjective: String = "",
    val components: List<String> = emptyList(),
    val activitiesSummary: List<String> = emptyList(),
    val cctQuantity: String = "",
    val cctQuality: String = "",
    val cctTime: String = "",
    val baselineNote: String = "",
    val verificationMethod: String = "",
    val smartChecks: Map<String, Boolean> = mapOf(
        "specific" to false,
        "measurable" to false,
        "achievable" to false,
        "relevant" to false,
        "timebound" to false,
    ),
    val evaluatorType: String = "mixta",
    // 02 Recursos, Finanzas y España
    val staff: List<AtlasStaffMember> = emptyList(),
    val volunteerHoursTotal: Int = 0,
    val materials: List<AtlasMaterialResource> = emptyList(),
    val evaluationCost: Double = 0.0,
    val activityItems: List<AtlasActivityLineItem> = emptyList(),
    val indirectRatePct: Double = 8.0,
    val contingencyRatePct: Double = 3.0,
    val fundingMix: AtlasFundingMix = AtlasFundingMix(),
    val filingChecks: Map<String, Boolean> = emptyMap(),
    // 03 Marketing y Fundraising
    val marketingChannels: List<String> = emptyList(),
    val visibilityChecks: Map<String, Boolean> = emptyMap(),
    val recurringDonorsTarget: Int = 0,
    val averageMonthlyGift: Double = 15.0,
    val corporateSponsorsCount: Int = 0,
    val corporateSponsorAvg: Double = 1500.0,
    val fundraisingBudget: Double = 0.0,
    // 04 Dirección y Gobernanza
    val governanceChecklist: Map<String, Boolean> = emptyMap(),
    // 05 I+D+i Social
    val innovationType: String = "Metodológica / Servicio",
    val innovationHypothesis: String = "",
    val innovationReadiness: Int = 1,
    val innovationPilots: List<AtlasPilotItem> = emptyList(),
    val innovationChecklist: Map<String, Boolean> = emptyMap(),
) {
    fun toJsonString(): String {
        val root = JSONObject()
        root.put("projectId", projectId)
        root.put("projectName", projectName)
        root.put("awarenessMessage", awarenessMessage)
        root.put("awarenessTargets", JSONArray(awarenessTargets))
        root.put("awarenessSessionsCount", awarenessSessionsCount)
        root.put("awarenessBudget", awarenessBudget)
        root.put("volunteerRoles", JSONArray().apply {
            volunteerRoles.forEach { r ->
                put(JSONObject().apply {
                    put("id", r.id)
                    put("role", r.role)
                    put("volunteersCount", r.volunteersCount)
                    put("hoursPerVolunteerYear", r.hoursPerVolunteerYear)
                    put("initialTraining", r.initialTraining)
                    put("insured", r.insured)
                })
            }
        })
        root.put("volunteerComplianceChecks", mapToJson(volunteerComplianceChecks))

        root.put("centralProblem", centralProblem)
        root.put("serviceGapMistake", serviceGapMistake)
        root.put("causes", JSONArray(causes))
        root.put("effects", JSONArray(effects))
        root.put("physicalLocation", physicalLocation)
        root.put("territorialScope", territorialScope)
        root.put("directBeneficiaries", directBeneficiaries)
        root.put("indirectBeneficiaries", indirectBeneficiaries)
        root.put("finObjective", finObjective)
        root.put("smartObjective", smartObjective)
        root.put("components", JSONArray(components))
        root.put("activitiesSummary", JSONArray(activitiesSummary))
        root.put("cctQuantity", cctQuantity)
        root.put("cctQuality", cctQuality)
        root.put("cctTime", cctTime)
        root.put("baselineNote", baselineNote)
        root.put("verificationMethod", verificationMethod)
        root.put("smartChecks", mapToJson(smartChecks))
        root.put("evaluatorType", evaluatorType)

        root.put("staff", JSONArray().apply {
            staff.forEach { s ->
                put(JSONObject().apply {
                    put("id", s.id)
                    put("role", s.role)
                    put("contractType", s.contractType)
                    put("hoursPerWeek", s.hoursPerWeek)
                    put("grossMonthlySalary", s.grossMonthlySalary)
                    put("employerSocialSecurityPct", s.employerSocialSecurityPct)
                    put("months", s.months)
                })
            }
        })
        root.put("volunteerHoursTotal", volunteerHoursTotal)
        root.put("materials", JSONArray().apply {
            materials.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("name", m.name)
                    put("category", m.category)
                    put("ownership", m.ownership)
                    put("estimatedCost", m.estimatedCost)
                })
            }
        })
        root.put("evaluationCost", evaluationCost)
        root.put("activityItems", JSONArray().apply {
            activityItems.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("resultGroup", a.resultGroup)
                    put("activity", a.activity)
                    put("unit", a.unit)
                    put("quantity", a.quantity)
                    put("unitCost", a.unitCost)
                })
            }
        })
        root.put("indirectRatePct", indirectRatePct)
        root.put("contingencyRatePct", contingencyRatePct)
        root.put("fundingMix", JSONObject().apply {
            put("ownContributionPct", fundingMix.ownContributionPct)
            put("beneficiaryValuedPct", fundingMix.beneficiaryValuedPct)
            put("privateFundraisingPct", fundingMix.privateFundraisingPct)
            put("publicGrantPct", fundingMix.publicGrantPct)
        })
        root.put("filingChecks", mapToJson(filingChecks))

        root.put("marketingChannels", JSONArray(marketingChannels))
        root.put("visibilityChecks", mapToJson(visibilityChecks))
        root.put("recurringDonorsTarget", recurringDonorsTarget)
        root.put("averageMonthlyGift", averageMonthlyGift)
        root.put("corporateSponsorsCount", corporateSponsorsCount)
        root.put("corporateSponsorAvg", corporateSponsorAvg)
        root.put("fundraisingBudget", fundraisingBudget)

        root.put("governanceChecklist", mapToJson(governanceChecklist))

        root.put("innovationType", innovationType)
        root.put("innovationHypothesis", innovationHypothesis)
        root.put("innovationReadiness", innovationReadiness)
        root.put("innovationPilots", JSONArray().apply {
            innovationPilots.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("focus", p.focus)
                    put("validationMetric", p.validationMetric)
                    put("pilotCost", p.pilotCost)
                    put("status", p.status)
                })
            }
        })
        root.put("innovationChecklist", mapToJson(innovationChecklist))
        return root.toString()
    }

    companion object {
        fun emptyForProject(project: ProjectEntity): AtlasWorkspaceState {
            return AtlasWorkspaceState(
                projectId = project.id,
                projectName = project.name,
                physicalLocation = project.region,
                territorialScope = "${project.region} · Sector ${project.sector}",
                directBeneficiaries = "${project.beneficiaryCount} personas destinatarias directas (${project.reachDifficulty})",
            )
        }

        fun fromJsonString(json: String, fallbackProject: ProjectEntity): AtlasWorkspaceState {
            return runCatching {
                val root = JSONObject(json)
                val base = emptyForProject(fallbackProject)
                val fmObj = root.optJSONObject("fundingMix")
                val fundingMix = if (fmObj != null) {
                    AtlasFundingMix(
                        ownContributionPct = fmObj.optInt("ownContributionPct", 15),
                        beneficiaryValuedPct = fmObj.optInt("beneficiaryValuedPct", 5),
                        privateFundraisingPct = fmObj.optInt("privateFundraisingPct", 20),
                        publicGrantPct = fmObj.optInt("publicGrantPct", 60),
                    )
                } else {
                    base.fundingMix
                }

                val volunteerRoles = buildList {
                    val arr = root.optJSONArray("volunteerRoles") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            VolunteerRolePlan(
                                id = o.optString("id", "vol_$i"),
                                role = o.optString("role"),
                                volunteersCount = o.optInt("volunteersCount", 1),
                                hoursPerVolunteerYear = o.optInt("hoursPerVolunteerYear", 20),
                                initialTraining = o.optString("initialTraining", "Acogida inicial (4 h)"),
                                insured = o.optBoolean("insured", true),
                            )
                        )
                    }
                }

                val staffList = buildList {
                    val arr = root.optJSONArray("staff") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            AtlasStaffMember(
                                id = o.optString("id", "st_$i"),
                                role = o.optString("role"),
                                contractType = o.optString("contractType", "Convenio Intervención Social"),
                                hoursPerWeek = o.optInt("hoursPerWeek", 20),
                                grossMonthlySalary = o.optDouble("grossMonthlySalary", 1600.0),
                                employerSocialSecurityPct = o.optDouble("employerSocialSecurityPct", 31.5),
                                months = o.optInt("months", 12),
                            )
                        )
                    }
                }

                val materialsList = buildList {
                    val arr = root.optJSONArray("materials") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            AtlasMaterialResource(
                                id = o.optString("id", "mat_$i"),
                                name = o.optString("name"),
                                category = o.optString("category", "Equipamiento"),
                                ownership = o.optString("ownership", "Propio"),
                                estimatedCost = o.optDouble("estimatedCost", 0.0),
                            )
                        )
                    }
                }

                val activitiesList = buildList {
                    val arr = root.optJSONArray("activityItems") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            AtlasActivityLineItem(
                                id = o.optString("id", "act_$i"),
                                resultGroup = o.optString("resultGroup", "R2 · Atención directa"),
                                activity = o.optString("activity"),
                                unit = o.optString("unit", "Horas"),
                                quantity = o.optInt("quantity", 1),
                                unitCost = o.optDouble("unitCost", 0.0),
                            )
                        )
                    }
                }

                val pilotsList = buildList {
                    val arr = root.optJSONArray("innovationPilots") ?: JSONArray()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            AtlasPilotItem(
                                id = o.optString("id", "pil_$i"),
                                title = o.optString("title"),
                                focus = o.optString("focus"),
                                validationMetric = o.optString("validationMetric"),
                                pilotCost = o.optDouble("pilotCost", 0.0),
                                status = o.optString("status", "En diseño"),
                            )
                        )
                    }
                }

                base.copy(
                    projectName = root.optString("projectName", fallbackProject.name).ifBlank { fallbackProject.name },
                    awarenessMessage = root.optString("awarenessMessage"),
                    awarenessTargets = jsonToStringList(root.optJSONArray("awarenessTargets")),
                    awarenessSessionsCount = root.optInt("awarenessSessionsCount", 0),
                    awarenessBudget = root.optDouble("awarenessBudget", 0.0),
                    volunteerRoles = volunteerRoles,
                    volunteerComplianceChecks = jsonToBoolMap(root.optJSONObject("volunteerComplianceChecks")),
                    centralProblem = root.optString("centralProblem"),
                    serviceGapMistake = root.optString("serviceGapMistake"),
                    causes = jsonToStringList(root.optJSONArray("causes")),
                    effects = jsonToStringList(root.optJSONArray("effects")),
                    physicalLocation = root.optString("physicalLocation", base.physicalLocation),
                    territorialScope = root.optString("territorialScope", base.territorialScope),
                    directBeneficiaries = root.optString("directBeneficiaries", base.directBeneficiaries),
                    indirectBeneficiaries = root.optString("indirectBeneficiaries"),
                    finObjective = root.optString("finObjective"),
                    smartObjective = root.optString("smartObjective"),
                    components = jsonToStringList(root.optJSONArray("components")),
                    activitiesSummary = jsonToStringList(root.optJSONArray("activitiesSummary")),
                    cctQuantity = root.optString("cctQuantity"),
                    cctQuality = root.optString("cctQuality"),
                    cctTime = root.optString("cctTime"),
                    baselineNote = root.optString("baselineNote"),
                    verificationMethod = root.optString("verificationMethod"),
                    smartChecks = jsonToBoolMap(root.optJSONObject("smartChecks")).ifEmpty { base.smartChecks },
                    evaluatorType = root.optString("evaluatorType", "mixta"),
                    staff = staffList,
                    volunteerHoursTotal = root.optInt("volunteerHoursTotal", 0),
                    materials = materialsList,
                    evaluationCost = root.optDouble("evaluationCost", 0.0),
                    activityItems = activitiesList,
                    indirectRatePct = root.optDouble("indirectRatePct", 8.0),
                    contingencyRatePct = root.optDouble("contingencyRatePct", 3.0),
                    fundingMix = fundingMix,
                    filingChecks = jsonToBoolMap(root.optJSONObject("filingChecks")),
                    marketingChannels = jsonToStringList(root.optJSONArray("marketingChannels")),
                    visibilityChecks = jsonToBoolMap(root.optJSONObject("visibilityChecks")),
                    recurringDonorsTarget = root.optInt("recurringDonorsTarget", 0),
                    averageMonthlyGift = root.optDouble("averageMonthlyGift", 15.0),
                    corporateSponsorsCount = root.optInt("corporateSponsorsCount", 0),
                    corporateSponsorAvg = root.optDouble("corporateSponsorAvg", 1500.0),
                    fundraisingBudget = root.optDouble("fundraisingBudget", 0.0),
                    governanceChecklist = jsonToBoolMap(root.optJSONObject("governanceChecklist")),
                    innovationType = root.optString("innovationType", "Metodológica / Servicio"),
                    innovationHypothesis = root.optString("innovationHypothesis"),
                    innovationReadiness = root.optInt("innovationReadiness", 1),
                    innovationPilots = pilotsList,
                    innovationChecklist = jsonToBoolMap(root.optJSONObject("innovationChecklist")),
                )
            }.getOrElse { emptyForProject(fallbackProject) }
        }

        private fun mapToJson(map: Map<String, Boolean>): JSONObject {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj
        }

        private fun jsonToBoolMap(obj: JSONObject?): Map<String, Boolean> {
            if (obj == null) return emptyMap()
            val out = linkedMapOf<String, Boolean>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                out[k] = obj.optBoolean(k, false)
            }
            return out
        }

        private fun jsonToStringList(arr: JSONArray?): List<String> {
            if (arr == null) return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    val s = arr.optString(i)
                    if (s.isNotBlank()) add(s)
                }
            }
        }
    }
}

data class AtlasConnectedMetrics(
    val totalVolunteersCount: Int,
    val totalPlannedVolunteerHours: Int,
    val awarenessBudget: Double,
    val volunteerComplianceScore: Int,
    val smartValidCount: Int,
    val totalStaffCost: Double,
    val directAidCost: Double,
    val nonAidMaterialsCost: Double,
    val totalMaterialsCost: Double,
    val evaluationCost: Double,
    val totalActivitiesCost: Double,
    val totalInnovationCost: Double,
    val validatedPilotsCount: Int,
    val directCosts: Double,
    val indirectCosts: Double,
    val contingencyCosts: Double,
    val grandTotalBudget: Double,
    val annualRecurringIncome: Double,
    val corporateIncome: Double,
    val grossFundraising: Double,
    val netFundraising: Double,
    val roiRatio: Double,
    val visibilityScore: Int,
    val filingScore: Int,
    val governanceScore: Int,
    val innovationChecklistScore: Int,
    // Room live connections for the selected project
    val roomLogicalNodesCount: Int,
    val roomIndicatorsCount: Int,
    val roomActiveIndicatorsCount: Int,
    val roomGrantsTotalAmount: Double,
    val roomPlannedAllocationsTotal: Double,
    val roomExecutedExpensesTotal: Double,
    val roomFieldRecordsCount: Int,
    val roomSecurityEnabledCount: Int,
    val roomSecurityTotalCount: Int,
    val overallReadinessPct: Int,
)

fun computeAtlasMetrics(
    state: AtlasWorkspaceState,
    project: ProjectEntity?,
    logicalNodes: List<LogicalNodeEntity>,
    indicators: List<IndicatorEntity>,
    grants: List<GrantEntity>,
    allocations: List<BudgetAllocationEntity>,
    expenses: List<ExpenseEntity>,
    fieldRecords: List<FieldRecordEntity>,
    securityControls: List<SecurityControlEntity>,
): AtlasConnectedMetrics {
    val totalVolunteersCount = state.volunteerRoles.sumOf { it.volunteersCount }
    val totalPlannedVolunteerHours = state.volunteerRoles.sumOf { it.volunteersCount * it.hoursPerVolunteerYear }
    val volunteerComplianceScore = AtlasReferenceData.VOLUNTEER_COMPLIANCE_ITEMS.count {
        state.volunteerComplianceChecks[it.id] == true
    }

    val smartValidCount = state.smartChecks.values.count { it }
    val totalStaffCost = state.staff.sumOf { it.annualTotalCost() }
    val directAidCost = state.materials
        .filter { it.category == "Ayudas directas" }
        .sumOf { it.estimatedCost }
    val nonAidMaterialsCost = state.materials
        .filter { it.category != "Ayudas directas" }
        .sumOf { it.estimatedCost }
    val totalMaterialsCost = directAidCost + nonAidMaterialsCost
    val totalActivitiesCost = state.activityItems.sumOf { it.totalCost }

    val activePilots = state.innovationPilots.filter { it.status != "Descartado" }
    val totalInnovationCost = activePilots.sumOf { it.pilotCost }
    val validatedPilotsCount = state.innovationPilots.count { it.status == "Validado" }

    val directCosts = totalStaffCost + totalMaterialsCost + state.evaluationCost + state.awarenessBudget + totalInnovationCost
    val indirectCosts = directCosts * (state.indirectRatePct / 100.0)
    val contingencyCosts = directCosts * (state.contingencyRatePct / 100.0)
    val grandTotalBudget = directCosts + indirectCosts + contingencyCosts

    val annualRecurringIncome = state.recurringDonorsTarget * state.averageMonthlyGift * 12.0
    val corporateIncome = state.corporateSponsorsCount * state.corporateSponsorAvg
    val grossFundraising = annualRecurringIncome + corporateIncome
    val netFundraising = grossFundraising - state.fundraisingBudget
    val roiRatio = if (state.fundraisingBudget > 0.0) grossFundraising / state.fundraisingBudget else 0.0

    val visibilityScore = AtlasReferenceData.VISIBILITY_AUDIT_QUESTIONS.count {
        state.visibilityChecks[it.id] == true
    }
    val filingScore = AtlasReferenceData.SPANISH_FILING_CHECKLIST.count {
        state.filingChecks[it.id] == true
    }
    val governanceScore = AtlasReferenceData.GOVERNANCE_CHECKLIST_ITEMS.count {
        state.governanceChecklist[it.id] == true
    }
    val innovationChecklistScore = AtlasReferenceData.INNOVATION_CHECKLIST_ITEMS.count {
        state.innovationChecklist[it.id] == true
    }

    val projId = project?.id
    val projIndicators = if (projId == null) emptyList() else indicators.filter { it.projectId == projId }
    val projGrants = if (projId == null) emptyList() else grants.filter { it.projectId == projId }
    val projGrantIds = projGrants.map { it.id }.toSet()
    val projAllocations = allocations.filter { it.grantId in projGrantIds }
    val projExpenses = expenses.filter { it.grantId in projGrantIds && it.financialState != FinancialState.ANULADO }
    val projFieldRecords = if (projId == null) emptyList() else fieldRecords.filter { it.projectId == projId }

    val secEnabled = securityControls.count { it.isEnabled }
    val secTotal = securityControls.size

    // Readiness across 6 pillars (each 1 point max)
    var readinessScore = 0.0
    if (state.awarenessMessage.isNotBlank() || state.volunteerRoles.isNotEmpty()) readinessScore += 1.0
    if (state.centralProblem.isNotBlank() && (smartValidCount >= 3 || logicalNodes.isNotEmpty())) readinessScore += 1.0
    if (grandTotalBudget > 0.0 || projGrants.isNotEmpty()) readinessScore += 1.0
    if (state.marketingChannels.isNotEmpty() || grossFundraising > 0.0) readinessScore += 1.0
    if (governanceScore > 0 || secEnabled > 0) readinessScore += 1.0
    if (state.innovationHypothesis.isNotBlank() || state.innovationPilots.isNotEmpty()) readinessScore += 1.0
    val overallReadinessPct = ((readinessScore / 6.0) * 100.0).roundToInt()

    return AtlasConnectedMetrics(
        totalVolunteersCount = totalVolunteersCount,
        totalPlannedVolunteerHours = totalPlannedVolunteerHours,
        awarenessBudget = state.awarenessBudget,
        volunteerComplianceScore = volunteerComplianceScore,
        smartValidCount = smartValidCount,
        totalStaffCost = totalStaffCost,
        directAidCost = directAidCost,
        nonAidMaterialsCost = nonAidMaterialsCost,
        totalMaterialsCost = totalMaterialsCost,
        evaluationCost = state.evaluationCost,
        totalActivitiesCost = totalActivitiesCost,
        totalInnovationCost = totalInnovationCost,
        validatedPilotsCount = validatedPilotsCount,
        directCosts = directCosts,
        indirectCosts = indirectCosts,
        contingencyCosts = contingencyCosts,
        grandTotalBudget = grandTotalBudget,
        annualRecurringIncome = annualRecurringIncome,
        corporateIncome = corporateIncome,
        grossFundraising = grossFundraising,
        netFundraising = netFundraising,
        roiRatio = roiRatio,
        visibilityScore = visibilityScore,
        filingScore = filingScore,
        governanceScore = governanceScore,
        innovationChecklistScore = innovationChecklistScore,
        roomLogicalNodesCount = logicalNodes.size,
        roomIndicatorsCount = projIndicators.size,
        roomActiveIndicatorsCount = projIndicators.count { it.isActive },
        roomGrantsTotalAmount = projGrants.sumOf { it.totalAmount },
        roomPlannedAllocationsTotal = projAllocations.sumOf { it.plannedAmount },
        roomExecutedExpensesTotal = projExpenses.sumOf { it.amount },
        roomFieldRecordsCount = projFieldRecords.size,
        roomSecurityEnabledCount = secEnabled,
        roomSecurityTotalCount = secTotal,
        overallReadinessPct = overallReadinessPct,
    )
}

fun formatEuroInt(value: Double): String {
    val rounded = value.roundToInt()
    val raw = kotlin.math.abs(rounded).toString()
    val withDots = raw.reversed().chunked(3).joinToString(".").reversed()
    return if (rounded < 0) "-$withDots €" else "$withDots €"
}

object AtlasReferenceData {

    val AWARENESS_TARGET_OPTIONS = listOf(
        "Centros educativos y AMPAs del barrio",
        "Asociaciones vecinales y mesas comunitarias",
        "Servicios sociales municipales y equipos de base",
        "Centros cívicos, bibliotecas y espacios juveniles",
        "Comercio local, farmacias y puntos de proximidad",
        "Tejido asociativo afín y redes de apoyo mutuo",
    )

    val VOLUNTEER_COMPLIANCE_ITEMS = listOf(
        AtlasChecklistItem("vol-acuerdo", "Ley 45/2015", "Acuerdo de incorporación firmado con funciones, horario y compromiso ético"),
        AtlasChecklistItem("vol-seguro", "Póliza", "Seguro de accidentes y responsabilidad civil vigente antes del inicio"),
        AtlasChecklistItem("vol-acogida", "Formación", "Sesión inicial de acogida, enfoque de derechos y confidencialidad RGPD"),
        AtlasChecklistItem("vol-menores", "Protección", "Certificado negativo de delitos de naturaleza sexual (si hay trato con menores)"),
    )

    val CYCLE_PHASES = listOf(
        AtlasCyclePhase(
            step = "Fase 1",
            name = "Identificación y diagnóstico",
            focus = "Qué sucede, a quién y por qué",
            deliverables = "Árbol de problemas, mapa de involucrados, destinatarios cuantificados, línea de base y selección de estrategia óptima.",
        ),
        AtlasCyclePhase(
            step = "Fase 2",
            name = "Diseño y planificación",
            focus = "Cómo, dónde y cuándo se actúa",
            deliverables = "Enfoque metodológico participativo, actividades/tareas, localización física vs. ámbito territorial y calendario.",
        ),
        AtlasCyclePhase(
            step = "Fase 3",
            name = "Ejecución y monitoreo",
            focus = "Evaluación simultánea intermedia",
            deliverables = "Control de eficiencia (tiempo/coste), efectividad (productos entregados) y vigilancia de supuestos externos.",
        ),
        AtlasCyclePhase(
            step = "Fase 4",
            name = "Evaluación y cierre",
            focus = "Final y evaluación ex post",
            deliverables = "Eficacia, pertinencia, impacto, viabilidad y replicabilidad mediante indicadores CCT y medios de verificación.",
        ),
    )

    val EVALUATOR_MODES = listOf(
        Triple("mixta", "Eval. Mixta", "Combina equipo interno cercano a la práctica con contraste externo independiente."),
        Triple("externa", "Eval. Externa", "Aporta máxima independencia y objetividad ante financiadores públicos."),
        Triple("interna", "Eval. Interna", "Más ágil y económica; requiere confianza profesional entre gerencia y evaluadores."),
        Triple("participativa", "Eval. Participativa", "Las personas beneficiarias recogen e interpretan datos junto al equipo facilitador."),
    )

    val SMART_CRITERIA = listOf(
        Triple("specific", "S · Específico", "¿Sin ambigüedades sobre qué cambio se logra y con qué colectivo?"),
        Triple("measurable", "M · Medible", "¿Permite verificar el avance mediante un indicador CCT claro?"),
        Triple("achievable", "A · Alcanzable", "¿Es realista frente a los recursos, plazos y capacidades disponibles?"),
        Triple("relevant", "R · Relevante", "¿Responde a las necesidades reales y se alinea con el Fin del proyecto?"),
        Triple("timebound", "T · Temporal", "¿Fija una fecha límite o plazo acotado concreto?"),
    )

    val SPANISH_SUBSIDY_LINES = listOf(
        AtlasSubsidyLine(
            id = "irpf-estatal",
            name = "0,7 % IRPF — Tramo Estatal (20 %)",
            organism = "Ministerio de Derechos Sociales, Consumo y Agenda 2030",
            scope = "Proyectos supraterritoriales (>1 CC. AA.), innovación o transferencia estatal.",
            requirements = "Entidad del Tercer Sector (Ley 43/2015), ámbito estatal, antigüedad mínima habitual de 3 años y solvencia técnica/financiera.",
            justification = "Cuenta justificativa auditada o con aportación de justificantes de gasto + pago bancario; sujeción a convenio de intervención social.",
            links = listOf(
                AtlasSubsidyLink("Portal 0,7 % Ministerio", "https://www.dsca.gob.es/es/index.php/servicios/ayudas-becas-subvenciones-y-premios/subvenciones-07", "dsca.gob.es"),
                AtlasSubsidyLink("Tramitación estatal (SIGES)", "https://siges.mscbs.es/", "siges.mscbs.es"),
                AtlasSubsidyLink("Ley 43/2015 Tercer Sector (BOE)", "https://www.boe.es/buscar/act.php?id=BOE-A-2015-10922", "boe.es"),
            ),
        ),
        AtlasSubsidyLine(
            id = "irpf-autonomico",
            name = "0,7 % IRPF — Tramo Autonómico (80 %)",
            organism = "Consejerías de Bienestar / Derechos Sociales de cada CC. AA.",
            scope = "Proyectos ejecutados íntegramente dentro de una Comunidad Autónoma.",
            requirements = "Entidad sin ánimo de lucro inscrita en el registro autonómico (antigüedad habitual 1–3 años según CC. AA.), al corriente con AEAT/TGSS.",
            justification = "Publicación obligatoria en BDNS y boletín autonómico; memoria técnica de actuación + memoria económica por partidas.",
            links = listOf(
                AtlasSubsidyLink("Buscador autonómico BDNS", "https://www.infosubvenciones.es/bdnstrans", "infosubvenciones.es"),
                AtlasSubsidyLink("Plataforma Tercer Sector", "https://www.plataformatercersector.es", "plataformatercersector.es"),
            ),
        ),
        AtlasSubsidyLine(
            id = "diputaciones-comarcas",
            name = "Diputaciones y Consejos Comarcales",
            organism = "Áreas de Acción Social y Cooperación Municipal",
            scope = "Proximidad territorial, especialmente municipios pequeños y comarcas rurales.",
            requirements = "Sede o delegación en la provincia/comarca, fines estatutarios sociales y sin deudas con la entidad local convocante (LGS 38/2003).",
            justification = "Cuenta justificativa ordinaria, simplificada o por módulos + obligación de incluir logos institucionales en cartelería y web.",
            links = listOf(
                AtlasSubsidyLink("Entidades locales en BDNS", "https://www.infosubvenciones.es/bdnstrans", "infosubvenciones.es"),
                AtlasSubsidyLink("FEMP · Fondos locales", "https://femp-fondos-europa.es", "femp-fondos-europa.es"),
                AtlasSubsidyLink("Ley 38/2003 Subvenciones (BOE)", "https://www.boe.es/buscar/act.php?id=BOE-A-2003-20977", "boe.es"),
            ),
        ),
        AtlasSubsidyLine(
            id = "bdns-concierto",
            name = "BDNS, Concierto Social y Fondos UE",
            organism = "Base de Datos Nacional de Subvenciones / Entes contratantes",
            scope = "Seguimiento oficial de extractos, plazos, resoluciones, conciertos y fondos europeos.",
            requirements = "Certificado digital de representante, cumplimiento de transparencia, plan de igualdad o protección a la infancia según actividad.",
            justification = "Plazo habitual de subsanación de 10 días hábiles; prohibición de pagos en efectivo por encima del límite legal vigente.",
            links = listOf(
                AtlasSubsidyLink("Buscador oficial BDNS", "https://www.infosubvenciones.es/bdnstrans", "infosubvenciones.es"),
                AtlasSubsidyLink("FSE+ (UAFSE · MITES)", "https://www.mites.gob.es/UAFSE/", "mites.gob.es"),
                AtlasSubsidyLink("Fondos Europeos Hacienda", "https://fondoseuropeos.hacienda.gob.es", "fondoseuropeos.hacienda.gob.es"),
            ),
        ),
    )

    val SPANISH_OFFICIAL_DIRECTORY = listOf(
        AtlasDirectoryGroup(
            category = "Convocatorias y Fondos",
            items = listOf(
                AtlasDirectoryItem("BDNS / SNPSAP — Buscador nacional de subvenciones", "Convocatorias estatales, autonómicas, diputaciones y alertas.", "https://www.infosubvenciones.es/bdnstrans", "infosubvenciones.es"),
                AtlasDirectoryItem("0,7 % IRPF Tramo Estatal (Ministerio)", "Bases reguladoras, resoluciones y calendario estatal.", "https://www.dsca.gob.es/es/index.php/servicios/ayudas-becas-subvenciones-y-premios/subvenciones-07", "dsca.gob.es"),
                AtlasDirectoryItem("Fondo Social Europeo Plus (FSE+ · UAFSE)", "Programas operativos de empleo e inclusión social 2021–2027.", "https://www.mites.gob.es/UAFSE/", "mites.gob.es"),
                AtlasDirectoryItem("FEMP — Fondos para entidades locales", "Guías para ayuntamientos, diputaciones y comarcas.", "https://femp-fondos-europa.es", "femp-fondos-europa.es"),
            ),
        ),
        AtlasDirectoryGroup(
            category = "Normativa y Firma Electrónica",
            items = listOf(
                AtlasDirectoryItem("Ley 38/2003, General de Subvenciones (BOE)", "Requisitos Art. 13, concurrencia, gastos y reintegro.", "https://www.boe.es/buscar/act.php?id=BOE-A-2003-20977", "boe.es"),
                AtlasDirectoryItem("Ley 43/2015, del Tercer Sector (BOE)", "Reconocimiento jurídico, diálogo civil y medidas de fomento.", "https://www.boe.es/buscar/act.php?id=BOE-A-2015-10922", "boe.es"),
                AtlasDirectoryItem("Certificado Representante Persona Jurídica (FNMT)", "Imprescindible para solicitudes en nombre de la entidad.", "https://www.sede.fnmt.gob.es/certificados/certificado-de-representante/persona-juridica", "sede.fnmt.gob.es"),
                AtlasDirectoryItem("AutoFirma — Firma electrónica oficial", "Requerido en sedes estatales, diputaciones y SIGES.", "https://firmaelectronica.gob.es/Home/Descargas.html", "firmaelectronica.gob.es"),
            ),
        ),
    )

    val SPANISH_FILING_CHECKLIST = listOf(
        AtlasChecklistItem("fil-certificado", "Sede Electrónica", "Certificado Electrónico de Representante de Persona Jurídica (FNMT) y Autofirma instalados"),
        AtlasChecklistItem("fil-art13", "Jurídico (Art. 13 LGS)", "Declaración responsable Art. 13 Ley 38/2003 y certificados al corriente (AEAT, TGSS y local)"),
        AtlasChecklistItem("fil-poderes", "Jurídico / Entidad", "NIF, estatutos inscritos, acreditación de poderes y certificado de titularidad bancaria"),
        AtlasChecklistItem("fil-formulario", "Documental / Técnico", "Memoria técnica adaptada estrictamente al formulario oficial + dossier separado"),
        AtlasChecklistItem("fil-anexos", "Condiciones previas", "Anexos con actas/cesiones de locales, cartas de apoyo local y objetivos SMART/EML"),
        AtlasChecklistItem("fil-proforma", "Presupuesto", "Gastos respaldados con pro formas, valorización en especie y gastos indirectos ≤ 10 %"),
        AtlasChecklistItem("fil-csv", "Registro final", "Presentación en plazo (15–30 días hábiles) y descarga del resguardo con CSV"),
    )

    val MARKETING_CHANNEL_LIBRARY = listOf(
        AtlasMarketingChannel(
            name = "Folletos en lectura fácil y cartelería de barrio",
            audience = "Personas destinatarias",
            contentFocus = "Qué ofrece el proyecto, requisitos simples y punto físico de acogida.",
            format = "Presencial / Proximidad",
            impactNote = "Asegura canales adaptados al colectivo sin brecha digital ni lenguaje excluyente.",
        ),
        AtlasMarketingChannel(
            name = "Alianza con institutos y servicios sociales derivadores",
            audience = "Red técnica y decisores",
            contentFocus = "Documento del proyecto como carta de presentación y criterios de derivación.",
            format = "Circulación selectiva",
            impactNote = "Convierte el documento técnico en argumento ante administraciones y entidades afines.",
        ),
        AtlasMarketingChannel(
            name = "Campaña digital segmentada y microcontenidos en redes",
            audience = "Público amplio y donantes",
            contentFocus = "Hallazgos clave de evaluación, infografías y llamadas a colaborar.",
            format = "Microcontenido digital",
            impactNote = "Multiplica visibilidad institucional y transparencia pública de avances reales.",
        ),
        AtlasMarketingChannel(
            name = "Vídeos testimoniales con consentimiento informado",
            audience = "Comunidad y financiadores",
            contentFocus = "Logros alcanzados narrados en primera persona por participantes.",
            format = "Audiovisual ético",
            impactNote = "Humaniza la rendición de cuentas manteniendo dignidad y revisión previa.",
        ),
        AtlasMarketingChannel(
            name = "Seminario de cierre con pymes y administración",
            audience = "Sector e instituciones",
            contentFocus = "Resultados de evaluación, aprendizajes transferibles y perspectivas futuras.",
            format = "Evento / Mesa redonda + Prensa",
            impactNote = "Posiciona a la entidad como referente sectorial y facilita la replicación.",
        ),
        AtlasMarketingChannel(
            name = "Mercadillo solidario, sorteo benéfico o evento cultural",
            audience = "Comunidad local y particulares",
            contentFocus = "Fiestas, sorteos, venta de productos, colectas o teatro comunitario.",
            format = "Captación creativa",
            impactNote = "Genera recursos propios no finalistas y acerca la causa al vecindario.",
        ),
    )

    val VISIBILITY_AUDIT_QUESTIONS = listOf(
        AtlasVisibilityQuestion("vis-difusion", "Difusión dual verificada", "¿Las acciones difunden tanto el proyecto concreto como el rol social de la entidad?"),
        AtlasVisibilityQuestion("vis-canales", "Adecuación de canales", "¿Los instrumentos (folletos, medios, web, presencial) están adaptados a las personas beneficiarias?"),
        AtlasVisibilityQuestion("vis-referente", "Posicionamiento sectorial", "¿Los seminarios, notas de prensa e informes consolidan a la entidad como referente fiable?"),
    )

    val GOVERNANCE_LEVELS = listOf(
        AtlasGovernanceLevel("Estratégico (Patronato / Junta)", "Nivel estratégico y normativo", "Identidad, grandes prioridades, planes estratégicos de largo plazo y capacidad institucional."),
        AtlasGovernanceLevel("Programático (Dirección Técnica)", "Nivel programático (bisagra táctica)", "Conecta la cúspide con el terreno: cartera de programas, control físico-financiero y supuestos."),
        AtlasGovernanceLevel("Operativo (Coordinación)", "Nivel operativo", "Diseño y ejecución diaria acotada en plazo y presupuesto, contratación supervisada y equipo."),
    )

    val GOVERNANCE_SCENARIOS = listOf(
        AtlasGovernanceScenario(
            id = "desviacion-alcance",
            title = "Desviación presupuestaria o baja ejecución (>15 %)",
            primaryLevel = "Programático (Dirección Técnica)",
            trigger = "El control físico-financiero trimestral detecta subejecución o sobrecoste en una partida.",
            earlyCorrectiveAction = "Reasignación de tareas dentro de márgenes elegibles y solicitud formal de reformulación al financiador.",
            qualityCheck = "Verificar que los recortes no afecten al piso mínimo de cobertura ni al equipo directo.",
            accountabilityOutput = "Acta de comité técnico + adenda presupuestaria documentada.",
        ),
        AtlasGovernanceScenario(
            id = "ruptura-supuesto",
            title = "Incumplimiento de supuesto externo (derivación / local)",
            primaryLevel = "Operativo (Coordinación)",
            trigger = "Cae el flujo de derivaciones pactado con servicios locales o se retrasa la cesión del espacio.",
            earlyCorrectiveAction = "Activar espacios comunitarios alternativos y reforzar captación directa sin estigma.",
            qualityCheck = "Revisar accesibilidad horaria y barreras geográficas de las personas destinatarias.",
            accountabilityOutput = "Registro actualizado de supuestos en Marco Lógico y comunicación en mesa bilateral.",
        ),
        AtlasGovernanceScenario(
            id = "sobrecarga-equipo",
            title = "Rotación o desgaste del equipo técnico / voluntariado",
            primaryLevel = "Estratégico (Patronato / Junta)",
            trigger = "Bajas continuadas o exceso de horas no cubiertas en roles clave de intervención.",
            earlyCorrectiveAction = "Rebalancear cargas de trabajo, activar supervisión externa y reforzar acogida voluntaria.",
            qualityCheck = "Confirmar que el voluntariado no sustituye empleo remunerado de convenio.",
            accountabilityOutput = "Acuerdo de Junta sobre cuidado de equipos y reserva de contingencia.",
        ),
        AtlasGovernanceScenario(
            id = "auditoria-cierre",
            title = "Auditoría de cierre y rendición ante financiador",
            primaryLevel = "Estratégico (Patronato / Junta)",
            trigger = "A 30 días del cierre del periodo subvencionable (justificación técnica y económica).",
            earlyCorrectiveAction = "Cotejar facturas, comprobantes bancarios, fuentes de verificación CCT y logos obligatorios.",
            qualityCheck = "Triangular datos cuantitativos con encuestas participativas de satisfacción.",
            accountabilityOutput = "Memoria técnica, cuenta justificativa y devolución pública de resultados.",
        ),
    )

    val STAKEHOLDERS_MAP = listOf(
        AtlasStakeholderRow("Servicios Sociales Municipales y Centros Educativos", "Aliado clave", "Alta", "Derivación temprana y validación conjunta de itinerarios.", "Mesa técnica bilateral mensual + actas."),
        AtlasStakeholderRow("Entidad Financiadora / Administración Pública", "Aliado normativo", "Muy alta", "Aprobación de reformulaciones, control físico-financiero y rendición.", "Informes semestrales y auditoría de cierre."),
        AtlasStakeholderRow("Comunidad destinataria y asociaciones vecinales", "Protagonista", "Media-Alta", "Codiseño de horarios, detección de barreras y apropiación.", "Asamblea trimestral participativa y comisión mixta."),
        AtlasStakeholderRow("Sectores opositores o escépticos locales", "Resistencia / Desconfianza", "Media", "Prevenir rumores y conflictos vecinales con transparencia.", "Puertas abiertas, datos claros y mediación."),
    )

    val GOVERNANCE_CHECKLIST_ITEMS = listOf(
        AtlasChecklistItem("gov-capacidad", "Marco Institucional", "Alcance ajustado a la capacidad real de gestión, contratación y tesorería"),
        AtlasChecklistItem("gov-roles", "Gobernanza", "Separación clara entre nivel estratégico (Junta), programático y coordinación operativa"),
        AtlasChecklistItem("gov-supuestos", "Riesgos", "Vigilancia periódica de supuestos críticos externos en el Marco Lógico"),
        AtlasChecklistItem("gov-participacion", "Participación", "Mecanismos reales de voz y apelación para personas destinatarias (no simbólicos)"),
        AtlasChecklistItem("gov-cuidado", "Equipo y RGPD", "Supervisión técnica del equipo, consentimiento informado y custodia segura de PII"),
        AtlasChecklistItem("gov-rendicion", "Accountability", "Devolución pública de resultados a comunidad, financiadores y portal de transparencia"),
    )

    val INNOVATION_TYPES = listOf(
        "Metodológica / Servicio",
        "Digital / Tecnológica",
        "Organizativa / Gobernanza",
        "Alianzas / Financiación",
    )

    val INNOVATION_READINESS_LEVELS = listOf(
        Triple(1, "1. Exploración", "Investigación de brecha y vigilancia"),
        Triple(2, "2. Prototipo", "Co-diseño de PMV social"),
        Triple(3, "3. Piloto real", "Prueba acotada (6–12 semanas)"),
        Triple(4, "4. Validado", "Evidencia frente a línea de base"),
        Triple(5, "5. Transferible", "Manual abierto y escalado"),
    )

    val PILOT_STATUSES = listOf("En diseño", "En piloto", "Validado", "Descartado")

    val INNOVATION_CHECKLIST_ITEMS = listOf(
        AtlasChecklistItem("inn-etica", "Ética", "Co-diseño con participantes sin usar población vulnerable como experimento sin retorno"),
        AtlasChecklistItem("inn-linea-base", "Evidencia", "Métrica de comparación clara frente al servicio habitual o línea de base"),
        AtlasChecklistItem("inn-fallo", "Aprendizaje", "Protocolo para documentar y descartar pilotos que no aporten mejora neta"),
        AtlasChecklistItem("inn-manual", "Transferencia", "Documentación abierta para escalar o compartir la práctica con otras entidades"),
    )

    fun modulesForPillar(pillarId: AtlasPillarId): List<AtlasModuleGuide> = when (pillarId) {
        AtlasPillarId.SENSIBILIZACION -> listOf(
            AtlasModuleGuide(
                id = "sens-1",
                indexLabel = "00.1",
                title = "Sensibilización comunitaria previa sin estigma",
                summary = "Prepara el ecosistema local antes de abrir inscripciones para evitar rechazo o baja adherencia.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Narrativa de derechos", "Comunica capacidades y corresponsabilidad comunitaria, evitando tonos asistencialistas."),
                    AtlasKeyPoint("Agentes derivadores", "Activa centros educativos, salud y servicios sociales de base antes del arranque."),
                    AtlasKeyPoint("Espacios de proximidad", "Lleva sesiones informativas a plazas, asociaciones y comercios de barrio."),
                ),
                operationalTip = "Registra cuántas sesiones previas realizas y vincula su coste al presupuesto directo para justificar la fase preparatoria.",
            ),
            AtlasModuleGuide(
                id = "sens-2",
                indexLabel = "00.2",
                title = "Plan ético de voluntariado (Ley 45/2015)",
                summary = "Integra personas voluntarias con formación, seguro y acuerdo escrito sin sustituir empleo estructural.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Complementariedad", "El voluntariado amplía acompañamiento y redes, nunca cubre puestos obligatorios de convenio."),
                    AtlasKeyPoint("Seguridad jurídica", "Acuerdo de incorporación, póliza de accidentes/RC y certificado de menores al día."),
                    AtlasKeyPoint("Cuidado y acogida", "Formación inicial en RGPD y seguimiento periódico para prevenir abandono."),
                ),
                operationalTip = "Las horas anuales planificadas aquí se sincronizan con RR. HH. (Área 02) y sirven para anexos de valorización.",
            ),
        )

        AtlasPillarId.INTERVENCION -> listOf(
            AtlasModuleGuide(
                id = "int-1",
                indexLabel = "01.1",
                title = "Árbol de problemas y territorio real",
                summary = "Distingue causas raíz, problema central (déficit real) y efectos si no se actúa.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Evitar la falacia del servicio", "Nunca redactes el problema como «falta de un centro o taller»; describe la situación sufrida."),
                    AtlasKeyPoint("Localización vs. ámbito", "Diferencia la sede física exacta donde atiendes del ámbito territorial beneficiario."),
                    AtlasKeyPoint("Destinatarios precisos", "Caracteriza directos e indirectos con criterios medibles, sin etiquetas vagas."),
                ),
                operationalTip = "Conecta este diagnóstico con los puntajes de Necesidad y Barreras de tu proyecto en Senda M&E.",
            ),
            AtlasModuleGuide(
                id = "int-2",
                indexLabel = "01.2",
                title = "Enfoque de Marco Lógico (EML), SMART y CCT",
                summary = "Ordena Fin, Propósito único SMART, Componentes y Actividades con indicadores verificables.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Lógica vertical", "Actividades → Componentes → Propósito único → Fin superior al que contribuye el proyecto."),
                    AtlasKeyPoint("Fórmula CCT", "Todo indicador debe fijar Cantidad, Calidad y Tiempo, junto con línea de base."),
                    AtlasKeyPoint("Evaluación y triangulación", "Combina datos cuantitativos con fuentes cualitativas y elige modalidad evaluadora."),
                ),
                operationalTip = "Usa el botón «Enviar al Marco Lógico» para crear automáticamente los nodos en la base de datos del proyecto.",
            ),
        )

        AtlasPillarId.RECURSOS -> listOf(
            AtlasModuleGuide(
                id = "rec-1",
                indexLabel = "02.1",
                title = "Coste real de personal, tenencia y actividades",
                summary = "Calcula salarios brutos + Seguridad Social patronal, régimen de bienes y coste unitario por tarea.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Personal según convenio", "Incluye jornada semanal, meses reales y % de Seguridad Social a cargo de la entidad."),
                    AtlasKeyPoint("Régimen de tenencia", "Distingue Propio, Cedido, Alquilado o Adquirido; solo imputa gasto donde hay desembolso."),
                    AtlasKeyPoint("Presupuesto por actividades", "Desglosa unidad, cantidad y precio unitario para medir eficiencia por resultado."),
                ),
                operationalTip = "Puedes transferir tus líneas presupuestarias directamente a una subvención real en la pestaña Finanzas.",
            ),
            AtlasModuleGuide(
                id = "rec-2",
                indexLabel = "02.2",
                title = "Regla 10 % / 5 %, doble entrada y convocatorias en España",
                summary = "Cuadra cofinanciación (propia, especie, recaudación, subvención) respetando topes LGS 38/2003.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Topes estándar", "Mantén gastos indirectos ≤ 10 % e imprevistos ≤ 5 % de los costes directos."),
                    AtlasKeyPoint("Orden financiero sano", "Estima primero aportación propia y recaudación; solicita en subvención solo la brecha."),
                    AtlasKeyPoint("Trámite electrónico", "Verifica Certificado Representante FNMT, AutoFirma y estar al corriente AEAT/TGSS."),
                ),
                operationalTip = "Consulta en el taller los enlaces directos a BDNS, 0,7 % IRPF, BOE y FNMT.",
            ),
        )

        AtlasPillarId.MARKETING -> listOf(
            AtlasModuleGuide(
                id = "mkt-1",
                indexLabel = "03.1",
                title = "Difusión dual y adecuación de canales",
                summary = "Combina contenido, público y soporte respetando la dignidad y accesibilidad de los participantes.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Lectura fácil y proximidad", "Asegura información comprensible en el territorio sin imponer brecha digital."),
                    AtlasKeyPoint("Circulación selectiva", "Adapta el dossier técnico para servicios derivadores, pymes y administraciones."),
                    AtlasKeyPoint("Testimonios éticos", "Solo con consentimiento informado revocable y enfoque centrado en capacidades."),
                ),
                operationalTip = "Audita tus acciones con los 3 criterios de visibilidad: difusión dual, adecuación y posicionamiento.",
            ),
            AtlasModuleGuide(
                id = "mkt-2",
                indexLabel = "03.2",
                title = "Sostenibilidad privada y fundraising",
                summary = "Diversifica ingresos con socios recurrentes, eventos locales y convenios RSC para reducir dependencia.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Base recurrente", "Pequeñas cuotas mensuales predecibles estabilizan tesorería entre subvenciones."),
                    AtlasKeyPoint("Retorno sobre inversión", "Mide siempre captación neta descontando el coste real de campaña y materiales."),
                ),
                operationalTip = "Simula socios, cuota media y convenios para fijar objetivos realistas de cofinanciación propia.",
            ),
        )

        AtlasPillarId.DIRECCION -> listOf(
            AtlasModuleGuide(
                id = "dir-1",
                indexLabel = "04.1",
                title = "Tres niveles de decisión y capacidad institucional",
                summary = "Coordina Junta/Patronato, Dirección Técnica y Coordinación sin desbordar la entidad.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Principio de capacidad", "El proyecto se adapta a la capacidad de tesorería y gestión de la entidad, nunca al revés."),
                    AtlasKeyPoint("Respuesta proactiva", "Define disparadores de alerta temprana ante desvíos >15 % o caída de supuestos."),
                    AtlasKeyPoint("Segregación y control", "Quien registra un gasto no lo aprueba; conecta gobernanza con los controles RBAC."),
                ),
                operationalTip = "Revisa los 4 escenarios críticos de ejecución para tener protocolos listos antes de que ocurran.",
            ),
            AtlasModuleGuide(
                id = "dir-2",
                indexLabel = "04.2",
                title = "Mapa de actores y participación real",
                summary = "Convierte la relación con administraciones, comunidad y escépticos en mecanismos periódicos.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Evitar el escaparate", "La comunidad participa en horarios, barreras y evaluación, no solo en la foto inicial."),
                    AtlasKeyPoint("Rendición de cuentas", "Cierra el ciclo devolviendo hallazgos y resultados a participantes y financiadores."),
                ),
                operationalTip = "Verifica los 6 controles de gobernanza junto con el cumplimiento de Seguridad en la app.",
            ),
        )

        AtlasPillarId.INNOVACION -> listOf(
            AtlasModuleGuide(
                id = "inn-1",
                indexLabel = "05.1",
                title = "Tipología Oslo, hipótesis y madurez (1–5)",
                summary = "Estructura mejoras metodológicas, digitales u organizativas con criterio experimental y ético.",
                isExpandedDepth = false,
                keyPoints = listOf(
                    AtlasKeyPoint("Hipótesis verificable", "Formula «Si introducimos X, mediremos Y mejora respecto a la línea de base»."),
                    AtlasKeyPoint("Escalera de madurez", "Avanza de Exploración (1) a Prototipo (2), Piloto (3), Validado (4) y Transferible (5)."),
                ),
                operationalTip = "No escales ninguna solución sin validar al menos una cohorte acotada de 6 a 12 semanas.",
            ),
            AtlasModuleGuide(
                id = "inn-2",
                indexLabel = "05.2",
                title = "Cartera de pilotos y aprendizaje documentado",
                summary = "Gestiona prototipos activos y descarta con rigor los que no generan mejora neta.",
                isExpandedDepth = true,
                keyPoints = listOf(
                    AtlasKeyPoint("Conexión presupuestaria", "Los pilotos en «Descartado» dejan de computar en el presupuesto manteniendo su registro."),
                    AtlasKeyPoint("Ética de prueba", "Ningún piloto puede privar de atención básica ni experimentar sin consentimiento."),
                ),
                operationalTip = "Documenta los pilotos validados como guías abiertas para replicar en otros territorios.",
            ),
        )
    }

    val INTERNAL_KITS: List<AtlasInternalKit> = listOf(
        AtlasInternalKit("kit-sens-plan", AtlasPillarId.SENSIBILIZACION, "Elaboración", "Guion + Checklist", "Ficha de Campaña Previa y Plan de Voluntariado", "Resumen con tu mensaje sin estigma, espacios locales activos, roles voluntarios y control Ley 45/2015."),
        AtlasInternalKit("kit-int-eml", AtlasPillarId.INTERVENCION, "Elaboración", "Matriz EML + CCT", "Ficha Árbol de Problemas y Matriz Marco Lógico", "Exporta tu problema central, lógica vertical, indicador CCT y auditoría SMART del proyecto."),
        AtlasInternalKit("kit-int-eval", AtlasPillarId.INTERVENCION, "Evaluación", "CSV / Tabla", "Matriz de Evaluación de 4 Niveles (CCT + Triangulación)", "Tabla lista para memoria de evaluación con modalidad evaluadora y fuentes de verificación."),
        AtlasInternalKit("kit-rec-pres", AtlasPillarId.RECURSOS, "Elaboración", "CSV Excel", "Presupuesto por Actividades y Matriz Doble Entrada", "Genera ambas tablas económicas (partidas × cofinanciadores y tareas) con cálculo 10 % / 5 %."),
        AtlasInternalKit("kit-rec-esp", AtlasPillarId.RECURSOS, "Desarrollo", "Checklist LGS", "Lista de Comprobación Sede Electrónica España", "Estado actual de los 7 requisitos previos (FNMT, Art. 13 LGS, AEAT/TGSS, pro formas, CSV)."),
        AtlasInternalKit("kit-mkt-plan", AtlasPillarId.MARKETING, "Desarrollo", "Plan Acción", "Plan de Difusión, Visibilidad y Captación Privada", "Canales seleccionados, auditoría de 3 criterios y proyección de socios/as, RSC y ROI."),
        AtlasInternalKit("kit-dir-gob", AtlasPillarId.DIRECCION, "Desarrollo", "Protocolo", "Acta de Gobernanza, Stakeholders y Desviaciones", "Estado de controles directivos, matriz de actores clave y protocolos ante riesgos."),
        AtlasInternalKit("kit-inn-lab", AtlasPillarId.INNOVACION, "Evaluación", "Ficha I+D+i", "Cuaderno de Hipótesis y Cartera de Pilotos Oslo", "Tipología, nivel de madurez, pilotos activos vs. descartados y validación ética."),
    )

    val EXTERNAL_LINKS: List<AtlasExternalResource> = listOf(
        AtlasExternalResource("ext-ley45", AtlasPillarId.SENSIBILIZACION, "Elaboración", "BOE", "Ley 45/2015, de Voluntariado", "Marco legal estatal de derechos, deberes, acuerdo de incorporación y pólizas.", "boe.es", "https://www.boe.es/buscar/act.php?id=BOE-A-2015-11644"),
        AtlasExternalResource("ext-pts-vol", AtlasPillarId.SENSIBILIZACION, "Desarrollo", "Plataforma Tercer Sector", "Guías del Tercer Sector y Voluntariado", "Materiales de sensibilización ética y acogida de voluntariado.", "plataformatercersector.es", "https://www.plataformatercersector.es"),
        AtlasExternalResource("ext-eval-oei", AtlasPillarId.INTERVENCION, "Evaluación", "Ministerio / IET", "Guías de evaluación de políticas e intervención social", "Referencias metodológicas para evaluación de resultados e impacto.", "dsca.gob.es", "https://www.dsca.gob.es"),
        AtlasExternalResource("ext-bdns", AtlasPillarId.RECURSOS, "Elaboración", "SNPSAP / Hacienda", "Buscador Nacional de Subvenciones (BDNS)", "Consulta oficial de convocatorias estatales, autonómicas y diputaciones.", "infosubvenciones.es", "https://www.infosubvenciones.es/bdnstrans"),
        AtlasExternalResource("ext-lgs", AtlasPillarId.RECURSOS, "Desarrollo", "BOE", "Ley 38/2003, General de Subvenciones", "Reglas de concurrencia, gastos subvencionables, subsanación y justificación.", "boe.es", "https://www.boe.es/buscar/act.php?id=BOE-A-2003-20977"),
        AtlasExternalResource("ext-fnmt", AtlasPillarId.RECURSOS, "Desarrollo", "FNMT", "Certificado de Representante de Persona Jurídica", "Acreditación digital obligatoria para tramitar subvenciones en España.", "sede.fnmt.gob.es", "https://www.sede.fnmt.gob.es/certificados/certificado-de-representante/persona-juridica"),
        AtlasExternalResource("ext-fse", AtlasPillarId.RECURSOS, "Evaluación", "MITES · UAFSE", "Fondo Social Europeo Plus (FSE+)", "Indicadores y criterios de elegibilidad y auditoría europea.", "mites.gob.es", "https://www.mites.gob.es/UAFSE/"),
        AtlasExternalResource("ext-aef", AtlasPillarId.MARKETING, "Desarrollo", "AEFr", "Asociación Española de Fundraising", "Buenas prácticas y ética en captación de socios y alianzas.", "aefundraising.org", "https://www.aefundraising.org"),
        AtlasExternalResource("ext-transp", AtlasPillarId.DIRECCION, "Evaluación", "Fundación Lealtad", "Principios de Transparencia y Buenas Prácticas", "Estándares de gobernanza, control interno y rendición de cuentas.", "fundacionlealtad.org", "https://www.fundacionlealtad.org"),
        AtlasExternalResource("ext-cotec", AtlasPillarId.INNOVACION, "Elaboración", "Manual de Oslo / Innovación", "Guía de Innovación Social y Transferencia", "Marcos para prototipado, validación de pilotos y escalado.", "plataformatercersector.es", "https://www.plataformatercersector.es"),
    )

    fun buildKitExportText(
        kitId: String,
        state: AtlasWorkspaceState,
        metrics: AtlasConnectedMetrics,
    ): String {
        return when (kitId) {
            "kit-sens-plan" -> buildString {
                appendLine("=== FASE PREVIA: SENSIBILIZACIÓN Y VOLUNTARIADO (${state.projectName}) ===")
                appendLine("Mensaje sin estigma: ${state.awarenessMessage.ifBlank { "(Sin redactar)" }}")
                appendLine("Espacios activos (${state.awarenessTargets.size}): ${state.awarenessTargets.joinToString("; ").ifBlank { "Ninguno" }}")
                appendLine("Sesiones previas: ${state.awarenessSessionsCount} · Presupuesto: ${formatEuroInt(metrics.awarenessBudget)}")
                appendLine("Voluntariado: ${metrics.totalVolunteersCount} personas (${metrics.totalPlannedVolunteerHours} h/año)")
                appendLine("Control Ley 45/2015: ${metrics.volunteerComplianceScore}/${VOLUNTEER_COMPLIANCE_ITEMS.size}")
                state.volunteerRoles.forEach {
                    appendLine(" - ${it.role}: ${it.volunteersCount} pers. × ${it.hoursPerVolunteerYear} h/año | ${it.initialTraining} | Seguro: ${if (it.insured) "Sí" else "No"}")
                }
            }
            "kit-int-eml" -> buildString {
                appendLine("=== INTERVENCIÓN TÉCNICA Y MARCO LÓGICO (${state.projectName}) ===")
                appendLine("Problema central: ${state.centralProblem.ifBlank { "(Sin definir)" }}")
                appendLine("Localización física: ${state.physicalLocation} | Ámbito: ${state.territorialScope}")
                appendLine("Fin: ${state.finObjective.ifBlank { "(Sin definir)" }}")
                appendLine("Propósito SMART (${metrics.smartValidCount}/5): ${state.smartObjective.ifBlank { "(Sin definir)" }}")
                appendLine("Indicador CCT: Cant=${state.cctQuantity} | Cal=${state.cctQuality} | Tiempo=${state.cctTime}")
                appendLine("Línea base: ${state.baselineNote} | Verificación: ${state.verificationMethod}")
                appendLine("Conexión Room: ${metrics.roomLogicalNodesCount} nodos lógicos · ${metrics.roomActiveIndicatorsCount}/${metrics.roomIndicatorsCount} indicadores activos")
            }
            "kit-int-eval" -> buildString {
                appendLine("Nivel;Tipo;Indicador CCT;Verificación;Modalidad (${state.evaluatorType})")
                appendLine("\"Fin\";\"Impacto ex post\";\"${state.finObjective}\";\"Estadística externa / estudio 12m\";\"Cuantitativa + cualitativa\"")
                appendLine("\"Propósito\";\"Resultado / Eficacia\";\"${state.cctQuantity} · ${state.cctQuality} · ${state.cctTime}\";\"${state.verificationMethod}\";\"Censo / escala + entrevistas\"")
                appendLine("\"Componentes\";\"Producto / Cobertura\";\"${state.components.joinToString(" | ")}\";\"Partes asistencia y actas\";\"Participativa + observación\"")
                appendLine("\"Actividades\";\"Eficiencia\";\"Presupuesto ${formatEuroInt(metrics.grandTotalBudget)} (${state.activityItems.size} tareas)\";\"Contabilidad analítica y facturas\";\"Monitoreo físico-financiero\"")
            }
            "kit-rec-pres" -> buildString {
                appendLine("PRESUPUESTO POR ACTIVIDADES - ${state.projectName}")
                appendLine("Resultado;Actividad;Unidad;Cantidad;Unitario EUR;Total EUR")
                state.activityItems.forEach {
                    appendLine("\"${it.resultGroup}\";\"${it.activity}\";\"${it.unit}\";${it.quantity};${it.unitCost};${it.totalCost}")
                }
                appendLine("TOTAL ACTIVIDADES;;;;;${metrics.totalActivitiesCost.roundToInt()}")
                appendLine()
                appendLine("RESUMEN ECONÓMICO Y COFINANCIACIÓN (${state.fundingMix.totalPct}%)")
                appendLine("RR.HH.: ${formatEuroInt(metrics.totalStaffCost)} | Materiales/Ayudas: ${formatEuroInt(metrics.totalMaterialsCost)} | Eval.: ${formatEuroInt(metrics.evaluationCost)}")
                appendLine("Indirectos (${state.indirectRatePct}%): ${formatEuroInt(metrics.indirectCosts)} | Imprevistos (${state.contingencyRatePct}%): ${formatEuroInt(metrics.contingencyCosts)}")
                appendLine("PRESUPUESTO TOTAL ATLAS: ${formatEuroInt(metrics.grandTotalBudget)}")
                appendLine("Conexión Finanzas Room: Subvenciones ${formatEuroInt(metrics.roomGrantsTotalAmount)} · Ejecutado ${formatEuroInt(metrics.roomExecutedExpensesTotal)}")
            }
            "kit-rec-esp" -> buildString {
                appendLine("=== CHECKLIST CONVOCATORIA PÚBLICA ESPAÑA (${state.projectName}) ===")
                appendLine("Completados: ${metrics.filingScore}/${SPANISH_FILING_CHECKLIST.size}")
                SPANISH_FILING_CHECKLIST.forEach { item ->
                    val ok = state.filingChecks[item.id] == true
                    appendLine("[${if (ok) "X" else " "}] ${item.area}: ${item.label}")
                }
            }
            "kit-mkt-plan" -> buildString {
                appendLine("=== MARKETING Y FUNDRAISING (${state.projectName}) ===")
                appendLine("Canales activos (${state.marketingChannels.size}): ${state.marketingChannels.joinToString("; ")}")
                appendLine("Auditoría visibilidad: ${metrics.visibilityScore}/3")
                appendLine("Socios recurrentes: ${state.recurringDonorsTarget} × ${formatEuroInt(state.averageMonthlyGift)}/mes = ${formatEuroInt(metrics.annualRecurringIncome)}/año")
                appendLine("Convenios RSC: ${state.corporateSponsorsCount} (${formatEuroInt(metrics.corporateIncome)}/año)")
                appendLine("Captación bruta: ${formatEuroInt(metrics.grossFundraising)} | Neta: ${formatEuroInt(metrics.netFundraising)} | ROI: ${String.format("%.1f", metrics.roiRatio)}x")
            }
            "kit-dir-gob" -> buildString {
                appendLine("=== DIRECCIÓN Y GOBERNANZA (${state.projectName}) ===")
                appendLine("Controles de gobernanza: ${metrics.governanceScore}/${GOVERNANCE_CHECKLIST_ITEMS.size}")
                appendLine("Controles seguridad RBAC/ISO en Senda: ${metrics.roomSecurityEnabledCount}/${metrics.roomSecurityTotalCount}")
                GOVERNANCE_CHECKLIST_ITEMS.forEach { item ->
                    val ok = state.governanceChecklist[item.id] == true
                    appendLine("[${if (ok) "X" else " "}] ${item.area}: ${item.label}")
                }
            }
            else -> buildString {
                appendLine("=== LABORATORIO I+D+i SOCIAL (${state.projectName}) ===")
                appendLine("Tipología Oslo: ${state.innovationType} · Madurez: ${state.innovationReadiness}/5")
                appendLine("Hipótesis: ${state.innovationHypothesis.ifBlank { "(Sin redactar)" }}")
                appendLine("Pilotos validados: ${metrics.validatedPilotsCount}/${state.innovationPilots.size} · Presupuesto activo: ${formatEuroInt(metrics.totalInnovationCost)}")
                state.innovationPilots.forEach { p ->
                    appendLine(" - [${p.status}] ${p.title} (${formatEuroInt(p.pilotCost)}) → ${p.validationMetric}")
                }
            }
        }
    }
}
