# Auditoria v0.3 → v0.4
14 arquivos originais preservados em legacy_v03.zip.

| Arquivo | Correto | Incompleto/incorreto | Alteração/falta |
|---|---|---|---|
| MainActivity | Compose e lab | ações globais reportavam sucesso sem verificar | retorno booleano, overlay, voz e gravação Room; módulos ainda incompletos |
| Wheel | 8 pontas e 6 estados | animação infinita em repouso | animação condicional; sem som |
| AccessibilityService | escopo próprio app | sem confirmação de gesto, seletor limitado | preservado; validar árvore Compose |
| Prefs | DataStore | apenas duas preferências | preservado; ampliar perfis |
| Memory | DAO | sem uso UI, schema mínimo | cinco entidades e migração; não testada |
| Manifest | acessibilidade declarada | sem overlay/voz | permissões e serviço specialUse; validar política distribuição |
| app/build.gradle.kts | dependências base | sem testes UI/OCR | dependências adicionadas; resolução não verificada |
| build.gradle.kts | plugins fixados | sem validação | preservado |
| settings.gradle.kts | repositórios | sem validação | preservado |
| gradle.properties | AndroidX | sem validação | preservado |
| accessibility.xml | capacidades | acesso restrito no código | preservado |
| strings.xml | descrição | pouca localização | preservado |
| README | instruções | sem wrapper | atualizado por adendo |
| legacy_v02.zip | histórico | não é APK | preservado |

## Próximos passos
1. Compilar e resolver dependências, executar JUnit e Compose Test.
2. Validar overlay, revogação, ciclo de vida e voz no aparelho; overlay é símbolo estático, não roda animada.
3. Conectar OCR a seleção explícita de imagem e UI; não há captura automática.
4. Implementar cofre Android Keystore e provedores reais autorizados; nenhuma chave armazenada nesta versão.
5. Implementar roteamento Bluetooth, voz em foreground e detecção local de palavra de ativação; hoje voz é sessão manual em Activity.
6. Criar simulador RH com telas e biometria nativa antes de qualquer integração real. Exercícios são fixtures de lógica, não execução de tarefas reais.
7. Integrar Guardian a APIs permitidas; hoje apenas classificação de sinais fornecidos.
