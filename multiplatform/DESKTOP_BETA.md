# MAHORAGA Desktop · Beta de módulos

Execute `iniciar-windows.bat` na raiz. Pressione Enter para regras locais; não é necessário contratar APIs. Para o motor local, consulte NEXUS e a documentação existente.

- Voz: botão Voz abre ditado em português, com processamento no dispositivo quando suportado. Download de idioma opcional sob confirmação. Alternativa do navegador potencialmente remota somente sob consentimento por sessão; também é possível usar Win+H por escolha do usuário. Nenhuma transcrição é enviada automaticamente. Ouvir lê a última resposta com voz portuguesa local, se disponível.
- Conversas: botão Salvar conversa registra o texto explicitamente no navegador; histórico apenas para leitura.
- Biblioteca, memória, rotina, pesquisa, trabalho, estudos, estúdio e laboratório: registros manuais locais com busca e exclusão. Rotina permite marcar conclusão. Pesquisa procura na biblioteca local; não consulta internet.
- Registros não criptografados no localStorage da origem localhost, não sincronizados. Não salvar dados pessoais sensíveis, RH, credenciais ou segredos. Limite de 100 registros por módulo. Memória/biblioteca não são injetadas automaticamente no chat.
- Guardian: diagnóstico limitado à interface. Modo discreto oculta o conteúdo do chat na tela, não fornece bloqueio de segurança. Passeio, controle Windows, Bluetooth, OCR, SOS, geração multimídia e sincronização permanecem prévias/planejados.
- NEXUS: motor local preservado; APIs online e Cloudflare/Supabase ainda não conectadas ao desktop.

Validação local: 10 testes JavaScript (6 anteriores + 4 beta) e 12 Python HTTP/fixtures aprovados. IDs HTML/JS conferidos. Não houve teste físico de microfone, voz, modelo generativo ou navegador Windows nesta revisão; compatibilidade depende do navegador e do sistema. Nenhuma chamada paga ou deploy Cloudflare.

## Workspace de conversas
A barra lateral agora exibe os chats atuais, com busca, título automático a partir da primeira mensagem, seleção, renomeação e exclusão. A central de ferramentas contém os módulos existentes e o arquivo manual separado. Os rascunhos e o contexto opcional são preservados ao alternar chats na sessão, mas não persistidos. O histórico visual não é enviado automaticamente ao motor, que mantém o contrato de autorização por mensagem. Alternar de conversa cancela a consulta no cliente e impede que respostas atrasadas entrem em outro chat.
Por padrão os chats ficam apenas na sessão. Para recuperar depois de fechar o navegador, ative “Salvar histórico neste PC” e confirme: armazenamento local não criptografado, limitado a 100 chats e 200 mensagens por chat na cópia persistida, não sincronizado. Não inclua dados sensíveis. Desativar apaga a cópia persistida sob confirmação, não as conversas ainda na sessão. Chats antigos arquivados ficam acessíveis na central como “Arquivo manual”; não são convertidos automaticamente.
Validação: 17 testes JavaScript e 12 Python aprovados; navegador físico e aparência não revalidados nesta revisão.

## Studio UI — revisão visual
Referências conceituais de organização: LibreChat (https://github.com/LibreChat-AI/LibreChat) e Chatbot UI (https://github.com/mckaywrigley/chatbot-ui). Nenhum código, design ou asset desses projetos foi copiado; a identidade e a implementação HTML/CSS são próprias do Mahoraga. A nova tela tem painel de boas-vindas, acessos rápidos, contraste e tipografia reforçados, cartões de ferramentas com descrições, avatar na resposta, compositor compacto e botão de retorno do modo discreto. Histórico, chave de armazenamento, autenticação do motor e consentimentos foram preservados.
17 testes JavaScript + 12 Python HTTP/fixtures passaram. HTML e referências de IDs verificados. Não foi possível renderizar no Chromium local (executável indisponível); validação visual no Windows permanece pendente.

## Chat Controls — revisão de gerenciamento
Cada conversa na barra lateral tem lápis (renomear) e × (excluir), sem depender de ações distantes no cabeçalho. As confirmações são diálogos do aplicativo. “Limpar conversas” apaga todos os chats da sessão e do armazenamento local, incluindo as cópias arquivadas manualmente; biblioteca, memória, rotina e demais registros são mantidos. Feche outras abas do Mahoraga antes de limpar. A atualização não apaga nada automaticamente: o usuário confirma no próprio PC.
Em cada mensagem do usuário, “Editar” permite revisar o texto, remover a versão anterior e o restante daquela conversa a partir desse ponto e voltar ao campo de digitação. Não envia automaticamente nem mantém o contexto antigo. O botão Enviar continua sujeito às autorizações do motor. Se a gravação de uma exclusão/edição falhar, a conversa é mantida e um erro é mostrado. A limpeza geral pode indicar falha separada nas cópias arquivadas.
Referência conceitual adicional: Jan (https://github.com/janhq/jan), aplicativo desktop local. Nenhum código externo incorporado. Cabeçalho e botões ajustados para evitar recortes. 21 testes JS + 12 Python aprovados; HTML e IDs verificados. Navegador Windows e microfone não foram retestados nesta revisão.
