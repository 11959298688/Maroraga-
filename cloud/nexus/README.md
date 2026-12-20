# CORE052 — MAHORAGA CLOUD / NEXUS (pré-implantação)

Base: CORE051. Nenhum arquivo Android existente alterado. Projeto Supabase dedicado criado no plano Free, região São Paulo; migração aplicada, tabelas vazias, RLS e quatro políticas por tabela confirmadas, sem leitura anônima e sem alertas no advisor de segurança no momento da consulta. Não houve teste de login de usuários reais ou isolamento cruzado ponta a ponta. Não há inferência real validada. O gateway não foi publicado no Cloudflare.

## Ativação (somente Workers Free)
1. No Supabase, criar/convidar exclusivamente a conta autorizada, confirmar e-mail e obter seu UUID no painel Auth. Desabilitar cadastro público quando apropriado. Não copiar senha ou tokens para o GitHub.
2. No Cloudflare, conectar apenas este repositório e a branch core052-nexus-cloud. Diretório raiz: cloud/nexus. Configurar a opção de deploy manual primeiro e confirmar Workers Free. Nunca habilitar plano pago, modelos pagos ou gateway com cobrança.
3. Configurar `SUPABASE_PUBLISHABLE_KEY` (chave publicável, não service_role) e `OWNER_USER_ID` como secrets no Worker. O projeto URL já está configurado. O Worker usa o JWT da sessão do usuário e valida a identidade via Supabase Auth antes de acessar dados ou executar IA.
4. Habilitar URL do Worker (workers_dev=true ou domínio próprio já autorizado) somente depois desses passos. Confirmar que preview URLs continuam desabilitadas. Fazer deploy pelo painel ou Wrangler (ver documentação oficial e versão antes). Inicialmente ENABLE_INFERENCE=false. Confirmar endpoint de saúde, rotas negando usuários não autenticados e autorização real do dono; testar RLS com duas contas sintéticas em ambiente isolado, sem dados reais. Só após verificar plano Free e autenticação, ENABLE_INFERENCE=true.
5. Enviar uma consulta neutra de teste, por exemplo 2+2, com revisão da mensagem e consentimento de rede. Constatar resposta do modelo e consumo de cota. Sem retries/fallback pago. Se a cota grátis esgotar, retornar erro explícito. A limitação global gratuita é da Cloudflare, não há controle independente de orçamento no código. Se a conta estiver em plano pago, não ativar.
6. Conectar Android/desktop/web ao endpoint HTTPS aprovado. A próxima alteração Android deve usar sessão Supabase Auth com armazenamento seguro, validar hostname fixo, preservar cancelamento, ReviewPermit e RhPrivacyGate existentes. Nunca transportar conteúdo RH, captura, e-mail ou histórico não revisado. Não injetar credenciais em código ou APK. Não marcar conectado até resposta real.

## Contrato HTTP
Todos os endpoints privados exigem Authorization: Bearer <JWT de acesso do usuário autenticado>.
- GET /health: somente disponibilidade/configuração, não prova conexão/inferência.
- POST /v1/chat: JSON {text, reviewed_public:true, consent_network:true, context? , consent_context?:true}. Texto e contexto devem ser revisados individualmente. Resposta {response,provider,model,simulated:false}; não é pesquisa web. Nunca salva conversa automaticamente.
- GET /v1/library e GET /v1/memory: até 50 registros próprios.
- POST /v1/library: {title,body,source_url?,consent_store:true}; POST /v1/memory: {label,body,consent_store:true}.
- PATCH /v1/library/:id e /v1/memory/:id: mesmos campos, edição integral; DELETE nessas rotas solicita exclusão do registro próprio.
- O cliente deve recuperar e exibir trechos locais para revisão antes de compartilhá-los como context. Sem RAG automático, sem embeddings, sem arquivos, sem ações externas. Os textos ficam privados por RLS, mas não possuem criptografia ponta a ponta.
- Bloqueio RH por padrões é defesa parcial, não classificador de privacidade completo. O aplicativo mantém RH LOCK em isolamento e não deve chamar estas rotas com dados RH. Não importar biblioteca pessoal automaticamente. O cliente deve exigir consentimento explícito e permitir exportação/exclusão. RLS também protege a Data API direta, mas as verificações específicas do gateway não se aplicam a chamadas diretas.

## Testes
`node --test cloud/nexus/test/worker.test.mjs` a partir da raiz. Testes unitários com fetch e IA simulados. Não equivalem a teste real de Worker, Android, login ou inferência. Sem dependências Node externas. Não foi criado workflow de deploy automático.

Documentação: https://developers.cloudflare.com/workers-ai/configuration/bindings/ ; https://developers.cloudflare.com/workers-ai/platform/pricing/ ; https://supabase.com/docs/guides/database/postgres/row-level-security
