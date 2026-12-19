# MAHORAGA OFFICE — laboratório local

Protótipo opcional de geração de planilhas administrativas XLSX, sem acesso a rede, contas ou arquivos RH. Não integrado ao app/NEXUS. Reutilizar em backend de desktop/nuvem somente por contrato de ferramenta com consentimento e RH LOCK antes da chamada. Não é executor de fórmulas arbitrárias nem editor de arquivos existentes.

## Executar

Python 3.10+; use ambiente virtual e `pip install -r requirements.txt` após autorização para instalar. Exemplo técnico, sem dados pessoais:

```json
{"columns":["Produto","Quantidade","Codigo"],"rows":[["Caixa",8,"0001"],["Fita",4,"0002"]],"totals":[1]}
```

Salve como `exemplo.json` e execute `python spreadsheet.py exemplo.json estoque.xlsx`. O arquivo deve ser novo. `totals` são índices de coluna (base zero). A planilha Dados contém cabeçalhos, filtros, colunas e congelamento; Resumo contém somente fórmulas SUM geradas pelo programa e valores em cache. Texto fornecido pelo usuário permanece texto (inclusive `=...` ou URLs). Sem macros, links externos, envio ou publicação de dados. Dados tratados em memória; não imprimir conteúdo de células em erros. Limites: 1.000 linhas, 32 colunas, 2.048 caracteres por célula, JSON até 4 MiB. Totais de valores numéricos simples, não contabilidade fiscal/folha de pagamento, nem validação de dados financeiros. Não use para registros RH.

Testes: `pip install -r requirements-test.txt` e `python -m unittest -v`. Em 19/12/2026, 8 testes aprovados no ambiente Linux (XlsxWriter 3.3.5 / openpyxl 3.1.5). XLSX realmente criado, aberto e inspecionado com openpyxl, incluindo fórmula e valor em cache. Não foi aberto no Microsoft Excel, LibreOffice ou Google Sheets, nem testado no Windows/Android. Nenhum cálculo pelo Excel foi executado; o cache é produzido pelo programa.

## Próximas fases

- Exportar arquivos .xlsx e CSV com confirmação, prévia e proteção contra injeção; futuramente leitura/edição com openpyxl (defusedxml e limites de arquivos ZIP/XML, validar fórmulas e recursos que podem não ser preservados; nunca executar macros).
- [XlsxWriter](https://github.com/jmcnamara/XlsxWriter) para criação, [openpyxl](https://openpyxl.readthedocs.io/en/stable/) para edição simples, [ExcelJS](https://github.com/exceljs/exceljs) para eventual cliente Web. Verificar licenças/versões; não instalar todos simultaneamente.
- [Google Sheets API](https://developers.google.com/workspace/sheets/api/guides/concepts) e [Microsoft Graph Excel](https://learn.microsoft.com/en-us/graph/api/resources/excel?view=graph-rest-1.0) para arquivos online mediante OAuth, escopos mínimos e autorização. Conferir conta e suporte (Graph Excel possui limitações de tipos de conta/arquivo), cotas, custos e permissões. Os conectores de planilhas do ChatGPT não são credenciais da Mahoraga. Sem APIs reais nesta fase.
- Dados autorizados de estoque, orçamento, tarefas, relatórios, fórmulas, gráficos, indicadores, documentos e apresentações, sem alterar documentos originais sem revisão e backup. RH LOCK absoluto: não gerar ou enviar registros de ponto e não transmitir dados RH.
- NEXUS e build consolidado continuam prioritários; integração opcional, sem dependência em produção até validada.

## Sensores / Pixel Companion

Reaproveitar a API nativa Android SensorManager e os exemplos oficiais [android/sensors-samples](https://github.com/android/sensors-samples) para orientação/movimento em hardware compatível. Para avatar, priorizar eventos locais do NEXUS (escuta, fala, erro) e toque; inclinação/movimento opcionais com consentimento e pausa em background. Hardware não disponível implica fallback, não simulação de dado real. Não acessar câmera, microfone ou localização por padrão. Web/desktop: detectar capacidades reais e disponibilizar fallback; sensores físicos variam por plataforma. Sem nova permissão, execução ou alteração Android nesta rodada. Integração futura só depois de teste, bateria e privacidade.
