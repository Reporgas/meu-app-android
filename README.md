# Synapse v1.7.3 — Assinatura estável e backup criptografado

Assistente pessoal para Android, com chat com várias IAs, memória no celular, abertura de apps e execução de ações, e um modo para criar novos apps.

## O que mudou na v1.7.3

- **Causa da chave sumindo, confirmada**: o build era `assembleDebug` sem assinatura configurada. Cada runner do GitHub Actions gerava uma debug keystore nova, a assinatura mudava a cada build, o Android recusava atualizar por cima e desinstalar apagava chaves, histórico e memória.
- **Assinatura estável**: o APK entregue é o de release, assinado sempre com a mesma keystore guardada só nos GitHub Actions Secrets. Se faltar secret, o workflow falha dizendo o nome do que falta — nunca gera assinatura nova em silêncio. Cadastro e cuidados em `docs/ASSINATURA_BACKUP_E_CONTA.md`.
- **Última desinstalação**: a v1.7.3 assinada não instala por cima da v1.7.2 debug. Desinstala uma última vez, instala a assinada, coloca as chaves uma vez e exporta o backup. Daí em diante toda atualização instala por cima e preserva tudo.
- **Backup criptografado** em Ajustes → Backup e conta: exporta chaves, ajustes, memória, histórico e lembretes num arquivo `.synapsebackup` criptografado com senha definida no aparelho (AES-256-GCM + PBKDF2). Restaurar mostra prévia e só sobrescreve com confirmação. Sem a senha, ninguém abre o backup.
- **Conta (fase seguinte)**: desenho em `docs/ASSINATURA_BACKUP_E_CONTA.md`. Recomendação: login Google com Firebase Spark (grátis, sem cartão) sincronizando o mesmo backup criptografado. Drive esbarra na cota e Supabase grátis pausa sem uso.
- **Versão**: Synapse 1.7.3 (versionCode 23). Sem permissão nova e sem segredo no código.

### Como testar no Poco X7 Pro

1. Cadastrar os quatro secrets de assinatura no GitHub (guia no doc) e gerar o build.
2. Desinstalar o Synapse atual uma última vez e instalar a v1.7.3 assinada.
3. Colocar as chaves em Ajustes e exportar o backup criptografado para Downloads.
4. Instalar a próxima versão assinada por cima: chaves, histórico e memória continuam, sem pedir chave.
5. Restaurar o backup num teste: prévia aparece antes de sobrescrever, senha errada não abre.

## O que mudou na v1.7.2

- **"Abra o site" funciona**: depois que a IA cita um site, "abra o site", "abre o link", "abre a página" e "abre esse" abrem o domínio citado no navegador vivo do Synapse. Palavra genérica nunca vira nome de app — acabou o "app chamado site não encontrado".
- **Dois sites citados, pergunta curta**: se a conversa citou dois domínios (ex.: tenisbard.com.br e netshoes.com.br), o Synapse pergunta qual abrir, numerado, e aceita "o primeiro", "2" ou o nome do site como resposta. Sem site citado, ele pede o link ou o nome do site.
- **Continuação vai para a IA quando é referência**: "faz isso", "manda o link", "e o preço dele", "corrige esse código", "salva isso" e equivalentes não viram ação local burra. Comando local só quando é inequívoco sem contexto; na dúvida, a IA recebe o histórico recente e decide ferramenta ou pergunta curta. "Abra ele" sem site citado também vai para a IA, porque "ele" pode ser um app, um código ou um preço.
- **Site explícito abre direto**: "abra tenisbard.com.br" e "abra https://exemplo.com/pagina" abrem no navegador vivo. "Abra o navegador" mostra a tela do Navegador.
- **App real continua**: "abra o WhatsApp", "abra o app do banco" e "abrir o Banco do Brasil" seguem abrindo app. Prompt longo continua indo para a IA e "liga para 11999998888" continua pedindo confirmação.
- **Regenerar no lugar certo**: fica na última resposta gerada pela IA no turno atual, mesmo com linha de status depois dela; resposta local não ganha Regenerar.
- **Textos sem "aba"**: a barra inferior saiu na v1.7.1, então as orientações agora falam do menu de 3 riscos (Apps, Navegador, Projetos e criar app).
- **Identidade corrigida**: o prompt de sistema dos três providers dizia que o Synapse "só executa as ações que o app oferece", e o modelo entendia que não tinha LLM nem programava. Agora há um prompt compartilhado (`SynapseSystemPrompt`): ele é o agente de IA do Gustavo no Poco X7 Pro, escreve e corrige código no chat, cria rascunho de app e pesquisa na web. Ferramenta de GitHub é fase seguinte, sem dizer que programar é impossível. Nada de mandar abrir Android Studio ou VS Code: compilação é GitHub Actions e instalação é APK. Nome interno de ferramenta não aparece mais para o usuário, e criar app gera o pacote sozinho, sem interrogatório.
- **Versão**: Synapse 1.7.2 (versionCode 22). Sem permissão nova e sem segredo no código.

### Como testar no Poco X7 Pro

1. Instale por cima da v1.7.1 e confirme que chaves, memória e histórico continuam.
2. Pergunte algo que faça a IA citar um site e mande "abra o site": deve abrir o domínio citado no Navegador.
3. Numa conversa com dois sites citados, mande "abra o site": deve perguntar qual, numerado. Responda "o primeiro".
4. Em conversa nova, mande "abra o link": deve pedir o link ou o nome do site, sem falar em app.
5. Mande "faz isso", "manda o link" e "e o preço dele" depois de uma resposta: a IA deve responder pelo contexto, sem erro de app.
6. Confira "abra o WhatsApp", "liga para 11999998888" (cancele) e Regenerar na última resposta da IA.

## O que mudou na v1.7.1

