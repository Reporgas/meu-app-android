# ERROS DO SYNAPSE — NÃO REPETIR NUNCA

Este arquivo é a memória de erros do Synapse. Toda IA que programar o Synapse DEVE ler este arquivo antes de escrever qualquer linha de código e conferir cada item antes de entregar.

Anexe este arquivo junto com o ZIP do projeto. Se você é o Synapse, esta lista também está embutida como skill `nao-repetir-erros`.

## Regra de ouro
Antes de entregar, faça uma busca no código por aspas duplas dentro de strings e por campos novos sem atualizar todos os usos. Se achar qualquer item desta lista, corrija antes de entregar. Nunca entregue código que não compila no GitHub Actions.

## Erros que já quebraram o build

### 1. Aspas dentro de string Kotlin — QUEBROU o build #103 (v1.5.2)
- Onde: `SynapseScreens.kt`, linhas 845-846
- O que era: `(começa com "nvapi-")` dentro de uma string `"..."`
- Por que quebrou: aspas duplas dentro de aspas duplas, sem escapar, fecham a string no meio.
- Correção: usar aspas simples — `(começa com 'nvapi-')` — ou escapar `\"nvapi-\"`.
- Regra: NUNCA escreva `"..."` dentro de uma string Kotlin. Use `'...'` ou `\"`.

### 2. Aspas dentro de string Kotlin, de novo — QUEBROU o build #111 (v1.5.3)
- Onde: `SynapseViewModel.kt`, linha 130
- O que era: `e a nova skill "Agir por Gustavo": quando você pede "faz isso por mim", eu monto...`
- Por que quebrou: mesmo erro do item 1, em outro arquivo. O compilador tratou "Agir", "por", "isso", "mim" como código.
- Correção: aspas simples — `'Agir por Gustavo'` e `'faz isso por mim'`.
- Regra: o erro do item 1 se repete em qualquer arquivo. Conferir TODOS os arquivos, não só o que foi alterado.

### 3. Campo novo sem atualizar todos os usos — QUEBROU o build (v1.5.1)
- Onde: `ChatMessage(isError=true)` no ViewModel, mas o `MemoryStore` antigo não tinha o campo `isError`.
- Correção: ao criar ou mudar um campo numa data class, atualizar TODOS os usos no projeto inteiro.
- Regra: buscar o nome da classe/campo em todo o projeto antes de entregar.

### 4. `return` dentro de `when` onde não devia
- O que era: `return` dentro de um `when` que não era uma função com retorno direto.
- Regra: revisar todo `when` com `return` antes de entregar.

## Erros que quebraram o funcionamento (sem quebrar o build)

### 5. Gemini 4 Hydrogen marcado como GRÁTIS
- Hydrogen é PAGO. Chave grátis do Google AI Studio dá erro 429 nele.
- Regra: no catálogo, Hydrogen = PAGO, Neon = PAGO. Grátis de verdade: Gemini 3.8 Flash, Muse Ember, Flint, Nemotron (via NVIDIA/OpenRouter).

### 6. Gemini 4 Neon usado com chave grátis
- Neon é PAGO, sem free tier. Chave grátis dá 429.
- Regra: o roteador automático NUNCA escolhe modelo pago. Neon só com chave paga / assinatura Pro.

### 7. Slug de modelo inventado / inexistente
- `deepseek/deepseek-chat:free` e `deepseek-r1:free` NÃO existem no OpenRouter.
- Slugs verificados (não inventar outros):
  - OpenRouter: `nvidia/nemotron-3.5-super-vl:free`, `nvidia/nemotron-3-ultra-550b-a55b:free`, `meta/muse-ember-1.1:free`, `recursive/flint-v1.1:free`
  - NVIDIA NIM (SEM `:free`): `nvidia/nemotron-3.5-super-vl-120b-a12b`, `nvidia/nemotron-3-ultra-550b-a55b`
- Regra: antes de usar um slug, conferir na lista oficial. Se não está verificado, não usa.

