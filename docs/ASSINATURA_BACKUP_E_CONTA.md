# Assinatura estável, backup e conta do Synapse

## Por que a chave sumia a cada download (causa confirmada)

Até a v1.7.2 o workflow rodava `gradle assembleDebug` sem nenhum
`signingConfig`. APK debug é assinado com uma debug keystore que o Gradle
cria na máquina que compila. Como o runner do GitHub Actions é descartável,
**cada build nascia com uma assinatura diferente**.

O Android só atualiza um app por cima se a assinatura for a mesma. Com
assinatura nova, ele recusa a atualização. A saída era desinstalar — e
desinstalar apaga os dados privados do app: chaves de IA, histórico,
memória e ajustes. Por isso toda versão nova pedia a chave de novo.

Não era o Gustavo esquecendo de salvar. Era o build.

## A correção (v1.7.3)

- O APK entregue passa a ser o de **release**, assinado sempre com a mesma
  keystore, guardada só nos **GitHub Actions Secrets** do repositório.
- Se faltar qualquer secret, o workflow **falha** dizendo o nome do que
  falta. Ele nunca gera uma assinatura nova em silêncio.
- O passo "Verify APK signature" imprime a impressão digital pública
  (SHA-256) do certificado para conferir que é a mesma em todo build.
- A keystore é decodificada só dentro do runner, com permissão 600, e
  apagada no fim do job. Ela nunca entra no repositório (o `.gitignore`
  já bloqueia `*.jks` e `*.keystore`).

### Secrets necessários (só os nomes)

| Secret | O que é |
| --- | --- |
| `SYNAPSE_RELEASE_KEYSTORE_BASE64` | A keystore `.jks` codificada em base64 (base64 não é criptografia: trate como a própria keystore) |
| `SYNAPSE_RELEASE_KEYSTORE_PASSWORD` | Senha da keystore |
| `SYNAPSE_RELEASE_KEY_ALIAS` | Alias da chave (use `synapse`) |
| `SYNAPSE_RELEASE_KEY_PASSWORD` | Senha da chave (pode ser a mesma da keystore, para ter uma senha só para guardar) |

### Como criar e cadastrar sem passar segredo pelo chat

Quem gera a keystore é o Gustavo, no aparelho dele ou num terminal dele.
Senha e keystore **nunca** vão para chat, WhatsApp, e-mail ou repositório.

No Poco, com o Termux:

```bash
pkg install openjdk-17
keytool -genkeypair -v \
  -keystore synapse-release.jks \
  -alias synapse \
  -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 synapse-release.jks > synapse-release.jks.b64
```

O `keytool` pede a senha e alguns dados de nome/cidade. Use uma senha
forte que você guarda num gerenciador de senhas. Nome e cidade podem ser
simples (ex.: Gustavo, Curitiba, PR, BR).

Depois, no navegador do celular, logado no GitHub:

1. Abra o repositório `Reporgas/meu-app-android`.
2. **Settings → Secrets and variables → Actions → New repository secret**.
3. Cadastre os quatro secrets da tabela acima, colando os valores direto
   na página do GitHub. O valor do primeiro é o conteúdo inteiro do
   arquivo `synapse-release.jks.b64`.
4. Guarde `synapse-release.jks` e a senha fora do GitHub também:
   gerenciador de senhas ou arquivo criptografado em dois lugares.
   **Perder a keystore ou a senha = nunca mais atualizar por cima.**
   Aí só desinstalando, e o backup abaixo é o que salva os dados.
5. Apague os arquivos `.jks`/`.b64` soltos do celular depois de guardar
   a cópia segura, ou mova para uma pasta criptografada.

Ninguém precisa ver os valores: nem o agente, nem o chat. O workflow só
confere se os secrets existem e usa os valores dentro do runner.

### A última desinstalação

A primeira versão assinada (v1.7.3) ainda **não** instala por cima da
v1.7.2 debug, porque a assinatura muda uma última vez. Sequência:

1. Cadastrar os secrets e gerar o build assinado.
2. Desinstalar o Synapse atual (última vez). Histórico e fatos da versão
   debug não têm como ser exportados, porque o export só existe da
   v1.7.3 em diante — se quiser guardar alguma conversa, compartilhe o
   texto dela antes.
3. Instalar a v1.7.3 assinada, colocar as chaves uma vez.
4. Exportar o backup criptografado (abaixo) e guardar o arquivo.
5. Daí em diante, toda atualização instala por cima e preserva tudo.

## Backup criptografado no app (v1.7.3)