- **Header profissional de uma linha**: menu de 3 riscos à esquerda, Synapse com modelo discreto tocável no chat, nova conversa por ícone e Ajustes à direita. Saiu a versão do topo e a segunda linha âmbar "Automático / + Nova conversa".
- **Drawer lateral real** por toque e gesto: nova conversa, busca, histórico persistente com título, data e prévia, renomear, compartilhar e apagar conversa, atalhos para Chat, Início, Projetos e criar app, Apps, Navegador, Skills, Memória e Ajustes, seção Projetos e rodapé com versão e tema.
- **Histórico de conversas**: nova conversa não apaga a anterior. A conversa única da v1.7.0 é migrada para o histórico sem perder mensagens, fatos, chaves ou ajustes. Busca encontra por título e texto, com ou sem acento.
- **Sem barra inferior duplicada**: a navegação principal é o drawer. Todas as telas continuam acessíveis, incluindo telas próprias de Skills e Memória.
- **Bolha do usuário menor e neutra**: no máximo 80% da largura, sem marrom pesado. Texto longo colado recolhe com "Mostrar tudo / Mostrar menos" para não dominar a tela.
- **CommandParser seguro**: ação local só para comando curto e imperativo claro. Prompt longo, markdown, código, pergunta, várias frases ou anexo vão para a IA. Colar texto com "ligar" e a data 2026-12-11 não vira mais ligação para 20261211. Comandos curtos continuam: "liga para 11999998888" pede confirmação, alarme, lembrete e abrir app funcionam.
- **Preservado**: markdown, copiar, compartilhar texto, regenerar, parar, anexo, ferramentas, chaves, memória e permissões. **Sem permissão nova e sem segredo no código.**
- **Versão**: Synapse 1.7.1 (versionCode 21).

### Como testar no Poco X7 Pro

1. Instale por cima da v1.7.0 e confirme que chaves, memória e conversa anterior continuam.
2. Toque nos 3 riscos: drawer abre com histórico e atalhos. Feche tocando fora e abrindo de novo por gesto da borda.
3. Nova conversa, mande uma mensagem, volte ao drawer e abra a conversa anterior. Busque por uma palavra dela, renomeie, compartilhe e apague uma conversa de teste.
4. Cole um prompt longo contendo "ligar" e "2026-12-11": deve ir para a IA, sem pedir confirmação de ligação.
5. Mande "liga para 11999998888": deve pedir confirmação de ligação. Cancele.
6. Confira markdown, Copiar, Compartilhar, Regenerar e Parar como na v1.7.0.

## O que mudou na v1.7.0 — Fase A + essencial da Fase B (antes do agente de código GitHub)

- **Resposta da IA sem bolha, em largura total**, com avatar/nome discretos. Mensagem do usuário em bolha pequena à direita. Saiu da tela principal o texto de debug ("— via modelo", "Skills: ...", botão "Salvar como TXT" em toda resposta) — isso agora fica no menu **⋮** da mensagem.
- **Markdown de verdade, sem dependência nova** (`ui/MarkdownParser.kt` + `ui/MarkdownText.kt`, com testes): títulos, **negrito**, *itálico*, listas ordenadas/não ordenadas, citação, link clicável, `código inline` e bloco de código com botão **Copiar**. Cerca ``` ainda aberta durante o streaming vira bloco de código, sem mostrar a cerca crua.
- **Ações visíveis embaixo da resposta**: **Copiar**, **Compartilhar** e **Regenerar** (na última resposta). Toque longo abre menu Copiar/Compartilhar/Salvar como TXT/detalhes. Compartilhar agora é **texto nativo do Android** (WhatsApp etc.), não arquivo TXT; Salvar como TXT continua no menu.
- **Regenerar** apaga as respostas depois do último pedido e responde de novo sem duplicar a mensagem do usuário (anexo não é reenviado). **Nova conversa** limpa só as mensagens — fatos, chaves e ajustes ficam.
- **Chat limpo**: saíram os chips Abrir app/Alarme/Lembrete/Ligar/Web de cima do teclado. Topo discreto com seletor de modelo em menu + Nova conversa. Estado vazio com sugestões tocáveis de conversa/código. Input: **+** anexo, campo expansível, **Enviar** ou **Parar** durante a geração.
- **Parar cancela de verdade**: cancela o job da geração, libera a UI na hora, guarda o texto parcial como "[Geração interrompida]" e os provedores (Gemini/NVIDIA/OpenRouter) checam o cancelamento a cada trecho do streaming. Limite honesto: se a rede ficar muda sem mandar trecho novo, a leitura de fundo só percebe no próximo trecho ou no timeout — a tela, porém, libera na hora.
- **Velocidade essencial**: chat comum continua no modelo rápido (Flash/Super VL); código continua no modelo forte. Skill só com pedido relevante (conversa curta não carrega corpo de skill; chat no máximo 1 skill, corpo truncado a 1.800 caracteres). Histórico enviado limitado por mensagens e caracteres (comum: 12 msgs/30 mil caracteres; Ultra: 24/60 mil), fatos preservados. Sem ferramenta, sem segunda chamada (já era assim, conferido). Modo pesquisa de 3 chamadas só para pedido claramente profundo. Fallback 429 rápido primeiro (Super VL/Flash/Ember), Ultra gigante só no fim da fila, sempre avisado. Indicador discreto Pensando/Usando ferramenta/Escrevendo. Streaming atualiza a tela no máximo ~12x/s e sem animação pesada por mensagem.
- **Preservado**: chaves/configurações, memória/fatos, anexo, ferramentas existentes, outras abas e permissões. **Sem permissão nova e sem segredo no código.**
- **Versão**: Synapse 1.7.0 (versionCode 20).

### Como testar no Poco X7 Pro

1. Instale o APK por cima do atual (chaves e memória devem continuar).
2. Nova conversa → toque numa sugestão ou mande "Oi, me ajuda?" — resposta em largura total, sem "via modelo/Skills" na tela.
3. Peça: "Responda com um título, negrito, uma lista e um bloco de código Kotlin" — confira a formatação e o Copiar do bloco.
4. Embaixo da resposta: Copiar, Compartilhar (deve abrir o WhatsApp com **texto**, não arquivo) e Regenerar (não duplica seu pedido).
5. Toque longo numa resposta → menu com Salvar como TXT e detalhes de modelo/skills.
6. Peça uma resposta longa e toque **Parar** no meio — a tela libera e o parcial fica marcado como interrompido.
7. Confira que anexo (+), outras abas e Ajustes continuam como antes.

## O que mudou na v2.6.1 — Copiar mensagens e código no chat (v1.6.1)

- **Copiar mensagem**: o texto da bolha agora é selecionável (SelectionContainer) e o toque longo na bolha copia a mensagem inteira (usuário e Synapse) com Toast "Mensagem copiada". O cartão de erro e a prévia de "Atividade recente" na Home também são selecionáveis e copiáveis por toque longo.
- **Copiar código**: blocos cercados por ``` nas respostas da IA são renderizados separados, com fundo próprio, fonte monospace e botão "Copiar" no topo do bloco, que copia só aquele código (Toast "Código copiado"). O toque longo na bolha continua copiando a mensagem inteira. Mensagens sem código não mudam.
- **"Salvar como TXT" corrigido**: o chooser de envio não abria porque o FLAG_ACTIVITY_NEW_TASK estava só no intent interno — o createChooser cria um intent novo sem as flags, e o startActivity a partir do Application lançava AndroidRuntimeException (o arquivo já era salvo, por isso a mensagem dizia que foi salvo). A flag agora vai no intent do chooser, e a falha é registrada no log.
- **Versão**: Synapse 1.6.1 (versionCode 19).

