# SACRED UI 1 — v0.17
Base: v0.16. Nova home responsiva (720 dp de largura disponível), roda Canvas com oito pontas, gradiente metálico, anéis e energia ciano. Estados e WheelBus anteriores mantidos. Cartões Trabalho/Estudos/Pesquisa/Rotina/Estúdio ainda encaminham às telas provisórias existentes. FIELD, NEXUS, GUARDIAN, Lab e configurações permanecem acessíveis. Overlay anterior não redesenhado. Nenhuma integração RH nova.

## Importação
Extraia ZIP, abra a raiz no Android Studio, JDK 17, SDK 35. Com Gradle instalado execute `gradle wrapper --gradle-version 8.9`, depois `gradlew.bat assembleDebug` no Windows. APK esperado em app/build/outputs/apk/debug/app-debug.apk. Instale via Android Studio Run ou adb install -r. Não há APK compilado neste pacote.

## Validação
Testar em celular e tablet/rotação; conferir os cinco cartões, FIELD e os quatro atalhos. No Lab, selecionar cada um dos seis estados da roda e voltar à home. Conferir legibilidade e ausência de recortes. Testar overlay antigo separadamente. Nenhum teste Android executado neste ambiente. Visual Canvas estilizado, não reprodução 3D fotográfica. Nenhum indicador de conexão ou taxa de aprendizado fictício foi inserido. RH LOCK continua obrigatório; não acessar TOTVS nem criar/enviar registros.
