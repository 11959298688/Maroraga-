# MAHORAGA Desktop · Beta de módulos

Execute `iniciar-windows.bat` na raiz. Pressione Enter para regras locais; não é necessário contratar APIs. Para o motor local, consulte NEXUS e a documentação existente.

- Voz: botão Voz abre ditado em português, com processamento no dispositivo quando suportado. Download de idioma opcional sob confirmação. Alternativa do navegador potencialmente remota somente sob consentimento por sessão; também é possível usar Win+H por escolha do usuário. Nenhuma transcrição é enviada automaticamente. Ouvir lê a última resposta com voz portuguesa local, se disponível.
- Conversas: botão Salvar conversa registra o texto explicitamente no navegador; histórico apenas para leitura.
- Biblioteca, memória, rotina, pesquisa, trabalho, estudos, estúdio e laboratório: registros manuais locais com busca e exclusão. Rotina permite marcar conclusão. Pesquisa procura na biblioteca local; não consulta internet.
- Registros não criptografados no localStorage da origem localhost, não sincronizados. Não salvar dados pessoais sensíveis, RH, credenciais ou segredos. Limite de 100 registros por módulo. Memória/biblioteca não são injetadas automaticamente no chat.
- Guardian: diagnóstico limitado à interface. Modo discreto oculta o conteúdo do chat na tela, não fornece bloqueio de segurança. Passeio, controle Windows, Bluetooth, OCR, SOS, geração multimídia e sincronização permanecem prévias/planejados.
- NEXUS: motor local preservado; APIs online e Cloudflare/Supabase ainda não conectadas ao desktop.

Validação local: 10 testes JavaScript (6 anteriores + 4 beta) e 12 Python HTTP/fixtures aprovados. IDs HTML/JS conferidos. Não houve teste físico de microfone, voz, modelo generativo ou navegador Windows nesta revisão; compatibilidade depende do navegador e do sistema. Nenhuma chamada paga ou deploy Cloudflare.
