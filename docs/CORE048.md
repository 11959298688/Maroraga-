# CORE048 — consolidação incremental e revisão técnica
19/12/2026. Candidato local, não publicado, sem APK novo. Base CORE044 SHA-256
d05cdf1097070e0f46939e612fe0735e36079cb40013e69311a9f592435c1b9a;
desktop kit 044 SHA-256 113f81bbfed6c00cdfdce410f8d319f63fa8008af2ff90b562954471e0ae8773.
Ambos correspondem aos hashes do briefing. O ZIP CORE044 foi extraído numa pasta nova.
Comparação GitHub main→core044-multiplataforma: 21 commits, 0 atrás, 17 arquivos
adicionados. Os 17 foram recuperados e conferidos pelo SHA-1 de blob do Git; lista
em CORE048_branch_blobs.json. Não existia conflito de caminho com CORE044.
A branch permanece intacta. Isto não é merge de todo o main: é a união da base
ZIP com as 17 adições da branch, sem incorporar arquivos históricos duplicados do main.

## A. Diagnóstico
| Componente | Estado atual |
|---|---|
| CORE044 Android | Código candidato; correções históricas preservadas; build/instalação não verificados |
| NEXUS Android | Chat principal, transcrição revisada, KeyVault, permissão de envio, rotas local/remota presentes; integração real não validada |
| Web/PWA/PC | Interface e ponte local testadas por HTTP/DOM fixture; navegador/Windows não verificados; PWA hospedada = regras locais |
| Modelo local | Cliente funcional em fixture; nenhum runtime/peso instalado; inferência real não verificada |
| Creative/Office | CLI opcionais importadas, 7 edição mídia e 8 XLSX testes reais sintéticos; não integradas ao chat |
| Training/Projetos | 9+11 testes da lógica original e currículo; não treinamento de pesos nem avaliação real de inteligência |
| Cloud, multimídia generativa, RAG, memória persistente de sessão, sincronização, Pixel, Cyber | Planejados/parcialmente implementados em desenhos de arquitetura; não disponíveis como serviço validado |
| RH | Fonte/manifesto isolados preservados; verificação APK depende de compilação; sem registros e sem rede RH |

## B. Defeitos observados e correções
- GuardianAndroid.kt:17 usa PackageInfo.REQUESTED_PERMISSION_GRANTED; SacredHome.kt:3
  e MainActivity.kt:46 usam onOpen nomeado. Já corretos; não repetir alteração.
- README inicial ainda descrevia v0.3. CORE044.md guarda relato histórico 403.
  Adicionada entrada atual de revisão; histórico não reescrito. Identificador Gradle
  segue 0.25-build-alpha deliberadamente (nenhum APK novo).
- Em local_engine.validate, autorização truthy (por ex. 1) era aceita; tipos
  inválidos causavam TypeError. Agora exige True literal e tipos corretos. JSON
  excessivamente aninhado de entrada/resposta recebe erro controlado. Sem novo
  destino de rede, sem relaxar RH.
- Web inicializava configurado=false durante consulta status, permitindo envio
  às regras locais antes da decisão de modo; não distinguia resposta recebida
  ou última falha. Agora aguarda configuração, sinaliza sucesso/erro observados
  e prepara uma frase de teste com nova aprovação; não autoenvia. Revogação de
  consentimento e limites de tamanho preservados. Mensagem de teste substitui
  rascunho/contexto, conforme aviso na tela. Cache estático incrementado.
- VoiceService anteriormente usava EXTRA_PREFER_OFFLINE com reconhecedor geral;
  essa flag pode não ser respeitada pelo serviço (Android Docs). Chat agora
  exige reconhecedor on-device API 31+; se indisponível, teclado sem fallback
  remoto. Chat não fica dependente da inicialização do TTS para transcrever.
  Mic e edição são desabilitados durante consulta. Isto é mudança Kotlin ainda
  não compilada e não atesta todos os serviços de voz do dispositivo. FIELD e
  outras sessões não foram alterados; revisão de consentimento desses caminhos
  segue pendente. Nenhum áudio é enviado por este teste.
