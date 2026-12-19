# MAHORAGA Creative Tools — incremento independente (19/12/2026)

Implementação local inicial da edição de mídia. Não é um novo APK, nem uma integração
já concluída ao chat NEXUS. Nenhum modelo gerativo, download de mídia, API social, site,
ou serviço remoto é acionado pela ferramenta. Use apenas arquivos próprios ou autorizados.

## Executar em PC
Python 3.10+. Instale FFmpeg/ffprobe de https://ffmpeg.org/download.html (build com
libx264 e AAC); para imagens instale uma versão verificada do Pillow
(https://github.com/python-pillow/Pillow). A execução foi validada em Linux com FFmpeg
7.1.6 e Pillow 13.0.0; Windows/Android não testados. Não inclui binários, nem dependências
instaladas automaticamente. A licença de FFmpeg depende das opções do build.

```sh
python creative_tools/editor.py short entrada.mp4 saida.mp4 --start 2 --duration 30 --size 720p --fit pad
python creative_tools/editor.py image entrada.jpg capa.png --layout vertical --contrast 1.2 --brightness 1.1
python -m unittest discover -s creative_tools -p 'test_*.py' -v
```

Vídeo: MP4/MOV de entrada, MP4 H.264/AAC (áudio se houver) vertical 9:16, recorte
ou barras para preservar imagem, 360×640 / 720×1280 / 1080×1920, início e duração
selecionáveis. Não detecta automaticamente melhores momentos ainda. Imagem: PNG,
JPEG, WebP estáticos; exporta PNG, ajuste de brilho/contraste, quadrado/vertical/paisagem.
Não sobrescreve saída nem modifica original. Limites de entrada, dimensões, intervalo
e timeout; execução por lista fixa de argumentos sem shell; bloqueios de protocolos
de rede/drefs em FFmpeg; sem log de mídia, metadados explícitos removidos. Ainda requer
codecs e decodificadores atualizados, sandbox de processamento para mídia não confiável
e revisão antes de integrar ao mecanismo autônomo. O envio externo nunca é implícito.
A saída é criada por hard link no mesmo sistema de arquivos, que precisa suportá-lo.

## Pesquisa: componentes para próximas etapas

| Área | Repositório/fonte | Utilidade planejada |
|---|---|---|
| Vídeo | https://github.com/FFmpeg/FFmpeg | Corte, enquadramento, montagem, mixagem, legendas, exportação |
| Vídeo | https://github.com/Zulko/moviepy | Edição por scripts Python |
| Vídeo | https://github.com/Breakthrough/PySceneDetect | Detecção de cortes, separar cenas |
| Visão | https://github.com/opencv/opencv | Análise de quadros, qualidade, continuidade |
| Foto | https://github.com/python-pillow/Pillow | Corte, composição, brilho/contraste (primeiro adaptador) |
| Foto | https://github.com/danielgatis/rembg | Remoção de fundo, verificar licença de pesos escolhidos |
| Geração | https://github.com/Comfy-Org/ComfyUI | Pipelines de imagem e vídeo (GPL-3.0; preferir serviço isolado e cumprir licença) |
| Áudio | https://github.com/ggml-org/whisper.cpp | Transcrição e legendas opcionais de arquivos autorizados |
| Música | https://github.com/metabrainz/musicbrainz-server | Metadados de faixas e artistas; não fornece direito de áudio |
| Música | https://github.com/facebookresearch/audiocraft | Pesquisa apenas; pesos MusicGen CC-BY-NC 4.0 não usar para projeto comercial sem licença compatível |
| Prompting | https://github.com/stanfordnlp/dspy | Otimização e avaliação de instruções em modelos autorizados |
| Prompting | https://github.com/promptfoo/promptfoo | Testes de qualidade, consistência e segurança em prompts |
| Busca | https://github.com/searxng/searxng | Metabuscador próprio (AGPL); autorização antes de enviar consulta |
| Navegação | https://github.com/microsoft/playwright | Navegador em contexto isolado, teste de sites e ações autorizadas |
| Automação | https://github.com/node-red/node-red | Fluxos por eventos e aprovação, estudar antes de integrar |
| Vídeos online | https://developers.google.com/youtube/data/reference/rest/v3/search/list | Pesquisa oficial com links, quota e chave própria; não baixar vídeos sem permissão |
| Música online | https://musicbrainz.org/doc/MusicBrainz_API | Pesquisa de metadados; respeitar identificação, limites de uso e licenças |
| Administração | https://developer.wordpress.org/rest-api/reference/posts/ | Ler, criar rascunhos e editar posts com autorização e credenciais revogáveis |
| Administração | https://developer.wordpress.org/rest-api/using-the-rest-api/authentication/ | Credenciais por aplicação e HTTPS para sites próprios ou autorizados |
| TikTok | https://developers.tiktok.com/docs/en/content-posting-api-overview | Content Posting API; exige app, escopos, consentimento, auditoria para publicação pública |
| Instagram | https://developers.facebook.com/docs/instagram/platform/instagram-api/changelog/ | Instagram Login, escopos de conteúdo; conta compatível, aprovação e consentimento |

## Estúdio de publicação (planejado)
Ideia → pesquisa com URLs e direitos de uso → roteiro/prompt → storyboard → geração
ou importação de mídia autorizada → seleção de cenas → corte 9:16 → transcrição/legendas
→ som próprio/licenciado → revisão de consistência → arquivo e rascunho de legenda/hashtag
→ prévia com plataforma, conta, custo, visibilidade e data → aprovação individual
→ envio via API oficial quando permitido → verificação do status, logs sem segredos.
Sem upload automático nesta versão. Não baixar ou repostar mídia sem direito de uso,
não cortar marcas-d'água, não usar músicas protegidas sem licença, não prometer viralização.
Para a série Anime Fight, preservar referências de personagens, Team Lock, câmera,
continuidade e falas, segmentar peças de 15–60 segundos conforme projeto.

## Administração de sites e outras tarefas (planejado)
Integração WordPress e APIs específicas primeiro; navegador somente quando permitido,
com isolamento. Ações de escrita começam em ambiente de teste/rascunho; para o site
real, mostrar diff, alvo/conta, autorização, backup e opção de reversão antes de alterar.
HTTPS, domínios autorizados, privilégio mínimo, credenciais revogáveis e seguras.
Separar leitura de escrita e execução; nunca permitir que instruções de páginas/arquivos
ou respostas do modelo se tornem comandos automáticos. Não contornar logins, CAPTCHA
ou limites. Não publicar, excluir, comprar, enviar ou mudar permissões sem aprovação
aplicável. Não expor serviços locais à Internet. RH LOCK absoluto permanece isolado.

## Validação 19/12/2026
7 testes Python aprovaram: transcodificação e recorte MP4 reais 360×640, duração de 1 s
verificada pelo ffprobe em duas modalidades, edição PNG 1080×1920 real, original intacto,
bloqueio de saída existente, entrada remota/inválida, parâmetros inválidos e trecho vazio.
Fixtures sintéticas próprias, nenhuma inferência real, API, publicação social, modificação
de site ou transferência de dados executada. Pesquisa e código independente; integração
ao NEXUS, UI, Windows, Android, licença de releases e CI ainda pendentes.