## O que mudou na v2.6.0 — Caminho A: Design System + Chat + Ajustes + Web + Criar + Home + Apps + Barra (v1.6.0)

- **Design System "Synapse Machine"**: `Color.kt` (fundo `#0F1115`, surface `#1C1F26`, primary âmbar `#EAB308`, com variante clara), `Type.kt` (tipografia completa) e `Theme.kt` (ColorScheme + Typography + Shapes, com ajuste das barras do sistema via WindowCompat). A paleta âmbar da v1.5.9 foi descartada — esta versão não será enviada.
- **Chat refeito**: TopBar com título "Synapse" + versão "v1.6.0" sobre `surfaceContainer`; bolhas `Surface` 16.dp com canto reto, largura máxima 85%; erro com fundo transparente e borda `error`; input em pílula 28.dp sem borda com anexo dentro e Enviar circular (`FilledIconButton`); estado vazio "Como posso ajudar hoje?"; `collectAsStateWithLifecycle()` no Chat.
- **Console de Execução**: área colapsável acima do input com o log real das ferramentas executadas (`[12:05] → Abrindo WhatsApp...` / `[12:05] ✓ WhatsApp aberto`), alimentado pelo ViewModel ao redor de cada `ToolExecutor.execute` — nunca lista estática. Limpo a cada novo envio.
- **Ajustes refeitos**: seção "Preferências" com Switches (Tema Escuro, Modo Real, Skills Automáticas) no lugar dos Checkboxes; seção "Chaves de IA" com um ApiKeyCard por provedor (Gemini, OpenRouter, NVIDIA) com ponto de status, descrição, ajuda expansível no "?", mostrar/ocultar chave e "Apagar chave salva" (marca para apagar ao salvar); botão "Salvar Ajustes" em pílula 28.dp fixo no rodapé. Skills, Neon, memória e notas mantidos.
- **Web refeita**: barra de endereço em pílula 28.dp sem borda com ícone Language e botão Ir circular primary; atalhos como AssistChip sem borda em surfaceVariant; estado vazio centralizado com ícone em surfaceVariant. O WebView real e os controles (Voltar, Ler página, Assumir controle) foram mantidos.
- **Criar refeito**: header headlineMedium, labels acima de cada campo, OutlinedTextFields 16.dp com surface, botão "Gerar projeto" em pílula 28.dp com CircularProgressIndicator enquanto gera. Geração, resultado e compartilhamento do projeto mantidos.
- **Home refeita**: header "Bem-vindo de volta" + "Synapse" headlineLarge, gradiente vertical sutil background → surfaceContainer, cartão "Status do Sistema" 20.dp (chaves X de 3, Modo Real, skills ativas), 4 QuickActionCards (Chat, Abrir app, Alarme, Lembrete) e "Atividade recente" com as 3 últimas mensagens. Diálogos de alarme/lembrete e o aviso "Sem chave de IA" mantidos.
- **Apps refeita**: título headlineMedium, busca em pílula 28.dp sem borda, grid de 4 colunas com key = packageName e ícone real do app (Drawable do PackageManager → Bitmap → ImageBitmap), estado vazio "Nenhum app encontrado". "Abrir app por nome" mantido.
- **Barra inferior refeita**: NavigationBar com fundo surfaceContainer, item selecionado em primary (texto Bold) com pílula primaryContainer atrás do ícone, não selecionado em onSurfaceVariant. O clique continua navegando via NavigationBarItem (a referência sem .clickable não navegaria).
- **Estado vazio de verdade**: o ViewModel não injeta mais a mensagem de boas-vindas no init — instalações novas começam com a lista vazia e o EmptyChatState ("Como posso ajudar hoje?"). Histórico salvo continua aparecendo.
- **Versão**: Synapse 1.6.0 (versionCode 18).


- **Resposta da IA em streaming de verdade (SSE)**: Gemini (`:streamGenerateContent`), NVIDIA e OpenRouter (`"stream": true`) mandam a resposta em eventos `data: {...}` e a bolha cresce na tela enquanto a IA escreve. O parser de tool calls continua rodando só sobre o texto final.
- **Indicador de digitação**: enquanto a IA responde e o texto ainda não começou a aparecer, uma bolha com três pontos pulsando.
- **Mensagens animadas**: cada bolha entra com fade + leve slide; a lista anima inserções com `animateItem()`; trocar de aba tem fade + slide curto.
- **Bolhas com identidade**: resposta da IA em `surfaceVariant` com o canto superior-esquerdo reto; mensagem do usuário em `primary` (texto em `onPrimary`) com o canto superior-direito reto; sombra suave; largura máxima de 80%.
- **Input com micro-feedback**: botão Enviar encolhe ao pressionar e fica transparente quando o campo está vazio (e desabilitado); a borda do campo anima entre `outline` e `primary` no foco.

