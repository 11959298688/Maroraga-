# CORE048 — evidências de CI verificadas em 19/12/2026
Este registro complementa o relatório histórico CORE048.md sem reescrevê-lo. A referência validada é o commit 3e23b97c689b53bf088609d0500b5f1e62e99931 na branch core048-validacao, dois commits à frente de core044-multiplataforma. A main não foi modificada.

## Resultado Android
- https://github.com/11959298688/Maroraga-/actions/runs/50497135415 — execução 2, sucesso, job 155812195353.
- Ubuntu 24.04, Java 17, Gradle 8.9, SDK 35. Build successful em 44s.
- :app:assembleDebug e :app:testDebugUnitTest aprovados; :rh-isolated:assembleDebug aprovado; :rh-isolated:testDebugUnitTest NO-SOURCE (sem teste JUnit próprio, não contar como testes executados).
- RH LOCK preflight, inspeção do manifesto fonte e empacotado e inventário APK aprovados. Manifesto isolado sem permissões; não constitui prova de isolamento dinâmico ou instalação. Nenhum RH real acessado.
- Ambos APKs passaram apksigner (APK Signature Scheme v2, assinatura debug).
- Última correção já presente: R8 reduz classes de runtime não utilizadas do APK isolado; gate de inventário mantido. Não foi necessário alterar código/relaxar proteção.
- app versionName ainda 0.25-build-alpha, versionCode 25; CORE048 identifica código, não número exibido. Compatibilidade de atualização com APK anterior não verificada; não desinstalar sem backup.

## Artefatos ativos
- APKs e verificação: https://github.com/11959298688/Maroraga-/actions/runs/50497135415/artifacts/17313691637 (58.242.507 bytes; expira 19/03/2027).
- Relatório de testes: https://github.com/11959298688/Maroraga-/actions/runs/50497135415/artifacts/17313691642
- SHA-256 reportado pelo CI:
  - app-debug.apk: db766b5991134158484b6536dac3241d513199e097512578c744fc1e737cfa38
  - rh-isolated-debug.apk: 7130da9c7863da8e2093574a2e4e6aad0f185071352a9a1f31f703c4d63a293d
  - ZIP mahoraga-debug: 65def867e656cdf9c9ba4f43fc1eda9e91ff1316e1ab103f23886bc644b6b9fd
Hashes lidos dos logs; bytes não baixados ou verificados independentemente nesta revisão.

## Multiplataforma e próximos gates
- https://github.com/11959298688/Maroraga-/actions/runs/50497135438 — sucesso Windows e Ubuntu. Testes Python, Node e sintaxe JS executados; não instalação PWA/desktop, nem inferência real.
- Android LocalEngine aponta somente para 127.0.0.1:8080, alias mahoraga, token no KeyVault. Sem runtime/pesos instalados, a IA não está funcionando por si só. Chat exige aprovação para consultas; busca Google apenas abre navegador, não lê resultados.
- Próximo gate: instalar APK debug em dispositivo de teste autorizado, confirmar inicialização e modo offline, testar voz local e cancelamento, validar motor real autorizado com casos sintéticos PT-BR e registrar desempenho. Sem RH, sem dados pessoais, sem chamadas pagas, sem download de pesos não autorizado. Não indicar substituição definitiva da versão instalada.
- Esta branch de evidências é somente documental; a branch de validação permanece no commit já aprovado. Nenhum novo CI solicitado.