Em **Ajustes → Backup e conta**:

- **Exportar**: define uma senha (mínimo 8 caracteres, frase lembrável é
  melhor), repete, escolhe onde salvar o arquivo
  `synapse-backup-AAAAMMDD.synapsebackup` no seletor do Android
  (Downloads, Drive, cartão). O arquivo leva chaves, ajustes, memória,
  histórico, lembretes e skills personalizadas (hoje vazias, as skills
  são embutidas), criptografado com AES-256-GCM e chave derivada da
  senha com PBKDF2-HMAC-SHA256 (210 mil iterações, salt aleatório).
- **Restaurar**: digita a senha, escolhe o arquivo, o app mostra a prévia
  (data, conversas, mensagens, fatos, chaves, lembretes) e só sobrescreve
  depois do toque em "Sobrescrever e restaurar".
- A senha do backup não fica guardada em lugar nenhum. Sem ela, o arquivo
  é inútil — inclusive para quem roubar o arquivo. Guarde a senha no
  gerenciador de senhas e o arquivo em dois lugares.

Isso resolve troca de celular e acidente. Não resolve sozinho o "quero
logar e já estar tudo lá" — isso é a fase de conta abaixo.

## Conta e sincronização (fase seguinte, custo zero)

O pedido do Gustavo: ter um **user**, logar e não digitar chave de novo.
Comparando as opções sem servidor pago:

### Google Drive do próprio usuário (appDataFolder)

- Custo: zero, usa a cota do Drive dele. Hoje a conta dele está acima da
  cota gratuita (fotos), então backup no Drive pode falhar até limpar.
- Segurança: arquivo criptografado no aparelho antes de subir; o Drive só
  vê o blob. Escopo `drive.appdata` é sensível: para uso público pede
  verificação do Google, e em modo de teste a autorização pode expirar.
- Complexidade: OAuth + Drive API na mão, conflito de sincronização manual.
- Risco: perder a conta Google perde o backup; cota cheia bloqueia.

### Firebase (plano Spark, grátis, sem cartão)

- Custo: zero no Spark. Auth com Google e Firestore com 1 GiB e cotas
  diárias muito acima do uso de uma pessoa. Sem Cloud Storage e sem
  Cloud Functions, que hoje exigem plano pago — não precisamos deles.
- Segurança: login Google, regras do Firestore só para o próprio uid, e
  o backup sobe **já criptografado no aparelho** com a senha do backup.
  O servidor nunca vê chave de IA em claro. Login sozinho não abre as
  chaves: precisa também da senha do backup, de propósito.
- Complexidade: SDK oficial, `google-services.json` no repo (é
  configuração pública, não segredo), registrar o SHA-1 do certificado
  de release no console. É o caminho mais curto para login de verdade.
- Risco: depender da conta Google e das cotas do plano grátis. O arquivo
  de backup manual continua existindo como saída.

### Supabase (plano Free)

- Custo: zero, mas o projeto grátis **pausa depois de 1 semana sem uso**
  e não tem backup automático. Para um app que o Gustavo abre todo dia
  talvez não pause, mas é um risco chato: abrir o app e a conta estar
  dormindo. O plano sem pausa custa US$ 25/mês — fora do orçamento.
- Segurança: Auth + Postgres com Row Level Security, blob criptografado
  do mesmo jeito. Complexidade parecida com Firebase, sem vantagem aqui.

### Recomendação

**Firebase Spark, com o mesmo arquivo de backup criptografado da v1.7.3
como formato de sincronização.**

Desenho da fase (v1.8, depois da assinatura estável provada):

1. Login com Google no Synapse (uma conta, a do Gustavo).
2. Ao logar num aparelho novo, o app baixa o blob criptografado do
   Firestore (`users/{uid}/backup`, em pedaços abaixo do limite de
   documento), pede a senha do backup uma vez e restaura tudo.
3. Mudança relevante (chave, fato, conversa) agenda envio do blob novo,
   com versão, hash e data. Conflito entre aparelhos: vence o mais novo,
   com aviso e opção de baixar o outro — sem mesclar conversa na mão na
   primeira versão.
4. Exportar/importar arquivo continua existindo. Conta é conveniência,
   não é a única cópia de nada.
5. Apagar conta e dados pelo app, e exportar antes de apagar.

Pré-requisitos dessa fase: projeto Firebase criado pelo Gustavo no
console (sem cartão), app Android registrado com o SHA-1 do certificado
de release, login Google ativado e regras do Firestore publicadas.
Nenhuma senha passa pelo chat nessa fase também.