### 8. Chave da NVIDIA não era salva em Ajustes (v1.5.2)
- O `saveSettings` recebia a chave mas nunca escrevia no `SettingsStore`. A chave era descartada e o Nemotron via NVIDIA nunca ativava.
- Correção (v1.5.3): salvar e apagar a chave de verdade, e mostrar "Ajustes salvos" listando a NVIDIA.
- Regra: toda chave nova em Ajustes precisa de teste: salvar, fechar o app, abrir de novo e ver se continua lá.

### 9. Correção de código que não enviava o código
- O `attemptCodeFix` pedia o arquivo corrigido sem mandar o conteúdo do arquivo junto.
- Correção (v1.5.3): o arquivo inteiro vai na requisição.
- Regra: nunca pedir correção sem enviar o conteúdo completo do arquivo.

### 10. Fallback 429 sem o Ultra via NVIDIA
- Quando o Ultra dava 429, o fallback pulava direto para modelos mais fracos, sem tentar o Ultra pela outra rota.
- Correção (v1.5.3): cadeia completa — Ultra NIM → Ultra OpenRouter → Super VL NIM → Super VL OpenRouter → Muse Ember → Flash. Só modelos grátis.
- Regra: fallback sempre grátis, sempre tenta a outra rota do mesmo modelo antes de descer de nível.

## Erros de processo

### 11. Upload digitando o conteúdo no editor do GitHub
- Demora muito e dá erro. O certo é "Add file > Upload files": o conteúdo se preenche sozinho.
- Regra: nunca digitar código no editor web. Upload em lote, no caminho exato.

### 12. Achar que subir no mesmo caminho duplica o arquivo
- Não duplica. Subir no mesmo caminho SUBSTITUI o arquivo antigo.
- Regra: conferir a contagem de arquivos depois do upload — só arquivos novos aumentam o total.

### 13. GitHub API dando 403
- O conector do GitHub não tem permissão de escrita neste repositório. Não insistir na API.
- Regra: upload pelo navegador, com "Upload files".

## Como adicionar um erro novo a esta lista
Quando um build falhar ou um bug aparecer:
1. Anotar: onde (arquivo + linha), o que era, por que quebrou, como corrigiu.
2. Escrever a regra que impede ele de voltar.
3. Adicionar nesta lista e na skill `nao-repetir-erros` dentro do app.
4. Só então subir a correção.

## Erros da auditoria do Ultra (v1.5.4, corrigidos na v1.5.5)

### 14. Inventar campos em SettingsStore / UiState / ViewModel
- O Ultra usou `settings.selectedModelId`, `settings.generatedProject` e `settings.selectedProviderId` — nenhum existe. O modelo selecionado e o projeto gerado vivem no ViewModel/UiState, não no SettingsStore.
- Regra: **não inventar campos em SettingsStore / UiState / ViewModel — conferir o arquivo antes de usar**. Ler o arquivo e buscar todos os usos antes de escrever.

### 15. Usar `./gradlew` — o repo não tem gradlew
- O workflow do Ultra usava `chmod +x gradlew` e `./gradlew assembleDebug`, mas não existe arquivo `gradlew` no repositório. O build usa `gradle assembleDebug`.
- Regra: **não usar `./gradlew` — o repo não tem gradlew, o build usa `gradle`**.

### 16. Criar arquivo de classe duplicada
- O Ultra listou `data/ChatMessage.kt` como arquivo novo, mas `ChatMessage` já está dentro de `MemoryStore.kt`. Criar o arquivo duplicaria a classe e quebraria o build.
- Regra: **não criar arquivo de classe duplicada (ChatMessage já está em MemoryStore.kt)**. Antes de criar um arquivo, buscar a classe no projeto.

### 17. Função/método private chamado de fora
- O Ultra deixou `ResolvedModel` e `attemptCodeFix` como `private` no ChatOrchestrator e chamou os dois a partir do ViewModel. Não compila.
- Regra: **não deixar função/método private se o ViewModel precisa chamar**. Se outro arquivo chama, tem que ser público (ou ficar no mesmo arquivo).

### 18. Teste novo com Context Android falso não compila
- O Ultra escreveu `SettingsPersistenceTest` com um `Context` anônimo que precisaria implementar dezenas de métodos abstratos — não compila na JVM e não testa persistência de verdade.
- Regra: **teste novo tem que compilar na JVM sem Context Android falso**. Teste unitário usa só classes puras (ex.: ProjectContext, GeneratedProject com File temporário); persistência de SharedPreferences só se testa no aparelho ou com Robolectric, nunca com Context inventado.

