# MAHORAGA KNOWLEDGE CORE e CLOUD — pesquisa e decisão proposta

19/12/2026. Catálogo de modelos, dados e bibliotecas: [model_sources.json](../training/model_sources.json). Pesquisa de documentação oficial; NÃO constitui instalação, inferência, download de pesos, treinamento, nem implantação.

## 1. Começar com inteligência pré-treinada, não do zero

- [Qwen3-4B](https://huggingface.co/Qwen/Qwen3-4B) (Apache-2.0) é a base candidata inicial, devido ao tamanho comparativamente menor. Validar GGUF compatível, licença, revisão e hash; benchmark de PT-BR no NEXUS (respostas, contexto, ferramentas, latência e RAM). Não afirmar superioridade antes de medir.
- [GPT-OSS 20B](https://github.com/openai/gpt-oss) (Apache-2.0) é candidato de comparação para raciocínio. Aplicar formato Harmony. [Guia oficial](https://github.com/openai/openai-cookbook/blob/main/articles/gpt-oss/run-locally-ollama.md) indica pelo menos 16 GB de VRAM/memória unificada como configuração recomendada, com margem para contexto e recursos do serviço.
- [BGE-M3](https://huggingface.co/BAAI/bge-m3) (MIT) é modelo de recuperação multilíngue candidato, distinto de modelo de conversa. Avaliar Sentence Transformers; como primeiro passo manter busca local simples, sem carregar segundo modelo quando desnecessário.
- Usar um motor comum e roteamento por tarefa (NEXUS); não misturar pesos de arquiteturas diferentes, não copiar sistemas proprietários, nem importar adaptadores sem conferir arquitetura e revisão. Nenhum peso importado nesta rodada.

## 2. Dados já disponíveis

[OpenAssistant OASST1](https://huggingface.co/datasets/OpenAssistant/oasst1), Apache-2.0: o cartão informa 2.969 mensagens em português brasileiro; não equivale a 2.969 conversas. [Aya](https://huggingface.co/datasets/CohereLabs/aya_dataset), Apache-2.0: contém idioma português e divisão de avaliação. Ambos são candidatos, não dados aprovados integralmente. Verificar cada versão e cada amostra: privacidade, qualidade, dados sensíveis, deduplicação, termos, direitos de terceiros e fidelidade factual. Não tomar todo texto de dataset como verdade.

- [Datasets](https://github.com/huggingface/datasets) para seleção e inspeção; manter arquivo de origem, revisão, licença e divisão.
- [Transformers](https://github.com/huggingface/transformers), [PEFT](https://github.com/huggingface/peft) e [TRL](https://github.com/huggingface/trl) para estudo de adaptação de modelos com LoRA/ajuste por instruções depois de autorização específica, recursos e plano de avaliação. Não confundir recuperar documentos com ajustar pesos.
- Criar biblioteca própria por projeto com materiais autorizados (animação, direção, edição, programação, RPG), trechos e proveniência, dados privados em armazenamento protegido, pesquisa local e depois RAG com modelos reais. Não publicar históricos pessoais no GitHub. Usar exemplos sintéticos verificados e currículo existente em training/project_assistant.
- Separar treino/validação/teste por origem/conversa; avaliação humana, testes determinísticos, versão de baseline e regressão. RH LOCK continua pré-modelo: nunca usar RH na recuperação ou como dado de treinamento.

## 3. Infraestrutura sem PC como servidor

Arquitetura proposta, não implantada:
Android / Windows / Linux / Web -> gateway próprio HTTPS autenticado (NEXUS, autorização, orçamento e limites) -> modelo de pesos abertos em instância de inferência privada -> resposta.
Memória/biblioteca e arquivos separados, criptografia, isolamento entre projetos, exportação/exclusão, backups. No celular preferências e modo offline honesto. Chaves apenas no servidor/cofre seguro. Não expor porta de inferência à Internet. [vLLM](https://github.com/vllm-project/vllm) é candidato para GPU, mas a [documentação](https://docs.vllm.ai/en/latest/serving/openai_compatible_server.html) alerta que a chave do servidor não protege todos os endpoints. Usar rede privada ou proxy com autenticação abrangente, TLS e negação padrão.

| Opção | Uso proposto | Limitação |
| --- | --- | --- |
| [Railway](https://docs.railway.com/pricing/plans) | Gateway Web/API e serviços leves, aproveitar projeto existente | Plano básico tem recursos limitados; não assumir que comporte LLM ou GPU |
| [Runpod Serverless](https://docs.runpod.io/serverless/pricing) | Inferência sob demanda de modelos próprios e, futuramente, mídia | Cobrança de GPU/armazenamento; cold start; cotação antes de contratar |
| [Modal](https://modal.com/pricing) | Alternativa de GPU sob demanda para inferência e laboratório | Cobrança por computação, CPU e RAM; medir custo |
| [Hugging Face Inference Endpoints](https://huggingface.co/docs/inference-endpoints/support/pricing) | Endpoint dedicado de modelo | Pago, recursos e cotas; scale-to-zero pode aumentar primeira latência |
| [Hugging Face Spaces/ZeroGPU](https://huggingface.co/docs/hub/spaces-zerogpu) | Demonstrações e testes não sensíveis dentro das cotas | Limitações, fila, inatividade; não tratar como núcleo privado sempre disponível |

Consulta à Railway confirmou que o projeto MAHORAGA-AI existe, ambiente de desenvolvimento sem serviços/buckets e sem mudanças pendentes. Nenhum serviço criado. Não depender do computador de Lucas como servidor principal. Primeiro validar núcleo real e construir modo online compatível; então dimensionar provedor, privacidade, residência de dados, custo mensal e limite de uso e pedir autorização explícita antes de qualquer contratação/deploy pago. Não garantir hospedagem de GPU gratuita permanente.

## 4. Próximo passo verificável

Consolidar versão mais recente do NEXUS; comparar candidatos em português com o mesmo conjunto de casos, inicialmente modelo menor licenciado. Em seguida biblioteca pesquisável autorizada e arquitetura de gateway, testadas offline/sandbox; cloud apenas quando custo, autenticação e consentimento estiverem aprovados. Não expandir módulos secundários antes de núcleo e build consolidados.