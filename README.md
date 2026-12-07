# Synapse v1

Assistente pessoal para Android, com chat, memória no celular, abertura de apps e execução de ações, e um modo para criar novos apps.

## O que tem na v1

- **Conversa**: tela de chat em tema escuro. Com a chave do Gemini configurada em Ajustes, o chat responde com a IA (modelo `gemini-2.0-flash`). Sem a chave, o chat continua funcionando para comandos e ações no celular.
- **Prioridade — abrir apps e executar ações**: aba **Apps** com a lista de apps instalados para abrir com um toque, ou peça no chat, por exemplo: "abre o WhatsApp" ou "abre o WhatsApp e depois liga para a Maria".
- **Ações secundárias**: alarme ("alarme às 7:30"), lembrete ("lembre-me de beber água em 10 minutos") e ligação ("ligar para 11999998888"). A ligação sempre pede confirmação dentro do app antes de discar; se a permissão de ligação não for concedida, o app abre o discador com o número preenchido.
- **Memória**: conversas e fatos guardados só no celular (arquivo local). Em Ajustes há um campo opcional para a URL do Neon, vazio por padrão, para uma futura sincronização — nada é enviado sem você configurar.
- **Criar app**: aba para descrever um app e gerar um projeto Android inicial no celular, com os passos para enviar ao GitHub e compilar na nuvem. O celular não compila apps sozinho.

## Chave da IA

A chave do Gemini é digitada dentro do app, em Ajustes, e fica guardada só no celular, em armazenamento criptografado. Ela nunca fica no código nem em nenhum arquivo do repositório, e só é enviada do celular para a API do Gemini.

## Permissões

Somente INTERNET, CALL_PHONE, SET_ALARM, POST_NOTIFICATIONS e SCHEDULE_EXACT_ALARM. Sem root. O Synapse executa ações com as permissões que você conceder e não controla o celular inteiro.

## Compilar na nuvem

Toda vez que algo é enviado para a branch `main`, o GitHub Actions compila o APK de depuração e o disponibiliza em Actions → Artifacts (`synapse-debug-apk`).

- App: **Synapse 1.0.0** (versionCode 1)
- Pacote: `com.meuapp`
- minSdk 24, compileSdk 34, targetSdk 34