### 19. Tema claro/escuro sem ligar as pontas
- O Ultra usou `s.darkTheme` e `vm.setDarkTheme()` sem criar o campo no UiState, o setter no ViewModel, a chave no SettingsStore e a paleta clara no Theme.kt — e o `SynapseTheme` nem aceitava parâmetro de tema.
- Regra: campo novo de tema (ou qualquer ajuste) precisa das 5 pontas: SettingsStore + UiState + ViewModel (load + setter) + tela de Ajustes + Theme/MainActivity. Faltar uma, o build quebra.

### 20. Verbo conjugado não reconhecido no CommandParser
- O parser de ligação só aceitava "ligar" e "ligue", mas o usuário fala "liga para..." — `CommandParser.parse("liga para 11999998888")` voltava `Unknown` e o teste `chainedCommandsSplit` falhava no build #132 (v1.5.5). O CI antigo não rodava testes, então o bug era invisível.
- Regra: **aceitar o verbo conjugado ("liga ") além do infinitivo ("ligar")** no ramo de ligação. Testar o comando como o usuário fala, não só no infinitivo.

### 21. Título do resultado de busca pegando o href em vez do texto do link
- O `DuckDuckGoParser` usava `match.groupValues[1]` (o `href`, que é o redirecionador `/l/?uddg=...`) como título, quando o texto do link está em `groupValues[2]`. O teste `parseFindsTitleUrlAndSnippet` falhava no build #132: esperado "Tênis Bard", veio a URL de redirecionamento. A URL estava certa (o `unwrap` funcionava).
- Regra: **em regex com 2 grupos, conferir qual grupo é href e qual é texto** — `groupValues[1]` é o primeiro grupo capturado, não "o conteúdo da tag".

### 22. Alarme exato sem permissão caindo silenciosamente para impreciso
- O `PhoneActions` calculava `canExact` e, sem permissão, usava `setAndAllowWhileIdle` sem avisar — o alarme podia não tocar na hora e ninguém sabia por quê. Corrigido na v1.5.7 com `ensureExactAlarmPermission()`, que abre a tela de concessão no Android 12+.
- Regra: **sem `canScheduleExactAlarms()`, abrir a tela de concessão, nunca só cair para o fallback em silêncio**.

### 23. Alarme/lembrete morrendo ao reiniciar o celular
- O `AlarmManager` não restaura alarmes após reboot. Nada era persistido. Corrigido na v1.5.7: `ReminderStore` salva tudo em SharedPreferences e `BootReceiver` reagenda no boot (com `RECEIVE_BOOT_COMPLETED` no manifesto).
- Regra: **todo alarme do AlarmManager precisa ser persistido e reagendado no boot**.

### 24. Otimização de bateria matando o alarme em repouso
- HyperOS/MIUI pode segurar o alarme se o app estiver com otimização de bateria. Não havia nenhuma checagem no projeto. Corrigido na v1.5.7 pedindo a isenção (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) na criação de alarme/lembrete, em try/catch.
- Regra: **pedir isenção de bateria antes de agendar alarme exato**; a tela pode não existir em alguns aparelhos — try/catch.

### 25. `<queries>` sem SET_ALARM — Relógio invisível no Android 11+
- O manifesto só declarava MAIN/LAUNCHER, então `resolveActivity()` para `ACTION_SET_ALARM` sempre retornava null e a rota do Relógio nunca executava. Corrigido na v1.5.7 declarando o intent `SET_ALARM` no `<queries>`.
- Regra: **toda intent implícita resolvida em runtime precisa estar no `<queries>`** (package visibility, Android 11+).

### 26. Streaming fingido: ler JSON não-streaming linha a linha
- Os endpoints usados (`:generateContent`, `/chat/completions` sem `stream`) devolvem UM JSON único — ler linha a linha e chamar `onPartial` com o acumulado mostraria JSON cru na tela, não a resposta. Streaming de verdade exige SSE: `"stream": true` no body (OpenAI-compatível) ou `:streamGenerateContent?alt=sse` (Gemini), lendo eventos `data: {...}` e extraindo `delta.content` / `parts[].text` por chunk.
- Regra: **só chame de streaming com SSE e `stream: true`; nunca acumule o JSON de uma resposta não-streaming como texto parcial**.

