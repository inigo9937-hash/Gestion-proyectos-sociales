package com.example.data

object SeedData {
    /**
     * Technical security checklist definitions from Specification Section 9 (all unchecked by default).
     * Zero sample organizations, projects, indicators, forms, grants, or records are pre-filled.
     */
    fun securityControls(): List<SecurityControlEntity> = listOf(
        SecurityControlEntity("sec_9_1_tls", "9.1 Cifrado", "TLS 1.3", "TLS 1.3 en tránsito y HSTS", "Certificados automatizados y mínimo TLS 1.2.", "Seguridad", "Certificado / Config", false),
        SecurityControlEntity("sec_9_1_e2e", "9.1 Cifrado", "AES-256 + E2EE", "Cifrado en reposo y de campo para PII", "Identidad separada en tabla de enlace; buzón E2EE para denuncias.", "Seguridad", "KMS / SQLCipher", false),
        SecurityControlEntity("sec_9_2_mfa", "9.2 Autenticación", "MFA / Argon2id", "MFA obligatorio (FIDO2/TOTP) + acceso baja fricción", "SSO OIDC/SAML para equipo y acceso seudónimo para participantes.", "Administración", "Logs MFA", false),
        SecurityControlEntity("sec_9_3_rbac", "9.3 RBAC", "Mínimo Privilegio", "RBAC por organización, proyecto, zona y separación de funciones", "Quien registra no aprueba; aislamiento multi-organización probado.", "Administración", "Matriz permisos", false),
        SecurityControlEntity("sec_9_4_audit", "9.4 Auditoría", "Solo Agregado", "Registros inmutables sin PII y alertas de acceso masivo", "Incluye acceso visible para la persona sobre quién vio sus datos.", "Protección de datos", "Bitácora inmutable", false),
        SecurityControlEntity("sec_9_5_deploy", "9.5 Despliegue", "Local / Nube", "Criterios de residencia, claves CMEK y copias 3-2-1", "Entornos separados (dev/test/prod) y pruebas de restauración.", "Operaciones", "Plan DRP 3-2-1", false),
        SecurityControlEntity("sec_9_6_gdpr", "9.6 Cumplimiento", "RGPD / GDPR", "Base legítima, minimización, derechos ARCO y brechas 72h", "Evaluación de impacto (EIPD) y privacidad desde el diseño.", "Protección de datos", "EIPD + Contratos", false),
        SecurityControlEntity("sec_9_6_iso", "9.6 Cumplimiento", "ISO 27001 / SOC 2", "SGSI (ISO 27001) y controles SOC 2 Type II si aplica", "HIPAA o normativa local de salud solo cuando se traten datos clínicos.", "Dirección", "Certificado / SoA", false),
        SecurityControlEntity("sec_9_7_inc", "9.7 Incidentes", "Proveedores + IRP", "Clasificación de datos, anonimización y plan de incidentes", "Simulacros anuales, pentesting y capacitación de campo.", "Protección de datos", "Acta simulacro", false),
    )
}