## O que mudou na v2.5.5 — Alarmes e lembretes disparam de verdade (v1.5.7)

- **Permissão de alarme exato pedida na hora**: antes, sem a permissão o app caía silenciosamente para o alarme impreciso e o aviso podia não tocar. Agora o `PhoneActions` abre a tela de concessão (`ACTION_REQUEST_SCHEDULE_EXACT_ALARM`) na primeira vez; depois de conceder, o alarme usa `setExactAndAllowWhileIdle`.
- **Sobrevive a reiniciar o celular**: cada alarme/lembrete do Synapse é salvo no `ReminderStore` (SharedPreferences) e o novo `BootReceiver` reagenda tudo no boot. Alarmes do app de Relógio não precisam disso — o próprio Relógio sobrevive ao boot.
- **Isenção de otimização de bateria**: na primeira criação de alarme/lembrete o app pede a isenção (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`), para o HyperOS/MIUI não matar o alarme em repouso. Em aparelho sem essa tela, segue sem ela.
- **App de Relógio encontrável no Android 11+**: o `<queries>` do manifesto agora declara `ACTION_SET_ALARM`, então o `resolveActivity()` acha o Relógio quando ele existe.

## O que mudou na v2.5.4 — Corrige os 2 testes que o CI da v1.5.5 expôs (v1.5.6)

O build #132 da v1.5.5 falhou em 2 testes antigos que já estavam quebrados — o CI antigo não rodava testes, então ninguém via. Os 99 outros passaram e o APK compilou. Aqui os 2 são corrigidos no código de produção, não no teste:

- **"liga para..." agora liga de verdade**: o `CommandParser` só reconhecia "ligar" e "ligue", mas não "liga" ("liga para 11999998888"). O teste `chainedCommandsSplit` dividia certo em 2 partes, mas a segunda não virava `ParsedAction.Call`. Agora "liga " também entra no ramo de ligação.
- **Busca web com título certo**: o `DuckDuckGoParser` pegava o título do grupo errado do regex — usava o `href` (o link de redirecionamento `/l/?uddg=...`) em vez do texto do link ("Tênis Bard"). A URL já estava certa (o `unwrap` funcionava); só o título estava trocado. Agora o título vem do texto da âncora.

## O que mudou na v2.5.3 — Correções seguras da auditoria do Ultra (v1.5.5)

Esta versão corrige, de forma mínima e segura, os problemas que a auditoria do Nemotron Ultra apontou na v1.5.4 — **sem** o refatoramento grande (ChatOrchestrator) que o Ultra propôs, porque aquele código não compilava: usava campos que não existem no `SettingsStore`, funções privadas chamadas de fora e `./gradlew` (o repo não tem `gradlew`). Nada disso entrou aqui.

- **Tema claro/escuro de verdade**: novo toggle "Tema escuro" em Ajustes, guardado criptografado no `SettingsStore` (`darkTheme`, padrão ligado). O `MainActivity` passa o tema para o `SynapseTheme`, que agora tem paleta clara de verdade (mesmo âmbar, versão clara). Desligar o toggle muda o app inteiro para o tema claro.
- **Canais de notificação criados no `onCreate`**: o `MainActivity` cria os canais `synapse_alarms` e `synapse_reminders` (IMPORTANCE_HIGH) antes de qualquer receiver disparar. Os receivers continuam criando o próprio canal ao receber — criar duas vezes é seguro.
- **Limites de contexto por provedor**: `ProjectContext` ganhou `MAX_PROJECT_CHARS_NIM` (600 mil), `MAX_PROJECT_CHARS_OPENROUTER` (120 mil), `MAX_PROJECT_CHARS_GEMINI` (120 mil) e `maxProjectCharsFor(providerId)`, com sobrecarga `buildProjectContext(project, providerId)`. O `buildProjectContext(project)` de sempre continua igual (limite NIM, 600 mil) — nenhum chamador mudou.
- **CI roda os testes**: o workflow do GitHub Actions agora roda `gradle testDebugUnitTest` depois do build e sobe o relatório de testes (`test-report`, 7 dias). Continua usando `gradle`, **não** `./gradlew` — o repo não tem o arquivo `gradlew`.
- **Testes corrigidos e novos (11 arquivos de teste: 9 originais + 2 novos)**: `SkillRegistryTest` esperava 26 skills e foi corrigido para **28 skills** (27 roteáveis + 1 core), com checagem de que `agir-por-gustavo` e `nao-repetir-erros` estão no catálogo; `AiRouterTest` perdeu a anotação `@Test` duplicada; novos `AttachmentMimeTest` e `ProjectContextTest`, ambos puros de JVM (sem Context Android falso).
- **Contagem de skills corrigida**: são **28 skills**, não 27 — a mensagem de boas-vindas e o comentário no `SynapseViewModel` foram corrigidos.
- **Sem mudança no resto**: anexo, TXT, roteador, modelos e telas continuam iguais aos da v1.5.4.

## O que mudou na v2.5.2 — Anexar arquivo no chat + Salvar como TXT (v1.5.4)

- **Anexar arquivo no chat**: botão de anexo (+) ao lado do campo de texto do chat. Abre o seletor do Android (sem permissão nova) e aceita `.kt, .java, .kts, .txt, .md, .json, .xml, .gradle, .properties`, até 2 MB. Tipo não aceito ou arquivo grande demais: aviso em português na tela, sem anexar. Depois de escolher, aparece um chip com nome + tamanho e um X para remover antes de enviar. Ao enviar, o conteúdo do arquivo vai junto no pedido à IA (pelo `ProjectContext.attachmentBlock`, com o nome do arquivo), e o anexo some — vale para uma mensagem só e o conteúdo nunca é salvo no `MemoryStore` (só o nome aparece no balão do usuário). Se o arquivo passar de 60 mil caracteres, o corte guarda começo e fim e avisa no chat — nunca silencioso.
- **Salvar como TXT**: cada resposta da IA no chat tem um botão "Salvar como TXT". Toca, o app grava a resposta num arquivo `synapse-resposta-AAAAMMDD-HHmm.txt` de verdade no celular e abre a tela de envio do Android (WhatsApp etc.) com o arquivo anexado, via FileProvider. Na aba Criar app, o projeto gerado tem o botão "Criar TXT do projeto", que junta todos os arquivos num só TXT (`synapse-projeto-<nome>-AAAAMMDD-HHmm.txt`). Se o arquivo não puder ser criado, o texto vai direto pela mesma tela de envio.
- **Sem mudança no resto**: só o anexo e o TXT são novos; roteador, modelos, skills e telas continuam iguais aos da v1.5.3.

## O que mudou na v2.5.1 — Nemotron Ultra como cérebro de código + skill "Agir por Gustavo" (v1.5.3)

- **Ultra agora é o padrão para código**: no modo Automático, pedido de código vai primeiro para o Nemotron 3 Ultra via NVIDIA NIM (`nvidia/nemotron-3-ultra-550b-a55b`, ~10.000 req/dia), depois para o mesmo Ultra via OpenRouter (`nvidia/nemotron-3-ultra-550b-a55b:free`, 50 req/dia), e só então para o Nemotron 3.5 Super VL (fallback rápido), Muse Ember e Gemini 3.8 Flash. Troca de velocidade por força: o Ultra é mais lento (~29 tok/s contra ~106 tok/s do Super VL), mas é o gratuito mais forte para código longo e raciocínio — por isso ele lidera código, e pergunta rápida continua no Flash/Super VL.
- **Contexto de 1M usado de verdade (novo `ai/ProjectContext.kt`)**: até a v1.5.2 o app mandava só as últimas 10 mensagens para o modelo. Agora, para o Ultra, vão até 40 mensagens / 120 mil caracteres, e quando o pedido é de código e já existe um projeto gerado no celular, o conteúdo COMPLETO dos arquivos dele vai junto (até 600 mil caracteres, ~150 mil tokens — bem dentro do 1M), com os arquivos .kt primeiro. Se o projeto passar do orçamento, o corte é por arquivo e avisado no texto — nunca silencioso. O Ultra também ganhou `max_tokens` 32768 e tempo de leitura de 120s, para devolver arquivos completos sem cortar no meio.
- **Bug corrigido: a chave da NVIDIA não era salva.** O `saveSettings` recebia a chave da NVIDIA e o pedido de apagar, mas nunca escrevia no `SettingsStore` — a chave digitada em Ajustes era descartada e o Nemotron via NVIDIA nunca ativava. Agora salva e apaga de verdade, e a mensagem de "Ajustes salvos" lista a NVIDIA junto com Gemini e OpenRouter.
- **Bug corrigido: a correção de código não mandava o código.** O `attemptCodeFix` pedia o arquivo completo corrigido sem mandar o conteúdo do arquivo — o modelo tinha que adivinhar. Agora o arquivo completo vai no pedido.
- **Bug corrigido: o fallback no 429 não tinha o Ultra via NVIDIA.** A cadeia era Super VL NIM → Super VL OpenRouter → Ultra OpenRouter → Ember → Flash. Agora é Ultra NIM → Ultra OpenRouter → Super VL NIM → Super VL OpenRouter → Muse Ember → Flash, sempre grátis, nunca modelo pago.
- **Nova skill "Agir por Gustavo" (27ª skill)**: em `app/src/main/assets/skills/agir-por-gustavo/SKILL.md`, em pt-BR, registrada no `SkillRegistry` e ativada sozinha quando o Gustavo pede "faz isso por mim", "resolve pra mim", "cuida disso". Regras duras: nunca pagar/comprar/assinar nada sem ele aprovar; nunca mandar senha, chave, CPF ou dado de cartão no chat ou para terceiros; sempre confirmar antes de enviar mensagem/e-mail para outra pessoa; sempre contar no final o que foi feito, o que falhou e o que precisa dele; quebrar o pedido em passos, verificar cada um, tentar uma vez por outro caminho se falhar, depois perguntar.
- **Sem mudança de visual nesta versão**: a interface continua a da v1.5.2, só o título passa para v1.5.3.

## O que mudou na v2.5 — Nemotron grátis no modo Automático (v1.5.2)

- **Nemotron 3.5 Super VL e Nemotron 3 Ultra, grátis**: dois modelos da NVIDIA, com 1M de contexto, entram no catálogo — via OpenRouter (`nvidia/nemotron-3.5-super-vl:free` e `nvidia/nemotron-3-ultra-550b-a55b:free`, limite grátis 50 requisições/dia) e direto na NVIDIA NIM (`nvidia/nemotron-3.5-super-vl-120b-a12b` e `nvidia/nemotron-3-ultra-550b-a55b`, chave grátis `nvapi-…` em build.nvidia.com, sem cartão, ~40 req/min e ~10.000 req/dia). Os ids da NIM **não** têm o sufixo `:free` — esse sufixo só existe no OpenRouter.
- **Padrão novo para código**: no modo Automático, pedido de código vai primeiro para o Nemotron 3.5 Super VL via NVIDIA (se a chave estiver configurada), depois para o mesmo modelo via OpenRouter, depois Muse Ember e Gemini 3.8 Flash. O Ultra fica como segunda opção manual (mais forte, mais lento). Muse Ember e Flint continuam como fallback gratuito.
- **Chave da NVIDIA em Ajustes**: campo próprio, guardado em armazenamento criptografado como as outras chaves, nunca no código. Sem a chave, a tela diz onde pegar grátis. O fallback no 429 agora tenta Nemotron (NVIDIA → OpenRouter → Ultra → Muse Ember → Flash), nunca um modelo pago.
- **Correção do upload da v1.5.1**: os 4 arquivos que faltavam no GitHub (`MemoryStore.kt`, `SettingsStore.kt`, `SynapseScreens.kt`, `AiRouterTest.kt`) foram enviados — o repositório não compilava porque o `SynapseViewModel` novo chamava `ChatMessage(isError = true)` e o `MemoryStore` antigo não tinha esse campo.
- **Texto corrigido em Ajustes**: a chave do Gemini libera só o Flash grátis — Neon e Hydrogen são pagos e não funcionam com a chave grátis (antes a tela dizia que liberava os dois).

## O que mudou na v2.4.1 — chat que funciona com chave grátis (v1.5.1)

- **Causa do 429 corrigida**: Neon e Hydrogen são modelos pagos (US$ 3/US$ 15 e US$ 1,50/US$ 7,50 por 1M de tokens) e a chave grátis do Google AI Studio tem cota 0 para eles — o Google responde 429. O app marcava o Hydrogen como grátis e o modo Automático mandava tudo para ele, então até um "oi" falhava. Agora Neon e Hydrogen são "Pago" no catálogo e o modo Automático nunca escolhe um modelo pago sozinho: usa o Gemini 3.8 Flash (grátis, com chave do Google) ou o Muse Ember (grátis, no OpenRouter).
- **DeepSeek morto removido**: `deepseek/deepseek-chat:free` não existe no catálogo do OpenRouter (verificado ao vivo) — era um slug morto. Os gratuitos agora são `meta/muse-ember-1.1:free` (padrão) e `recursive/flint-v1.1:free`, ambos com preço 0 no catálogo ao vivo. O slug do Kimi também foi corrigido (`moonshotai/kimi-k3.1` não existe; o certo é `moonshotai/kimi-k3`).
- **Fallback automático no 429**: se o modelo escolhido (mesmo um pago tocado à mão) responder 429, o app tenta uma vez o modelo gratuito e avisa na conversa ("estava sem cota, então respondi com o..."). O rótulo "— via modelo" sempre mostra quem respondeu de verdade.
- **Erros específicos, sem culpar a chave**: o app lê o `error.message` do provedor e mostra o motivo real — 429 diz que a chave grátis não cobre modelos pagos, 404 diz modelo não encontrado, 401/403 diz chave inválida. O texto genérico "Verifique a chave em Ajustes" não aparece mais.
- **Chat polido**: erros da IA aparecem num cartão próprio (borda e ícone de aviso), não num balão cinza; a lista de mensagens tem margem no topo e embaixo (nenhum balão cortado na borda); as fileiras de chips rolam até o fim sem cortar o último; mensagens idênticas seguidas de "Ajustes salvos" não se repetem mais.

## O que mudou na v2.4 — redesign "Central de Comando" (v1.5.0)

- **Início como primeira tela**: cartão de status (chaves configuradas, Modo Real, skills ativas), ações rápidas (Abrir app, Alarme, Lembrete, Web) e atividade recente. Alarme e lembrete abrem um diálogo na hora, sem precisar digitar o comando no chat.
- **Barra inferior refeita**: 5 destinos com ícone e nome curto — Início, Chat, Apps, Criar, Web. O problema das etiquetas verticais acabou: não há mais botão de texto sem ícone. Ajustes saíram da barra e abrem pela engrenagem no topo.
- **Skills dentro de Ajustes**: a lista completa das 26 skills (só leitura) fica na tela de Ajustes. A linha "Skills: X • Y" embaixo de cada resposta da IA continua.
- **Chat em ordem**: seletor de modelo compacto logo abaixo do topo, mensagens no meio, ações rápidas logo acima do campo de texto e o campo fixo embaixo. O aviso de "sem chave" virou um banner que pode ser dispensado. Mensagens agora têm balões (as suas à direita, as do Synapse à esquerda).
- **Alarme corrigido**: o app checa antes se algum app de relógio responde ao pedido do sistema; no Poco/HyperOS nada responde, então o alarme é criado dentro do Synapse com o AlarmManager (novo `AlarmReceiver`) e avisa com notificação sonora na hora. Se falhar, o erro aparece com o motivo, em vez de uma mensagem genérica.
- **Web sem tela branca**: a aba Web abre com barra de endereço no topo e atalhos (Google, Bard, YouTube, OLX, Mercado Livre). Enquanto nenhuma página foi aberta, aparece um estado vazio com texto — nunca um WebView em branco.
- **Criar app em ordem**: a descrição vem primeiro (campo grande), depois nome e pacote, um botão grande "Gerar projeto", estado visível enquanto gera e um cartão com o resultado (pasta, arquivos, passos do GitHub).
- **Visual sóbrio**: fundo neutro quente, texto quase branco e um único acento contido (âmbar). Sem gradiente roxo/azul, sem cartão brilhando, sem emoji decorativo. O app precisa parecer uma ferramenta profissional acabada, não uma demonstração.
- **Sem permissão nova**: o `AlarmReceiver` usa o AlarmManager, que já era usado pelos lembretes. Permissões continuam as mesmas da v1.

## O que mudou na v2.3 — uso da web e navegador vivo (protótipo)

- **Ferramentas web no mesmo ciclo de ferramentas da v2.1** (o modelo pede num bloco ```` ```tool ````, o app executa e devolve o resultado):
  - `web_search` — busca na web sem chave e sem cadastro: usa o endpoint HTML do DuckDuckGo (`html.duckduckgo.com/html/`), com User-Agent de navegador. Devolve títulos, resumos e links. Se o DuckDuckGo bloquear ou a rede falhar, o erro vem em português e o app avisa — nunca inventa resultado.
  - `fetch_page` — lê o texto de uma página (título + texto legível, cortado em ~8000 caracteres) para o modelo resumir ou responder sobre ela.
  - `open_in_browser` — abre um link no navegador do celular (fora do Synapse).
  - Pedidos com "pesquise", "compare", links ou "abre o site" passam a rotear para essas ferramentas, e a pesquisa em várias passadas (v2.1) usa a busca de verdade quando a pergunta é de web, citando as fontes.
