# Etapa 3 — Interface e GHOST MODE

Código Android não compilado. Canvas Compose e View Canvas nativo compartilham estados via StateFlow no mesmo processo. O overlay usa 30 fps aproximados apenas durante estados animados; não há medição de bateria. ADAPT é uma rotação única, sem áudio. A roda não executa ações em outros apps. Os cartões abrem telas de preparação, não serviços reais.

## Teste manual
1. Instale Android Studio: https://developer.android.com/studio. Extraia o ZIP e abra a pasta que contém settings.gradle.kts.
2. Configure JDK 17, SDK 35 e Gradle 8.9. Se necessário, gere o wrapper com `gradle wrapper --gradle-version 8.9` usando Gradle instalado. Sincronize.
3. Device Manager: crie um Pixel API 35. Execute app pelo Run.
4. Confira saudação e cinco cartões; toque em cada cartão e volte ao início.
5. Em Lab, selecione os seis estados; confirme que repouso e erro não giram, e adaptação gira uma vez.
6. Em Configurações, autorize sobreposição, volte ao app e ative a roda. Autorize notificações se desejar. Arraste e toque na roda; pare pela notificação ou pelo app. Verifique revogação da permissão e rotação da tela. A abertura de Activity pelo overlay depende das restrições do Android.
7. Execute `gradle testDebugUnitTest` e `gradle connectedDebugAndroidTest` com emulador ligado. Se tiver wrapper, use ./gradlew.

## Limites
Sem SDK/Gradle/ADB no ambiente de geração. Não há APK, medição de energia, validação nativa, som metálico ou integração real de pesquisa. Permissões e serviços anteriores preservados. Serviço não reinicia automaticamente. FGS specialUse pode exigir revisão para distribuição na Play Store. Overlay não contorna telas protegidas. O posicionamento após rotação ainda precisa de teste.
