# EVOLUTION v0.5 — Etapa 2

Base: v0.4, preservada integralmente em legacy_v04.zip. O banco EvolutionDatabase é separado de MemoryDb para não apagar nem migrar dados existentes sem teste. Não há importação automática dos registros antigos. DataStore mantém as chaves antigas; voz, tom, descanso (minutos desde meia-noite, padrão provisório 08:00–16:00) e IA preferida são locais. Preferência de IA não significa conexão. Não armazenar credenciais, biometria ou conteúdo sensível em texto aberto.

Cinco entidades, cinco DAOs e cinco repositórios com operações de consulta, gravação e exclusão. Procedimentos possuem indicador simulado e sucesso; reutilização exige correspondência do ambiente. A gravação ainda não está conectada ao executor ou à UI. Os testes JUnit usam DAOs falsos, não SQLite real. Para executar: no Android Studio, sincronizar e executar `gradle :app:testDebugUnitTest` com Gradle 8.9 e SDK 35. Testes Room instrumentados e migração/importação de registros antigos ficam pendentes.

Classificação: código Kotlin novo NÃO TESTADO; exercícios e verificações Python SIMULADOS; integração da memória ao executor, criptografia e testes reais PLANEJADOS. Nenhum acesso ao Meu RH real. Nenhuma compilação Android realizada. Os exercícios herdados da v0.4 usam resultados fictícios e verificações genéricas, não emulação de aplicativos.