- **Navegador vivo (protótipo) — aba Web**: um WebView dentro do app, que a IA dirige por JavaScript e que o usuário pode assumir a qualquer momento. Ferramentas: `browse_open` (abrir URL), `browse_read` (ler título, texto visível e elementos clicáveis), `browse_tap` (tocar num botão/link pelo índice), `browse_type` (digitar num campo) e `browse_navigate` (ir para outra URL). Na tela há "Assumir controle" (a IA para de mexer na página) e "Devolver o controle à IA".
- **Limites honestos do navegador vivo**: a IA só enxerga o que o JavaScript devolve (título, texto visível, elementos clicáveis) — ela não "vê" a página como uma pessoa. Login, CAPTCHA e sites com proteção anti-robô travam a IA; nesses casos o app avisa e pede para o usuário assumir o controle, em vez de fingir que conseguiu. Cada comando tem limite de 15 segundos. É um protótipo: funciona bem em páginas simples e de leitura, e pede ajuda do usuário no resto.
- **Sem permissão nova**: só INTERNET (já existia desde a v1). Sem root, sem chave nova — a busca na web não precisa de chave.

## O que mudou na v2.2 — 26 skills com ativação automática

- **26 skills embutidas** (em `app/src/main/assets/skills/`): programação (TDD, depuração sistemática, verificação, revisão de código, design, código limpo, arquitetura), IA (criar skills, testar app), meta-skills (destilar conteúdo em skill, auto-aperfeiçoamento), estratégia (brainstorming, planos, estratégia Rumelt, descoberta e estratégia de produto, validação de ideia, Mom Test, pesquisa de mercado, análise de produto), pesquisa (fluxo e desenho de pesquisa) e conversa (diálogo equilibrado, grill-me, alinhamento pessoal).
- **Ativação automática — sem botão por skill**: o roteador (`skills/SkillRouter.kt`) lê o pedido, pontua as skills por palavras-chave (português + inglês) e injeta no prompt do modelo no máximo 2 corpos de skill por resposta. Exemplos: "o app travou com um bug" ativa Depuração Sistemática; "revise este código" ativa Revisão de Código; "vale a pena construir essa ideia?" ativa Validação de Ideia. Cada resposta mostra as skills usadas ("Skills: Depuração Sistemática • Modo Real") ou "Skills: nenhuma específica".
- **Modo Real**: o "honest-feedback" não é roteado — suas regras ficam sempre no prompt base enquanto o botão "Modo Real" estiver ligado (padrão: ligado). Direto, sem bajulação, dizendo quando uma ideia está errada e por quê, sempre em pt-BR.
- **Skills em Ajustes** (desde a v2.4; antes era uma aba): lista read-only das 26 skills com nome, categoria e descrição, mais a nota de que a ativação é automática.
- **Ajustes**: só dois botões mestres — "Modo Real" (padrão ligado) e "Skills automáticas" (padrão ligado). Desligar "Skills automáticas" para de injetar corpos de skill; o Modo Real continua valendo se estiver ligado.
- **Licenças**: skills adaptadas de projetos abertos no GitHub (MIT e Apache 2.0), com fonte anotada em cada arquivo. As skills Market Research e Product Analytics (borghei/Claude-Skills, MIT + Commons Clause) podem ser usadas dentro do Synapse, mas **não podem ser vendidas nem oferecidas como serviço pago**.

