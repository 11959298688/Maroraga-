# MAHORAGA — pesquisa de componentes Fusion Core (2026-12-19)

Inventário preliminar de candidatos oficiais ou com origem identificada. **Não são integrações já realizadas**, nem benchmarks ou garantias de funcionamento no dispositivo. Licenças, versão, hash, dependências transitivas, pesos e model cards devem ser verificados no release escolhido. Nenhum download de pesos, chamada paga ou execução de ferramenta externa decorre deste inventário.

## Prioridade 1: inteligência e inferência
| Projeto | Fonte | Proposta |
| --- | --- | --- |
| llama.cpp | https://github.com/ggml-org/llama.cpp | MIT; motor local já alinhado ao contrato HTTP do NEXUS. Fixar release e testar inferência real. |
| Qwen3 | https://github.com/QwenLM/Qwen3 | Apache-2.0 dos modelos Qwen3 documentados; experimentar GGUF 1.7B/4B no dispositivo de recursos limitados, 4B/8B no PC conforme RAM, benchmark PT-BR. |
| GPT-OSS 20B | https://github.com/openai/gpt-oss | Apache-2.0 e política de uso aplicável; a OpenAI indica 16 GB de memória para o modelo quantizado nativo. Reservar margem para sistema e contexto; PC, não prometer Android. |
| DeepSeek-R1-Distill | https://github.com/deepseek-ai/DeepSeek-R1 | Comparar variantes Qwen destiladas 1.5B/7B em lógica; conferir licença específica e template. |
| Yagami | https://github.com/MatthewTracy/yagami | MIT; gateway e controle de contexto. Projeto pequeno: referência de arquitetura, não confiar em filtros sem auditoria. Não substituir RH LOCK. |

## Prioridade 2: funções complementares
- Whisper.cpp (MIT), https://github.com/ggml-org/whisper.cpp — fala para texto em processamento local, inclusive referência Android. Testar PT-BR com amostras consentidas.
- Piper (GPL-3.0), https://github.com/OHF-Voice/piper1-gpl — texto para voz em serviço local; verificar licenças de vozes separadamente; TTS Android já existente permanece.
- SQLite, https://github.com/sqlite/sqlite — histórico e preferências editáveis com consentimento. sqlite-vec, https://github.com/asg017/sqlite-vec (MIT/Apache-2.0, pré-v1) e Qwen3-Embedding, https://github.com/QwenLM/Qwen3-Embedding — avaliar recuperação semântica somente de memória autorizada. Não duplicar Room nem guardar dados sensíveis por padrão.
- PaddleOCR (Apache-2.0), https://github.com/PaddlePaddle/PaddleOCR — leitura local de imagens e PDFs no PC; no Android preservar ML Kit, exigir captura autorizada.
- ONNX Runtime (MIT), https://github.com/microsoft/onnxruntime — alternativa a avaliar para modelos pequenos; revisar telemetria e dependências antes do uso.
- SearXNG (AGPL-3.0), https://github.com/searxng/searxng — busca real por serviço próprio, separada do núcleo; consultas públicas, links verificáveis, consentimento e cumprimento dos termos das fontes.
- OpenAI Cookbook, https://github.com/openai/openai-cookbook — estudar contratos, avaliação e tratamento de erros; exemplos não fornecem acesso grátis às APIs.

## Prioridade 3: Estúdio Criativo no PC/GPU
- Wan2.2, https://github.com/Wan-Video/Wan2.2 — Apache-2.0 segundo repositório. Exemplo oficial de TI2V-5B 720p menciona GPU de pelo menos 24 GB de VRAM com offload. Não instalar no celular nem prometer inferência de 45 s direta.
- LTX-Video, https://github.com/Lightricks/LTX-Video — código Apache-2.0; pesos têm licenças separadas, avaliar variante específica.
- ComfyUI (GPL-3.0), https://github.com/Comfy-Org/ComfyUI — serviço local de pipelines de imagem/vídeo, via API auditada, sem executar nós não revisados; não misturar código copyleft sem cumprir licença.
- FFmpeg, https://github.com/FFmpeg/FFmpeg — montagem, áudio autorizado, legendas e exportação; licença depende da configuração do build.

## Ordem de validação
1. Consolidar CORE Android + PC/Web sem remover módulos. Reutilizar um contrato de inferência comum.
2. Testar Qwen3/llama.cpp com 20 prompts PT-BR, qualidade, latência, RAM/VRAM, contexto, recusas seguras, tom e custo. Registrar versão e hash; comparar GPT-OSS/DeepSeek só se hardware permitir.
3. Integrar voz, memória local consentida, pesquisa real com fontes. Toda chamada externa exige autorização; não enviar dados privados/RH.
4. Planejar cenas de anime com continuidade dos personagens, câmera, falas e segmentos; geração em GPU local ou serviço autorizado, medir custo, consistência e duração, montagem FFmpeg.
5. Fazer builds, testes e relatório em Windows/Linux/Android. Não confundir interface Web estática ou fixtures com IA generativa real.

RH LOCK permanece exclusivamente simulado e isolado, sem registros reais/fictícios ou dados RH para modelos. Não copiar sistemas privados, não misturar pesos incompatíveis, não instalar dependências ou baixar pesos volumosos sem autorização, não contratar serviços. 
