# Core 041 — autorização explícita
Base: Core040, SHA256: 9c99a2a85ad335e400d386803587093e1299fd7e768926350ba0762dcd073491
Alteração: distingue modo local, bloqueio RH, autorização incompleta e consulta online. Mantém rascunho quando rejeitado; não chama provedor nesse caminho.
Teste JVM: 10 verificações aprovadas. Sem teste Compose/Android, sem API real. Filtro RH textual não é garantia DLP.
Aplicação: extrair patch sobre cópia da v0.40; manter workflow e módulos. Executar CI existente antes de distribuir. Não altera versionCode.