## O que mudou na v2

- **Várias IAs no mesmo chat**: além do Gemini direto, o Synapse agora fala com Claude, GPT, Muse Ember, Kimi, GLM e Grok através do OpenRouter — uma só chave do OpenRouter libera todos eles. Cada resposta mostra qual modelo respondeu (ex.: "— via Claude Fable 5.2").
- **Modo Automático (padrão)**: o Synapse escolhe a melhor IA para cada pedido — e nunca escolhe um modelo pago sozinho (desde a v2.4.1). Pedido de código vai para o Nemotron 3.5 Super VL (grátis, via NVIDIA ou OpenRouter) ou o Gemini 3.8 Flash (grátis); pergunta rápida e o resto vão para o Flash ou o Nemotron. Modelos pagos (Neon, Hydrogen, Claude Fable...) só respondem quando você toca neles no seletor.
- **Escolha manual**: na tela de conversa há botões para fixar um modelo — Automático, Nemotron 3.5 • Grátis, Nemotron Ultra • Grátis, Neon • Pago, Claude Fable • Pago, GPT Sol • Pago, Muse Ember • Grátis ou Flash • Grátis.
- **Modelos grátis marcados**: na lista, os modelos gratuitos aparecem como "Grátis" e os pagos como "Pago (créditos OpenRouter)" ou "Pago (plano Google)".

