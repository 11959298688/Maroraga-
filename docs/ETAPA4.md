# SACRED SUMMON — v0.7

Código Android não compilado. Sessão de voz única, iniciada pela Activity visível; não é detector de palavra-chave permanente. O reconhecimento pode usar rede apesar da preferência offline, dependendo do provedor Android. Não grava áudio ou transcrições em arquivos. A resposta é local e fixa por tom, não é uma conversa com IA externa. Pitch 0,78 não garante voz masculina: o motor TTS instalado determina o timbre. Bluetooth API 31+ tenta selecionar dispositivo de comunicação SCO/BLE; o motor de reconhecimento/TTS pode usar outra rota. Android 8–11 usa rota padrão do sistema. Não há garantia de funcionamento com tela bloqueada.

## Teste
1. Extraia o ZIP e abra a pasta MAHORAGA_Android_v07 no Android Studio. Use JDK 17, SDK 35, Gradle 8.9. Gere wrapper com `gradle wrapper --gradle-version 8.9` se necessário.
2. Sincronize, execute `gradle :app:testDebugUnitTest :app:assembleDebug`. Instale pelo Run em celular com depuração USB autorizada.
3. Em Configurações, autorize notificações e microfone ao iniciar a sessão. Para Bluetooth, conecte o fone pelo Android e autorize dispositivos próximos antes de iniciar.
4. Escolha Marquês ou Natural e um tom. Toque Ouvir comando agora, diga Mahoraga ou Tesouro sagrado, Mahoraga. Confira roda, resposta e encerramento da notificação.
5. Repita com frase sem invocação, microfone negado, fone desconectado, modo avião e botão Parar voz. Confirme que não há captura após encerrar. Verifique saída e entrada de áudio no fone físico.
6. Instale/seleciona voz pt-BR masculina no motor de síntese do Android, se disponível. Ajuste o motor nas configurações do aparelho.

## Validação
6 verificações Kotlin/JVM do parser e personalidade executadas; JUnit escrito mas não executado. Gradle/SDK/ADB ausentes. Nenhum APK gerado. Sem teste real de microfone, TTS, Bluetooth ou serviço Android. Versão v0.6 preservada integralmente no ZIP legado.
