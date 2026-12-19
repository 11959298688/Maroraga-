# CORE043 — transporte de inferência local (candidato de código)
Data: 18/12/2026. Base: MAHORAGA_Core042_candidate.zip, 170058 bytes,
SHA-256 be021e7829813b3294bbb38ef8e214f0e0ab4e2432255c7c16fa9a19bf202764.
As correções PackageInfo.REQUESTED_PERMISSION_GRANTED e HomeScreen(onOpen = onOpen)
estão presentes na base e foram preservadas. O identificador Gradle continua 0.25-build-alpha:
CORE043 é revisão de código, não um APK 0.43 validado.

## Entrega
- Chat principal: botão de serviço local explícito, revisão do texto/contexto,
  pedido via loopback fixo, cancelamento do cliente, erro útil, resposta no histórico
  da sessão e leitura por TTS opcional já existente. A transcrição de voz pode preencher
  o mesmo campo; nenhuma execução automática.
- NEXUS: salvar e remover token local no KeyVault; credenciais e seleção de
  provedores remotos existentes preservadas. Não confundir token local com chave de API.
- LocalEngine: POST /v1/chat/completions, alias mahoraga, até 512 tokens de saída,
  timeout, resposta limitada, sem proxy/redirect nem fallback para a nuvem.
  Exige token de 32–128 caracteres URL-safe e aprovação individual.
- Cliente independente PC em tools/local_engine.py (biblioteca padrão Python);
  verifica identidade SHA-256 de arquivo GGUF quando fornecido hash esperado confiável.
  Não baixa ou executa modelos automaticamente.
- Não inclui código/pesos de modelos, llama-server, API paga, servidor público,
  pareamento PC/Android por LAN, fusão de pesos nem treinamento real.

## Como experimentar no PC (Windows ou Linux)
1. Instale manualmente uma versão compatível de llama.cpp de fonte oficial
   (https://github.com/ggml-org/llama.cpp). Escolha um GGUF de origem e licença verificadas,
   compatível com RAM/VRAM. Não há modelo escolhido ou baixado neste candidato.
2. Se a fonte publicar um SHA-256 verificável, execute
   `python tools/local_engine.py verify caminho/modelo.gguf HASH_OFICIAL`.
   O verificador verifica magic GGUF e hash, não comprova segurança ou qualidade.
3. Crie um token aleatório local (por exemplo, `python -c "import secrets; print(secrets.token_urlsafe(32))"`).
   Guarde o token em arquivo privado acessível apenas ao usuário local, sem versionar.
4. Inicie o servidor usando os argumentos suportados pela versão que instalou:
   `llama-server -m caminho/modelo.gguf --host 127.0.0.1 --port 8080 --alias mahoraga --api-key-file caminho/token.txt`.
   Verifique os parâmetros na documentação do release e não exponha o serviço em 0.0.0.0.
5. Execute `python tools/local_engine.py chat` e digite o token quando solicitado,
   depois envie um texto de teste público e confirme o envio.
   O cliente não persiste o token nem o histórico. Ctrl+C interrompe o cliente,
   não garante cancelamento do processamento do motor.
6. Android: somente se um servidor compatível estiver rodando no próprio dispositivo
   em 127.0.0.1:8080, salve o token no NEXUS e use Enviar ao motor local no chat.
   O servidor no PC NÃO fica acessível pelo localhost Android.
   Este candidato não oferece instalação Android do motor, nem transporte LAN.
   A configuração de rede concede HTTP apenas ao loopback numérico; outros destinos
   permanecem sujeitos a HTTPS e às regras existentes.

## Segurança e limitações
O loopback limita o destino do aplicativo, mas não autentica o programa que escuta
a porta, nem impede que esse programa encaminhe ou registre texto. O token autentica
o cliente para o servidor, não atesta servidor/modelo. Use um processo próprio confiável.
Nunca envie dados RH, pessoais, chaves, capturas, e-mails ou memória privada.
O filtro textual é complementar, não uma garantia de identificação semântica.
Nenhum módulo RH foi modificado, nenhuma ação real ou registro fictício foi enviado.
O cliente não executa ações sugeridas pelo modelo. Não confundir respostas de fixture
com inferência, nem verificação de hash com auditoria de licença.
Continuam pendentes: backend local nativo integrado, escolha/benchmark de pesos,
instalação e execução Android real, unificação final de roteadores, persistência
de sessões, motor de vídeo generativo, teste de conexão do app e novo APK.
O transporte remoto existente não foi reescrito. Não há alteração de assinatura,
cobrança, serviço externo, workflow, versionCode ou publicação GitHub nesta revisão.

## Referências técnicas
- https://github.com/ggml-org/llama.cpp/tree/master/tools/server
- https://developer.android.com/privacy-and-security/security-config
Documentação consultada via Context7 e pesquisa pública. Versão do servidor
não fixada porque binário/pesos não foram instalados; fixar release, licença e
hash antes de qualquer distribuição ou benchmark.
