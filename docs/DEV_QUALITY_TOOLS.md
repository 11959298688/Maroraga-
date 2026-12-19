# MAHORAGA — ferramentas externas de desenvolvimento e qualidade

Pesquisa de 19/12/2026. Status: candidatos avaliados em documentação pública, não instalados nem executados nesta rodada. Não são dependências do aplicativo final. Não substituir módulos existentes.

## Ordem recomendada

| Ferramenta / repositório oficial | Uso | Ambiente |
| --- | --- | --- |
| [Promptfoo](https://github.com/promptfoo/promptfoo) | Avaliar respostas, prompts, ferramentas e regressões de IA | Laboratório local com fixtures sintéticas |
| [Gradle Actions](https://github.com/gradle/actions) | Acelerar builds Gradle, preservar Java 17/Gradle 8.9 aprovados | CI, após confirmar orçamento e compatibilidade |
| [Android Emulator Runner](https://github.com/ReactiveCircus/android-emulator-runner) | Testes instrumentados em emulador; não equivale a teste em aparelho físico | CI/sandbox, sob condições de execução compatíveis |
| [Gitleaks](https://github.com/gitleaks/gitleaks) | Detectar possíveis credenciais expostas no código/histórico | Local, relatórios redigidos |
| [Semgrep](https://github.com/semgrep/semgrep) | Análise estática e padrões de segurança | Preferir CLI local, regras revisadas |
| [detekt](https://github.com/detekt/detekt) | Qualidade de Kotlin | Build/teste, sem alterar produto |
| [Ruff](https://github.com/astral-sh/ruff) | Lint/format Python | Verificação local, sem reformatar tudo automaticamente |
| [Playwright](https://github.com/microsoft/playwright) | Testes da PWA e Web em navegadores | Sandbox; fixtures e domínios autorizados |
| [Dependabot](https://github.com/dependabot/dependabot-core) | Propostas de atualizações de dependências | GitHub; revisão e testes antes do merge |
| [GitHub MCP Server](https://github.com/github/github-mcp-server) | Integração GitHub para assistentes próprios | Futuro CONNECT; não duplicar o conector atual de desenvolvimento |
| [Playwright MCP](https://github.com/microsoft/playwright-mcp) | Controle de navegador para assistentes | Futuro CONNECT isolado, autorização delimitada |

## Primeiro teste de inteligência

Consolidar a fonte acessível mais recente do NEXUS, executar regressões já existentes e validar a inferência real via modelo local autorizado. Aproveitar o currículo em training/project_assistant. Promptfoo deve exercitar o fluxo real do NEXUS, não apenas conversar diretamente com um modelo e chamar isso de teste do aplicativo. Teste direto do modelo é benchmark complementar.

- Usar somente dados sintéticos, não enviar RH, dados pessoais ou segredos ao modelo.
- [Promptfoo suporta llama.cpp](https://www.promptfoo.dev/docs/providers/llama.cpp/). Fixar versão compatível e validar o contrato HTTP do NEXUS antes de configurar.
- [Desativar telemetria e consulta de atualização](https://www.promptfoo.dev/docs/configuration/telemetry/) (PROMPTFOO_DISABLE_TELEMETRY=1, PROMPTFOO_DISABLE_UPDATE=1). Não usar serviços de avaliação por IA externa sem autorização; revisões humanas e verificações determinísticas por padrão. Não confundir rótulos autoatribuídos com qualidade.
- Medir acerto em PT-BR, contexto, clarificação, admissão de limites, segurança de ferramentas, latência e RAM com modelo identificado; comparar com a versão anterior nas mesmas condições.
- RH LOCK é verificado na barreira de política anterior a qualquer inferência; nunca incluir dados RH na chamada ao modelo.

## Portões de qualidade (proposta)

1. Recuperar os bytes da base mais recente e preservar módulos anteriores.
2. Executar testes unitários/regressão, análise de dependências e busca de segredos (sem publicar achados sensíveis).
3. Rodar avaliação local com modelo real autorizado e confirmar falhas honestas quando indisponível.
4. Validar build Android e testes do desktop/Web; confirmar consumo, compatibilidade e assinatura. Registrar separadamente cada ambiente realmente testado.
5. Revisar diff, evidências e aprovações antes de integração à main; manter rollback e artefatos verificáveis.

Dependências e Actions devem ser fixadas em versões/SHAs auditados; verificar licenças e proveniência no momento da adoção. Renovate é alternativa ao Dependabot, não usar os dois automaticamente. Não habilitar auto-merge, não contratar serviços, não transferir código/dados para plataformas externas sem autorização, nem disparar workflows que possam cobrar sem verificar os limites aplicáveis. MCP/contas novos são opcionais, com escopos mínimos, revogação e modo leitura por padrão. Nenhuma ferramenta aqui adiciona capacidade ao produto até ser integrada e testada.