## Modelos (catálogo em `ai/ModelCatalog.kt`)

| Modelo | Provedor | Custo | Melhor para |
|---|---|---|---|
| Gemini 4 Neon | Gemini direto | Pago (a chave grátis NÃO cobre) | Código |
| Gemini 4 Hydrogen | Gemini direto | Pago (a chave grátis NÃO cobre) | Perguntas rápidas |
| Gemini 3.8 Flash | Gemini direto | Grátis | Conversa geral |
| Claude Fable 5.2 | OpenRouter | Pago | Código (projetos grandes) |
| Claude Opus 5.5 | OpenRouter | Pago | Código (trabalho longo) |
| Claude Sonnet 5.5 | OpenRouter | Pago | Conversa geral |
| GPT-6.2 Astra | OpenRouter | Pago | Código (tarefas difíceis) |
| GPT-6.2 Sol | OpenRouter | Pago | Código (bom e barato) |
| Nemotron 3.5 Super VL | OpenRouter | **Grátis** | Código |
| Nemotron 3 Ultra | OpenRouter | **Grátis** | Código |
| Nemotron 3.5 Super VL (via NVIDIA) | NVIDIA NIM | **Grátis** | Código |
| Nemotron 3 Ultra (via NVIDIA) | NVIDIA NIM | **Grátis** | Código |
| Muse Ember | OpenRouter | **Grátis** | Código |
| Flint | OpenRouter | **Grátis** | Código |
| Kimi K3 | OpenRouter | Pago | Código |
| GLM-5.4 | OpenRouter | Pago | Código |
| Grok 4.7 | OpenRouter | Pago | Conversa geral |
| Gemini 4 Neon (via OpenRouter) | OpenRouter | Pago | Código (sem chave do Gemini) |

