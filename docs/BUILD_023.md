# Compilação 0.23
Base v0.22, incluindo laboratório RH isolado. Arquivos ZIP históricos permanecem no pacote original v0.22, não neste pacote leve. Nenhum módulo de código removido.
## GitHub Actions
Crie repositório privado, revise os arquivos para remover segredos e dados pessoais antes de publicar. Extraia o pacote, envie seu conteúdo incluindo .github/workflows/android.yml. Em Actions > Android debug build > Run workflow, aguarde o resultado. Se falhar, copie o primeiro erro e o log. Se passar, baixe mahoraga-debug em Artifacts e extraia os APKs. O APK do laboratório RH é separado. Não use dados reais nele.
## Local
JDK 17, SDK 35, Gradle 8.9. Execute gradle :app:assembleDebug :app:testDebugUnitTest :rh-isolated:assembleDebug --stacktrace. Instale app/build/outputs/apk/debug/app-debug.apk com adb install -r ou Android Studio. Autorize instalação de fonte desconhecida apenas se necessário e revogue depois.
## Limites
Não houve compilação: Gradle/SDK ausentes e DNS de services.gradle.org falhou. Workflow não executado. RH LOCK preservado, isolamento global não auditado. Sem integração real TOTVS. Não é versão final.
