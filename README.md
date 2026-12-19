# MAHORAGA AI v0.3 — código inicial
## Importação
1. Instale Android Studio com SDK 35, Platform Tools, Emulator e JDK 17.
2. Extraia o ZIP. Abra a pasta MAHORAGA_Android_v03 pelo menu File > Open.
3. Este pacote não inclui o Gradle Wrapper binário. Use Gradle 8.9 instalado localmente para executar `gradle wrapper --gradle-version 8.9` na raiz; depois sincronize. Alternativamente configure Gradle local 8.9 no IDE.
4. Em Settings > Build Tools > Gradle selecione JDK 17. Sincronize dependências (internet necessária).
5. Device Manager > Create device > Pixel > imagem API 35 > Finish. Inicie o emulador e clique Run app.
6. Configurações do app > Autorizar acessibilidade > MAHORAGA > ativar. Leia o aviso. Em Lab, verifique serviço, leitura, clique, Home/Voltar/Recentes, volume e brilho local. Revogue o acesso após testar.
7. Para aparelho físico: habilite depuração USB, autorize seu computador e selecione o dispositivo. Não contorne restrições de instalação/acessibilidade do Android.
## Limites
Código-fonte inicial, não compilado neste ambiente. Sem APK. Roda Canvas com estados manuais, sem áudio metálico. Acessibilidade usa APIs reais mas leitura/clique/gesto limitados ao próprio app; ações globais são explícitas. O retorno de dispatchGesture indica aceitação, não conclusão. Room possui schema/DAO, ainda não conectado à UI; DataStore guarda perfil e último procedimento de teste. Sem voz real, overlay, foreground service, IA externa, OCR, antivírus ou automação RH. Nenhuma permissão futura é solicitada prematuramente. Os dez testes Python originais estão em legacy e não validam o Android. Brilho altera apenas a janela. O botão de clique pode precisar de ajuste conforme a árvore semântica Compose. Não publicar dados pessoais.

## v0.4
Consulte docs/AUDITORIA.md, docs/VALIDACAO.txt e docs/TREINAMENTO.md. O texto acima descreve v0.3. Novos módulos são código não compilado. Voz manual, overlay estático arrastável, OCR sem UI, NEXUS sem APIs reais. Nenhum APK.

## v0.6 — Etapa 3
Veja docs/ETAPA3.md para instalação e testes da interface e overlay.

## v0.7 — Voz
Veja [ETAPA4](docs/ETAPA4.md). Sessão de voz nativa ainda não validada.

## v0.8
Veja docs/ETAPA5.md para NEXUS, configuração e limitações.

## v0.9
GUARDIAN e revisão NEXUS: docs/ETAPA6.md.

FIELD 4: docs/FIELD4.md; SOS manual, eventos locais e discrição.

## v0.14
Revisão RH LOCK isolada: docs/RH_LOCK.md.

## CORE048 — candidato consolidado (19/12/2026)
Entrada atual: [docs/CORE048.md](docs/CORE048.md). Leia a situação atual antes das notas históricas acima.
CORE048 é identificador de revisão, não versão de APK instalada. Inclui o CORE044 e os 17
arquivos recuperados da branch core044-multiplataforma, ferramentas locais opcionais,
regressões do chat/ponte, privacidade de voz do chat e CI candidata. Não requer reinstalar
o Android; nenhum novo APK foi produzido. Não publique nem inicie APIs pagas sem autorização.