Se um modelo mudar de nome no provedor, basta trocar o `id` dele no `ModelCatalog.kt`.

## Chaves da IA

As chaves são digitadas dentro do app, em Ajustes, e ficam guardadas só no celular, em armazenamento criptografado. Elas nunca ficam no código nem em nenhum arquivo do repositório, e só são enviadas do celular para a API de cada provedor.

- **Chave do Gemini** — grátis no Google AI Studio (aistudio.google.com). Libera o Gemini 3.8 Flash (grátis). Neon e Hydrogen são pagos e não funcionam com a chave grátis.
- **Chave do OpenRouter** — conta grátis em openrouter.ai (a chave começa com `sk-or-…`). Uma só chave libera Claude, GPT, Nemotron, Muse Ember e os demais. Os modelos grátis, como o Nemotron 3.5 Super VL, funcionam sem cartão; os pagos precisam de créditos na conta.
- **Chave da NVIDIA** — grátis em build.nvidia.com (a chave começa com `nvapi-…`, sem cartão). Libera o Nemotron 3.5 Super VL e o Nemotron 3 Ultra direto na NVIDIA, com limite bem maior (~10.000 requisições/dia) que o do OpenRouter (50/dia). Sem ela, o mesmo Nemotron funciona via OpenRouter.

Sem nenhuma chave, o chat explica o que falta e continua funcionando para comandos e ações no celular. Se um provedor der erro (chave inválida, sem créditos, limite atingido, sem internet), o app mostra o problema em português e sugere o que fazer, em vez de travar.

## O que continua igual à v1

- **Prioridade — abrir apps e executar ações**: aba **Apps** com a lista de apps instalados para abrir com um toque, ou peça no chat, por exemplo: "abre o WhatsApp" ou "abre o WhatsApp e depois liga para a Maria".
- **Ações secundárias**: alarme ("alarme às 7:30"), lembrete ("lembre-me de beber água em 10 minutos") e ligação ("ligar para 11999998888"). A ligação sempre pede confirmação dentro do app antes de discar; se a permissão de ligação não for concedida, o app abre o discador com o número preenchido.
- **Memória**: conversas e fatos guardados só no celular (arquivo local). Em Ajustes há um campo opcional para a URL do Neon, vazio por padrão, para uma futura sincronização — nada é enviado sem você configurar.
- **Criar app**: aba para descrever um app e gerar um projeto Android inicial no celular, com os passos para enviar ao GitHub e compilar na nuvem. O celular não compila apps sozinho.

## Permissões

Somente INTERNET, CALL_PHONE, SET_ALARM, POST_NOTIFICATIONS e SCHEDULE_EXACT_ALARM. Sem root. O Synapse executa ações com as permissões que você conceder e não controla o celular inteiro.

## O que mudou na v2.1 — mecanismos de agente (padrões conhecidos, sem copiar código de outros apps)

A inteligência dos modelos fica no servidor deles, não no APK — então a v2.1 traz os **mecanismos** que fazem os agentes fortes (Claude Code, Codex, Gemini CLI), implementados do zero sobre o Synapse:

- **Chamada de ferramentas (tool calling)**: o modelo pode pedir ferramentas do Synapse num bloco ```` ```tool {"name": "...", "args": {...}}` ````. Ferramentas: `open_app`, `list_apps`, `set_alarm`, `set_reminder`, `save_fact`, `recall_facts`, `create_app_draft`. O app executa cada uma com as ações que já existiam, mostra "✓ ..." no chat e devolve os resultados ao modelo para a resposta final. No máximo 2 rodadas de ferramentas por mensagem. Não existe ferramenta de ligação: ligar continua pedindo confirmação dentro do app.
- **Plano → agir → observar**: pedidos com vários passos ("crie um app", "crie um jogo", "passo a passo", "...e depois...") fazem o modelo escrever um plano numerado de no máximo 6 passos; o Synapse executa passo a passo, mostra "Passo 2/4: ..." no chat, tenta de novo uma vez o passo que falhar (com uma versão mais simples) e pede ao modelo um resumo do que foi feito. Perguntas simples não disparam o plano.
- **Autoverificação do código gerado**: depois de gerar um rascunho de app, o Synapse confere se todos os arquivos existem, se o Kotlin está com chaves equilibradas e se o XML está com tags equilibradas. Se algo falhar e houver chave configurada, ele pede ao modelo o arquivo corrigido **uma vez** e confere de novo, avisando o resultado em português.
- **Pesquisa em várias passadas**: perguntas com "pesquise", "compare", "explique em detalhes" ou "qual é melhor" rodam em até 3 chamadas seguidas — dividir em sub-perguntas, responder cada uma e juntar tudo numa resposta final — com "Pesquisando (passo X/3)…" na tela. Só usa os modelos de chat, sem busca na web.

## Compilar na nuvem

Toda vez que algo é enviado para a branch `main`, o GitHub Actions compila o APK de depuração e o disponibiliza em Actions → Artifacts (`synapse-debug-apk`).

- App: **Synapse 1.5.8** (versionCode 16)
- Pacote: `com.meuapp`
- minSdk 24, compileSdk 34, targetSdk 34
