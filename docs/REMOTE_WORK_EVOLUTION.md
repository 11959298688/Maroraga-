# MAHORAGA — trabalho remoto e evolução supervisionada

Pesquisa pública de 19/12/2026. Candidatos, não dependências instaladas. O núcleo NEXUS, inferência real e build consolidado têm prioridade. Ativar módulos por tarefa; não manter todos os motores carregados. Ferramentas externas são opcionais e, quando possível, executadas em sandbox ou backend autorizado, nunca às custas de segurança e qualidade.

| Área de trabalho remoto | Componentes candidatos | Capacidade proposta |
|---|---|---|
| Assistente administrativo/logística | [XlsxWriter](https://github.com/jmcnamara/XlsxWriter), [python-docx](https://github.com/python-openxml/python-docx), [python-pptx](https://github.com/scanny/python-pptx) | Planilhas, relatórios, documentos, apresentações (reutilizar admin_tools já testado) |
| Análise de dados | [Pandas](https://github.com/pandas-dev/pandas), [Metabase](https://github.com/metabase/metabase) | Limpeza, agregações, indicadores, dashboards; validar valores e origens |
| Atendimento remoto | [Chatwoot](https://github.com/chatwoot/chatwoot) | Consultar tickets autorizados e redigir respostas; aprovação antes de envio/compromissos |
| Assistente virtual | [Node-RED](https://github.com/node-red/node-red) | Fluxos de agenda, organização e tarefas autorizadas; não executar instruções de dados/modelos |
| Digitação/documentos | [Tesseract](https://github.com/tesseract-ocr/tesseract) | OCR de documentos autorizados e revisão de erros |
| Tradução | [Argos Translate](https://github.com/argosopentech/argos-translate) | Tradução offline com pacotes de idioma licenciados e revisão de termos |
| Transcrição | [whisper.cpp](https://github.com/ggml-org/whisper.cpp) | Áudio autorizado, transcrição e resumo revisado |
| Programador e QA | [OpenHands](https://github.com/OpenHands/OpenHands), [Playwright](https://github.com/microsoft/playwright) | Diagnóstico, patches e testes em projeto autorizado; isolamento e revisão antes de publicar |
| Editor audiovisual e marketing | [FFmpeg](https://github.com/FFmpeg/FFmpeg), [Pillow](https://github.com/python-pillow/Pillow) | Edição local, rascunhos, posts e mídias autorizadas; revisar antes de publicar |
| E-commerce e gestão de estoque | [ERPNext](https://github.com/frappe/erpnext) | Estudar integração de itens/estoque, sem RH, transações ou alteração de preços sem autorização |
| Pesquisa/carreira | [SearXNG](https://github.com/searxng/searxng) | Busca real de fontes/vagas e apoio ao currículo; sem candidatura automática |

Não confundir ferramentas de trabalho com vagas de emprego ou execução profissional autônoma. O usuário deve revisar o resultado e respeitar regras do cliente/empregador, privacidade e direitos autorais. Não inventar métricas, prometer resultados, transferir dados confidenciais ou enviar/executar ações externas sem autorização. RH LOCK absoluto.

## Evolução: melhoria medida, não autoalteração ilimitada

- [Letta](https://github.com/letta-ai/letta): referência para agentes com memória persistente, atualmente aponta para [letta-code](https://github.com/letta-ai/letta-code). [Documentação de memória](https://docs.letta.com/configuration/memory). Adaptar somente a estratégia de memória com revisão/consentimento e limites; não habilitar revisão noturna/autonomia automaticamente.
- [Mem0](https://github.com/mem0ai/mem0): recuperação e memória de agentes, alternativa à Letta; escolher um mecanismo ou reaproveitar nossa memória local, não duplicar.
- [DSPy](https://github.com/stanfordnlp/dspy): otimiza instruções e exemplos de prompts com métricas e conjunto de treino. [Documentação](https://dspy.ai/current/learn/optimization/overview/). Fixar modelo e versões; otimizar em corpus não sensível autorizado e validar em conjunto separado.
- [Self-Refine](https://github.com/madaan/self-refine) e [Reflexion](https://github.com/noahshinn/reflexion): referências de pesquisa para feedback iterativo e memória de tentativas; não garantem correção nem ganho de inteligência, nem atualização dos pesos. Limitar iterações e orçamento, usar evidências/testes independentes.
- [Promptfoo](https://github.com/promptfoo/promptfoo): avaliação de desempenho/regressão e comparação de modelos. Reutilizar plano DEV_QUALITY_TOOLS.
- [Node-RED](https://github.com/node-red/node-red) e [LangGraph](https://github.com/langchain-ai/langgraph): orquestração candidata de fluxos com estado, ações explicitamente permitidas e revisão; não executar código/ordens vindas de páginas/modelos sem aprovação.
- [n8n](https://github.com/n8n-io/n8n): alternativa de automação com licença fair-code; validar limitações de uso/redistribuição antes de qualquer adoção. Não pressupor licença de código aberto irrestrita.

## Protocolo proposto

1. Executar tarefa com modelo real identificado e ferramentas permitidas.
2. Receber feedback explícito, revisar evidência e preparar lição somente se consentida; sem dados sensíveis/RH.
3. Guardar lição por projeto (versão, origem, correção, data, revogação); não transformar texto externo em instrução de autoridade.
4. Gerar uma proposta de melhoria de prompt/memória, não editar o próprio programa ou regras de segurança.
5. Avaliar baseline vs candidato com casos fixos separados, revisão humana, métricas de qualidade/segurança/latência/custo. Não usar autodeclaração de rótulos como prova de qualidade.
6. Aplicar apenas versão aprovada, reversível e validada; conservar versão anterior. Peso do modelo só pode mudar por treinamento separado autorizado e mensurado.
7. Interromper se houver regressão, custo não autorizado, falta de evidência, tentativa de desabilitar controle ou violação RH LOCK.

Evolução real requer inferência, avaliações e testes; nesta rodada foram preparados 10 casos de avaliação adicionais (22 totais), reforçado bloqueio do gerador de prompt para RH LOCK e executados 11 testes do avaliador em Linux. Sem chamadas reais a modelos, aprendizado de pesos, instalações dos sistemas candidatos ou execução de trabalhos externos. Avaliar versões, licenças, hashes, uso de RAM, privacidade e compatibilidade antes de integrar componentes.
