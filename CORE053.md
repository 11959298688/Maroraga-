# CORE053-A — inicializador local Windows (candidato)
Base: core052-chat-controls. Nenhum deploy, API paga, alteração Android/nuvem.

## Instalação única
1. Feche instâncias anteriores; Python 3.10+ instalado.
2. Extraia os dois pacotes oficiais do llama.cpp CUDA 12.4 x64 na mesma pasta `C:\MahoragaAI\llama` (incluindo DLLs):
   - https://github.com/ggml-org/llama.cpp/releases/download/b12728/llama-b12728-bin-win-cuda-12.4-x64.zip
   - https://github.com/ggml-org/llama.cpp/releases/download/b12728/cudart-llama-bin-win-cuda-12.4-x64.zip
   Confirme origem e compatibilidade com GTX 1050 Ti/Pascal; o binário não foi executado neste ambiente.
3. Baixe o modelo oficial Qwen2.5-3B-Instruct Q4_K_M (~2,1 GB), licença qwen-research:
   https://huggingface.co/Qwen/Qwen2.5-3B-Instruct-GGUF/blob/main/qwen2.5-3b-instruct-q4_k_m.gguf
   Salve como `C:\MahoragaAI\models\qwen2.5-3b-instruct-q4_k_m.gguf`.
   SHA-256: `626b4a6678b86442240e33df819e00132d3ba7dddfe1cdc4fbb18e0a9615c62d`.
   O inicializador verifica o hash antes de iniciar; isso confirma identidade dos bytes, não procedência do executável ou segurança do modelo.
4. Clique em `iniciar-windows.bat` no projeto. O launcher verifica portas, cria token aleatório por sessão, inicia o executável instalado em 127.0.0.1:8080 (99 camadas solicitadas à GPU, 6 threads, 4096 tokens, 1 slot), aguarda /health e abre 127.0.0.1:8765.
5. Revise/autorize a mensagem de teste na interface existente. Teste uma pergunta inédita em português; desligue a internet e repita. /health não comprova inferência. CTRL+C para encerrar. Se a janela for encerrada à força, verifique seu processo llama-server no Gerenciador de Tarefas. Não mate processos desconhecidos.

## Alternativas no PowerShell, na raiz do projeto
```powershell
.\iniciar-windows.bat --gpu-layers 20 --context-size 2048
.\iniciar-windows.bat --gpu-layers 0 --context-size 2048
.\iniciar-windows.bat --runtime-dir "D:\MahoragaAI"
.\iniciar-windows.bat --token-file "C:\MahoragaAI\token-local.txt"
.\iniciar-windows.bat --offline
.\iniciar-windows.bat --manual
```
O modo CPU requer executável compatível; se CUDA impedir até a inicialização, use um pacote CPU oficial. O token informado é opcional; por padrão, é aleatório e não entra no Git, no frontend ou na linha de comando. Se 8080/8765 estiverem ocupadas, o launcher não encerra processos existentes.

## Limites
- O launcher não baixa nem instala dependências. Não modifica histórico, Guardian ou armazenamento.
- Inferência real e compatibilidade CUDA/VRAM exigem teste físico. A escolha de -ngl 99 é experimental; não há fallback automático.
- Mantém autorização por mensagem do CORE052. Histórico de curto prazo, cancelamento real e SSE ainda pendentes no CORE053. RAG leve fica no CORE054 e nuvem permanece desativada.

Validação automatizada: 21 testes JavaScript + 20 Python (incluindo 8 do launcher) aprovados. O executável, inferência real e comportamento do .bat não foram testados no Windows.