- CI já tinha Ubuntu 24.04, Java 17, Gradle 8.9 e RH checks. Agora inclui task
  unitária do módulo isolado, verifica assinatura debug dos dois APKs via
  apksigner e inclui hashes/relatórios nos artefatos. Testes de diálogo antes
  apenas em tests/*.kt passam a ter três métodos JUnit no app para CI. Estes
  três ainda NÃO foram compilados/executados. Verificação de assinatura debug
  não equivale a assinatura release ou compatibilidade de atualização.
- Roteador legado domain/Nexus.kt existe sem callers encontrados no app; a
  rota efetiva ChatScreen usa LocalEngine/ChatDispatch/CoreSettings/IAProvider.
  Não remover agora sem compilação e regressão completas. Contrato Python e
  Kotlin separados têm limites semelhantes mas perfis e contagem Unicode
  diferentes. Unificar por fixtures/protocolo, sem forçar uma linguagem ou
  servidor único para todos. Sem persistência completa de diálogo nas UIs.
- Segurança: loopback não autentica servidor/modelo; filtro RH textual não
  identifica todo dado sensível. Barreira estrutural RH permanece independente;
  jamais passar dados RH ao núcleo. Estado de última resposta não é prova de
  conexão atual. Custo/RAM/latência de inferência continuam desconhecidos.
  Ferramentas FFmpeg/Pillow/XlsxWriter precisam de inventário de licenças,
  sandbox e revisão antes de exposição ao motor; nenhuma dependência nova
  instalada nesta revisão.

## C. Cinco prioridades
| Mudança | Valor / esforço / risco | Dependência e critério de aceite |
|---|---|---|
| Consolidar ZIP/branch | alto / baixo / conflito de versões | 17 blobs conferidos, RH intacto e 91 testes locais (feito neste candidato) |
| Inferência local real | essencial / médio / RAM, identidade do serviço | runtime/modelo autorizados; Qwen3-1.7B quantizado primeiro, 4B se RAM permitir; benchmark + revisão humana PT-BR, tempo e pico de memória reais |
| Build/CI Android | essencial / médio / dependências, assinatura | Ubuntu 24.04/Java 17/Gradle 8.9, ambos módulos, APK/manifesto, assinatura/hash e instalação física/emulador; CI definida, não executada |
| Contrato comum NEXUS | alto / médio / regressão de consentimento | contrato versão 1, fixtures idênticas Android/PC, testes de cancelamento/contexto/erros; preservar rotas remotas explícitas |
| Gateway privado e memória | alto / alto / privacidade/custo | teste local primeiro; orçamento e autorização, autenticação HTTPS, revogação, backup/restauração e isolamento; não usar segredo no cliente web |

## D. Alternativas oficiais mínimas
- https://github.com/ggml-org/llama.cpp (MIT: https://github.com/ggml-org/llama.cpp/blob/master/LICENSE)
  reutilizar runtime e endpoint compatível, evitando motor de inferência próprio.
- https://huggingface.co/Qwen/Qwen3-1.7B-GGUF e https://huggingface.co/Qwen/Qwen3-4B-GGUF
  (Apache-2.0 no catálogo oficial). Escolher revisão, quantização e SHA-256
  confiáveis antes de baixar. Não garantir qualidade PT-BR sem medir.
- https://github.com/ggml-org/whisper.cpp (MIT; conferir licença dos pesos)
  candidato de voz local quando Android não dispuser do serviço on-device.
  Não instalar enquanto o chat principal estiver pendente.
- https://developer.android.com/reference/android/speech/SpeechRecognizer
  e https://developer.android.com/reference/android/speech/RecognizerIntent
  fundamentam o uso do reconhecedor on-device, sem confiar apenas na flag offline.
- https://developer.android.com/tools/apksigner fundamenta a checagem APK.
  Nenhum destes componentes foi baixado nesta rodada.

## E. Quatro fases com aceite
1. Consolidação: fonte ZIP + blobs + patch pequenos, testes de lógica
   e inventário RH. Entregue; Android pendente.
2. Núcleo real: modelo aprovado localmente, chat/voz consentidos, benchmark
   e erro real. Teste: relatório com respostas de 5 casos, latência, RAM/VRAM,
   review PT-BR, cancelamento cliente; não considerar mock inferência.
3. Build: CI dos dois módulos, assinatura e SHA-256, instalação física/emulador
   e navegador Windows/Linux, execução de testes JUnit. Validar versão
   e compatibilidade sem reusar versão instalada como evidência.
4. Cloud/memória/extensões: contrato comum, gateway privado, sessões revogáveis,
   provas de isolamento, custos aprovados. Conectar Office/Creative somente
   depois do núcleo, com permissões e sandbox. Nenhuma ação automática.

## F. Execução e rollback
Para os testes locais (Python 3.10+, Node; FFmpeg/Pillow/XlsxWriter/openpyxl
já presentes neste ambiente; veja README das ferramentas para instalar
manualmente dependências opcionais):
    python -m unittest discover -s tools -p 'test_*.py'
    python -m unittest discover -s multiplatform -p 'test_*.py'
    node --test multiplatform/test_web.cjs
    python -m unittest discover -s training/original_lab_01 -p 'test_*.py'
    python -m unittest discover -s training/project_assistant -p 'test_*.py'
    python -m unittest discover -s creative_tools -p 'test_*.py'
    python -m unittest discover -s admin_tools -p 'test_*.py'
    python tools/check_rh_source.py rh-isolated
    python tools/check_rh_manifest.py rh-isolated/src/main/AndroidManifest.xml

91 testes aprovados (85 Python + 6 Node), inclui 2 round trips HTTP reais
com motor fixture, 5 benchmark fixture e 3 guardas estáticas. Veja VALIDACAO_048.txt.
Sem Kotlin executado, navegador real ou Windows.

Para benchmark real só após instalar o servidor/modelo próprio confiável autorizado:
1. Seguir docs/CORE043.md para iniciar llama-server somente em 127.0.0.1:8080,
   alias mahoraga, token privado, peso GGUF com revisão/licença/hash.
2. Rodar `python tools/benchmark_local.py` e aprovar as cinco consultas sintéticas.
   O script não baixa, não inicia servidor, não usa nuvem, nem repete falhas.
   Mede latência cliente total, três critérios exatos e dois de revisão humana.
   Resposta válida não atesta identidade do modelo; não registrar dados sensíveis.
3. Registrar RAM/VRAM do processo servidor, não do cliente: no Linux, para PID
   confirmado do llama-server, `grep -E '^(VmRSS|VmHWM):' /proc/PID/status`;
   no Windows usar Gerenciador de Tarefas, pico de memória do processo, e medir
   VRAM pelo monitor do driver. Anotar hardware, versão e hash do modelo,
   quantização, threads, contexto, tempo de carregamento e amostras.
   Nenhuma medição real de memória/latência de LLM foi produzida neste ambiente.
4. `sh iniciar-linux.sh` ou inicializador Windows: interface, Configuração do motor,
   Preparar teste de conexão, revisar texto e autorizar. Recebimento/erro
   aparece no chat; um teste não comprova confiabilidade permanente.

Interfaces alteradas: ferramentas Python local_engine.validate / benchmark_local.run;
bridge POST /api/chat mantém contrato; Web checkMode/testEngine; Kotlin VoiceService/ChatScreen;
workflows Android e multiplataforma. Testes de regressão ao lado dos módulos e
JUnit candidato. Pacote completo não precisa sobrescrever versão antiga:
extrair numa pasta separada. Patch contém arquivos completos novos/editados e
manifesto de hashes por arquivo; verificar base antes de aplicar. Para rollback,
restaurar ZIP CORE044 original e remover apenas as adições desta revisão (ou
descartar pasta nova). Não alterar RH. Não publicar GitHub sem nova autorização.

## G. Bloqueios reais
- Falta runtime/pesos e hardware definido para teste real. A hospedagem não está
  contratada. Precisamos decidir se primeiro valida o modelo em PC/ambiente autorizado
  ou em servidor de teste, sem contratar serviço automaticamente.
- Java local 21, não Java 17; sem gradle, kotlinc, SDK/adb. CI e APK necessitam ambiente
  adequado ou autorização explícita para publicar candidato em branch de revisão.
- Nenhuma chave de API necessária ou solicitada. Não enviar segredos no chat.