### 27. animateItem() sem key estável na LazyColumn
- `Modifier.animateItem()` anima inserções/remoções, mas sem key estável o Compose não sabe qual item é qual quando a lista muda — a animação vai para o item errado ou some. Com `ChatMessage` sem id, usar `itemsIndexed` com o índice como key (a lista só cresce no fim).
- Regra: **animateItem() sempre com key estável** — `itemsIndexed(..., key = { index, _ -> index })` quando não há id; nunca `items()` sem key junto com animateItem.

### 28. Função override não pode ter valor padrão no parâmetro
- Kotlin proíbe default em override: `An overriding function is not allowed to specify default values for its parameters` (quebrou o build #152 da v1.5.8 em GeminiProvider/NvidiaProvider/OpenRouterProvider, que repetiram `onPartial: (String) -> Unit = {}`).
- Regra: **o default fica SÓ na declaração da interface** (`AiProvider.chat`); nas implementações override, o parâmetro vai sem `= {}`.

### 29. animateColorAsState não mora em animation.core
- `androidx.compose.animation.core.animateColorAsState` não existe — o import correto é `androidx.compose.animation.animateColorAsState` (quebrou o build #152 da v1.5.8, `Unresolved reference` em SynapseScreens.kt).
- Regra: **animateColorAsState vem de `androidx.compose.animation`**; `animateFloatAsState`/`animateFloat` sim são de `animation.core`.

### 32. collectAsStateWithLifecycle exige lifecycle-runtime-compose
- `collectAsStateWithLifecycle()` não vem no `lifecycle-runtime-ktx` nem no `lifecycle-viewmodel-compose` — precisa da dependência `androidx.lifecycle:lifecycle-runtime-compose` (v1.6.0, versão 2.8.6, igual às outras lifecycle).
- Regra: **se usar collectAsStateWithLifecycle, conferir a dependência no build.gradle.kts** — sem ela o build falha com unresolved reference.

### 33. Console de Execução só com log real do ToolExecutor, nunca lista estática
- O Console mostra o que a IA realmente executou: a linha "→ ..." é registrada antes de cada `ToolExecutor.execute(call)` e fechada com o `statusLine` real depois. Inventar linhas de exemplo no UI deixaria o console mentindo sobre o que rodou.
- Regra: **toda linha do toolLog nasce em logToolStart/logToolDone no ViewModel** — nenhum texto de ferramenta hardcoded na UI; o log é limpo a cada novo envio.

### 34. Status de chave salva usa hasKey, nunca o texto do campo
- O campo de chave fica vazio quando já há chave salva (a chave nunca volta para a tela): usar o texto digitado para o ponto de status/borda mostraria "não configurada" mesmo com chave salva. Na v1.6.0 o ApiKeyCard recebe `hasKey` (state.hasGeminiKey etc.) e o status é `hasKey || apiKey.isNotBlank()`.
- Regra: **status de chave = hasKey do estado, não o conteúdo do campo**.

### 35. Sem segunda TopAppBar dentro de uma aba
- O SynapseApp já tem um Scaffold com TopAppBar ("Synapse v1.6.0") e NavigationBar; uma tela que cria seu próprio Scaffold com TopAppBar duplica o cabeçalho. Na v1.6.0 a SettingsScreen usa Scaffold só com bottomBar (Salvar) e sem topBar — e sem botão de voltar, porque o app navega pela barra inferior.
- Regra: **uma só TopAppBar por tela (a do SynapseApp); telas internas não criam a sua**.

### 36. Snippets de referência trazem nomes que não existem no projeto
- Os snippets do Caminho A usavam `uiState.toolLogs`, `viewModel.openUrl`, `viewModel.generateProject`, `isGeneratingProject`, `updateGeminiKey`/`saveSettings()` sem argumentos — nenhum existe. Os reais são `state.toolLog`/`state.isSending`, `viewModel.navigateBrowser`, `viewModel.generateApp(appName, packageName, description)` + `state.isGenerating`, e `saveSettings(7 argumentos)`.
- Regra: **antes de ligar um snippet, conferir o nome real no ViewModel/estado** — nunca inventar o método para casar com o snippet.

### 37. Lista de mensagens começa vazia — nunca injetar boas-vindas no init
- O init do ViewModel criava uma mensagem "Olá! Eu sou o Synapse..." quando o histórico estava vazio, o que impedia o estado vazio de verdade (a lista nunca ficava vazia). Na v1.6.0 a injeção foi removida: `messages = memory.messages` direto; histórico salvo continua aparecendo, só instalações novas começam zeradas.
- Regra: **nunca inventar mensagem inicial no init** — o estado vazio é UI (EmptyChatState), não uma mensagem fake no histórico.

### 38. InstalledApp não tem ícone — carregar do PackageManager
- A referência da tela de Apps assumia `app.icon: Drawable`, que não existe no `InstalledApp` real (só label + packageName). O `painterResource(id = 0)` da referência crasharia. Na v1.6.0 o ícone vem de `packageManager.getApplicationIcon(packageName)` dentro do item (com `remember`), renderizado com `toBitmap(48, 48).asImageBitmap()` e fallback para o ícone genérico.
- Regra: **ícone de app instalado vem do PackageManager, nunca de campo inventado no modelo**.

### 39. Item de navegação sem .clickable não navega
- A referência da BottomBar passava `onClick` ao NavItem mas nunca usava (sem `.clickable`), então tocar não faria nada. Na v1.6.0 a barra continua sendo `NavigationBar` + `NavigationBarItem` do M3, só com as cores/indicador da referência.
- Regra: **navegação fica no NavigationBarItem; nunca recriar a barra com Row/Column sem clique**.

### 40. Indicador de digitação tem que respeitar o streaming
- O `if (isAiTyping)` puro do snippet mostraria a bolha de "digitando" por cima do placeholder que já está crescendo com o texto parcial. Na v1.6.0 o item usa `showTyping` (isSending E última mensagem sem texto crescendo), como antes.
- Regra: **typing indicator usa showTyping, nunca isSending sozinho**.

### 41. Ícone Icons.Filled.X precisa do import do ícone
- Build #164 (v1.6.0): `Unresolved reference 'Chat'` em SynapseScreens.kt:408. `Icons.Filled.Chat` sem `import androidx.compose.material.icons.filled.Chat` não resolve, mesmo com material-icons-extended nas dependências.
- Regra: **todo ícone `Icons.Filled.X`/`Icons.Default.X` precisa do seu import `androidx.compose.material.icons.filled.X`**.

### 42. ColumnScope/RowScope/BoxScope em tipo de lambda precisa do import
- Build #164 (v1.6.0): 6x `Unresolved reference 'ColumnScope'` por um único import faltando — declaração + 5 call sites de SettingsSection.
- Regra: **ao usar Scope como receiver de lambda, importar o Scope; um import faltando quebra vários pontos**.

### 43. Texto do Compose não é selecionável nem copiável por padrão
- Gustavo (v1.6.1): não conseguia copiar prompts nem mensagens no chat.
- Regra: **texto copiável vai em `SelectionContainer`; bolha ganha toque longo (`combinedClickable` + `LocalClipboardManager` + Toast); código ``` ganha botão "Copiar" próprio**.

### 44. FLAG_ACTIVITY_NEW_TASK tem que ir no intent do chooser, não no interno
- "Salvar como TXT" (v1.6.1): arquivo salvo, tela de envio não abria — a flag estava no intent interno, mas o `createChooser` cria um intent novo sem as flags; sem NEW_TASK no chooser, o startActivity a partir do Application lança `AndroidRuntimeException`.
- Regra: **por `addFlags(FLAG_ACTIVITY_NEW_TASK)` no intent do `createChooser`; registrar a exceção no log em vez de engoli-la no catch**.

### 45. AnnotatedString mora em androidx.compose.ui.text, não androidx.compose.text
- Build #171 (v1.6.1): `Unresolved reference 'text'` — o import estava `androidx.compose.text.AnnotatedString` (pacote inexistente). O certo é `androidx.compose.ui.text.AnnotatedString`.
- Regra: **AnnotatedString é androidx.compose.ui.text.AnnotatedString**.
