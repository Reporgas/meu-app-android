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
