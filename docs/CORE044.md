# CORE044 — MAHORAGA MULTIPLATAFORMA
18/12/2026. Base CORE043 íntegra: 162361 bytes,
SHA-256 3aa7c00b3edbec65eebe4851ef811fd652276727126af79e0bbf2e5fa85aee6c.

## O que mudou
O aplicativo Android anterior foi preservado, incluindo todo RH LOCK. Esta revisão
adiciona um cliente Web responsivo e instalável (PWA), um servidor Python de uso
estritamente local no Windows/Linux e scripts de inicialização. Reutiliza a implementação
local_engine.py da CORE043; não inclui pesos nem executável de IA. As interfaces Android
e Web usam o mesmo protocolo llama.cpp, mas ainda não compartilham banco de dados nem sessão.
A versão Android interna continua inalterada; não há novo APK.

### Windows
1. Extraia todo o ZIP ou clone o repositório quando o conteúdo estiver publicado.
2. Instale Python 3.10+ (https://www.python.org/downloads/).
3. Abra iniciar-windows.bat. Pressione Enter para usar regras offline sem IA.
4. O navegador abre em http://127.0.0.1:8765/. Se não abrir, navegue manualmente.
5. Para criar atalho/aplicativo, use a instalação de site/PWA do navegador compatível.
   Não é um EXE, MSI ou instalador assinado; o servidor deve continuar executando.

### Linux
1. Instale Python 3.10+. No terminal, entre na pasta extraída.
2. Execute `sh iniciar-linux.sh`. Pressione Enter para o modo offline.
3. Abra http://127.0.0.1:8765/. Para não abrir navegador automaticamente:
   `sh iniciar-linux.sh --no-browser --offline`.

### Ativar IA no PC
Siga docs/CORE043.md para instalar um llama-server confiável com modelo GGUF autorizado
em 127.0.0.1:8080, alias mahoraga e token de 32–128 caracteres URL-safe.
Ao executar o programa, digite o token interativamente (não será exibido nem persistido).
A interface detecta se o token está configurado, NÃO se a inferência funciona.
A primeira consulta autorizada verifica de fato a resposta do serviço; não há
atestado de identidade do modelo. Remova o token encerrando o processo e reiniciando
sem token. Cada consulta exige consentimento e permite contexto público opcional.
O cliente pode interromper a espera; não garante cancelamento do trabalho do servidor.

### Android e navegador no celular
- Android nativo continua no módulo app com funcionalidades anteriores. A ponte PC
  não é acessível por localhost do celular. Não existe conexão LAN ou Internet neste build.
- A mesma interface Web funciona em navegador com layout responsivo. Para abrir de
  outro dispositivo, publique a PWA estática em HTTPS (veja abaixo). A interface pode
  ser instalada por navegador compatível, sem acesso nativo a sensores/overlay/RH.
- Navegadores públicos funcionam apenas com regras locais e modelos de planejamento;
  uma interface pública não tem acesso ao modelo de IA do seu computador.
- Não há sincronização, contas, acesso a GPU remota ou inferência na página pública.
  Futuro: backend privado autenticado e HTTPS, com consentimento e análise de custos.

### GitHub Pages (publicação online estática)
Repositório: https://github.com/11959298688/Maroraga-
A tentativa de criar branch core044-multiplataforma via integração GitHub retornou
HTTP 403 Resource not accessible by integration. Nenhum commit ou link público novo
foi criado/validado.
1. Quando houver permissão de escrita, adicione arquivos do patch CORE044 sobre a
   base CORE043, ou importe o projeto completo preservando os módulos Android e RH.
2. Em Settings > Pages > Build and deployment > Source, selecione GitHub Actions.
3. Em Actions, execute Publish Mahoraga Web (static only), criado em
   .github/workflows/mahoraga-pages.yml. A saída do deployment fornece o endereço real.
   A configuração de Pages pode substituir um site já publicado no repositório:
   revise o site existente e escolha um novo repositório se for preciso preservá-lo.
4. Abra esse endereço no celular ou PC, instale se o navegador disponibilizar.
   O workflow publica APENAS multiplatform/web, não o backend nem o projeto Android.
   Nunca inclua tokens, credenciais ou dados privados no GitHub.
5. O workflow multiplatform.yml testa Windows e Ubuntu quando executado no GitHub.
   Não foi executado no GitHub nesta revisão.

## Privacidade e segurança
O servidor desktop usa somente 127.0.0.1:8765, valida Host e Origin, não oferece CORS,
restringe arquivos e dados de entrada, não grava conversas e não registra pedidos.
A PWA guarda apenas arquivos estáticos no cache, não tokens nem histórico;
conversas ficam na memória da aba e podem ser apagadas com Nova conversa.
O modo público não chama API local ou externa. O modo local utiliza o contrato
HTTP da CORE043, sem redirecionamento, proxy ou fallback externo. Não exponha as
portas 8765/8080 à rede. O token não autentica a identidade do motor servidor.
Não envie dados pessoais, RH, capturas, chaves ou memória privada. O bloqueio textual
é complementar; RH LOCK absoluto permanece. Nenhuma ação externa é executada.
A aplicação Web não possui acesso aos bancos, arquivos Android ou RH.

Referências: https://docs.github.com/pt/pages/getting-started-with-github-pages/configuring-a-publishing-source-for-your-github-pages-site
https://developer.mozilla.org/en-US/docs/Web/Progressive_web_apps/Guides/Making_PWAs_installable

## Verificação adicional do GitHub
A leitura pública via navegador confirmou que o repositório ainda contém o diretório
v0.23, o ZIP v0.23 e workflows anteriores; a sessão Web está desconectada. Não houve
upload. Para não sobrescrever Android ao importar a edição desktop independente,
extraia o ZIP de desktop em uma pasta separada e publique primeiro em branch de revisão.
