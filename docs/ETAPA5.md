# NEXUS v0.8 — configuração

Base: v0.7 preservada integralmente em legacy_v07.zip. O antigo domain/Nexus.kt permanece por compatibilidade; o novo pacote nexus é independente. Não há chamadas autenticadas verificadas. Não há treinamento de pesos.

## Instalação
Extraia o ZIP, abra a pasta no Android Studio, configure JDK 17, SDK 35 e Gradle 8.9 (wrapper ainda ausente). Sincronize, compile e execute. Abra NEXUS na barra superior.

## Chaves
Crie uma chave na plataforma oficial escolhida, confira os preços e limites da conta e copie o ID de um modelo de texto compatível com a API indicada. Não cole chaves em chats, código, logs ou GitHub.

| Provedor | Portal |
|---|---|
| ChatGPT/OpenAI | https://platform.openai.com/api-keys |
| Claude | https://console.anthropic.com/ |
| Gemini | https://aistudio.google.com/apikey |
| DeepSeek | https://platform.deepseek.com/ |
| Grok | https://console.x.ai/ |

Selecione o provedor, digite o ID do modelo e a chave, pressione Salvar chave. O ID do modelo é mantido apenas durante a tela atual; a chave é criptografada e persistida. Remover chave exclui a cópia local, não revoga a chave no fornecedor. Revogue no portal se necessário. Se o Keystore falhar, remova a chave e configure novamente. Não há backup de credenciais. A implementação não usa EncryptedSharedPreferences: usa SharedPreferences contendo somente ciphertext AES-GCM, com chave Android Keystore e AAD por provedor.

## Teste
1. Sem chave, consulte texto: fallback local explicitamente simulado.
2. Com chave, mantenha modo econômico: nenhuma chamada externa de custo desconhecido.
3. Para uma chamada real, desative modo econômico, marque autorização de envio e de possível cobrança, envie texto não sensível. Autorizações são reiniciadas a cada envio. Não há orçamento monetário garantido; configure limites no fornecedor. Limite de saída solicitado: 512 tokens, quando suportado.
4. Teste chave inválida: mensagem genérica e fallback, sem expor credencial. Não há retry automático, pois uma falha pode ter gerado cobrança.
5. Imagem, vídeo e pesquisa web: fallback explícito, sem fingir geração ou fontes. Os adaptadores atuais só aceitam texto e código. O roteador suporta múltiplos provedores por lista; a tela atual configura uma consulta a um provedor por vez. Preferência DataStore anterior preservada, ainda não conectada ao novo painel.

## Classificação
- REAL: lógica Kotlin/JVM do roteador verificada com fake.
- SIMULADO: LocalProvider e testes com fake.
- NÃO TESTADO: cinco adaptadores HTTPS, cofre Keystore, tela Compose, compilação Android.
- PLANEJADO: APIs de imagem/vídeo, busca web com fontes, modelo local real, catálogo persistente de modelos e roteamento multi-provedor pela UI, integração com voz e memória, verificação de tarifas e cotas.

As URLs e formatos de API são implementação inicial baseada nos protocolos conhecidos, não foram verificados contra documentação atual nem chamados. Modelos específicos podem exigir parâmetros diferentes. Não há integração com plugins do ChatGPT. Não foram feitas compras, chamadas de rede ou testes em emulador.

## Teste reproduzível JVM
`kotlinc app/src/main/java/com/mahoraga/ai/nexus/IAProvider.kt tests/NexusCheck.kt -include-runtime -d nexuscheck.jar` e `java -jar nexuscheck.jar`.
