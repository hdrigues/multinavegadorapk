# MultiJanela — app de janelas independentes para jogos de navegador

O que este app faz: mostra 4 "janelas" (Janela 1 a 4). Cada uma abre uma
WebView completa (com barra de URL, voltar/avançar, modo desktop) e cada
uma tem cookies, cache e localStorage **totalmente isolados** das outras —
como se fossem 4 navegadores diferentes instalados no celular. Dá pra ter
as 4 logadas em contas diferentes do mesmo jogo, ao mesmo tempo.

**Importante:** eu não consigo compilar o `.apk` no meu ambiente (sandbox
sem acesso ao Android SDK/Google). O que está aqui é o código-fonte
completo — você mesmo gera o APK em poucos minutos no Android Studio,
de graça, seguindo os passos abaixo.

## Passo 1 — Instalar o Android Studio (se ainda não tiver)
https://developer.android.com/studio

## Passo 2 — Criar o projeto
1. File > New > New Project > **Empty Views Activity** > Next
2. Name: `MultiJanela`
3. Package name: `com.henrique.multijanela` (use exatamente esse nome —
   assim os arquivos abaixo encaixam sem precisar editar nada)
4. Language: **Kotlin**
5. Minimum SDK: **API 28 (Android 9.0)** — é o mínimo necessário para o
   recurso de isolamento de dados do WebView (`setDataDirectorySuffix`)
6. Finish, e espere o Gradle sincronizar (a primeira vez baixa
   componentes do Android, pode levar alguns minutos)

## Passo 3 — Copiar os arquivos deste pacote
Dentro da pasta do projeto que o Android Studio criou:

- **AndroidManifest.xml** (`app/src/main/AndroidManifest.xml`): **mescle**
  com o que já existe — não apague o `<application>` gerado, apenas
  adicione as 2 linhas de `<uses-permission>`, os atributos
  `android:name=".MultiApp"` e `android:usesCleartextTraffic="true"` na
  tag `<application>`, e as 4 tags `<activity>` de slot lá de dentro.
  (O tema `android:theme` pode ficar o que o wizard já colocou.)

- **MainActivity.kt**: substitui o que o wizard gerou
  (`app/src/main/java/com/henrique/multijanela/MainActivity.kt`)

- **MultiApp.kt** e **BrowserActivity.kt**: colar na mesma pasta do
  MainActivity.kt

- Criar uma pasta nova `slots` dentro de
  `app/src/main/java/com/henrique/multijanela/` e colar os 4 arquivos:
  `BrowserActivitySlot1.kt`, `2`, `3`, `4`

- **activity_main.xml** e **activity_browser.xml**: colar em
  `app/src/main/res/layout/` (o `activity_main.xml` já existe — substitua)

- **strings.xml**: mescle o `<string name="app_name">` com o arquivo que
  já existe em `app/src/main/res/values/strings.xml`

## Passo 4 — Gerar o APK
Build > Build Bundle(s) / APK(s) > **Build APK(s)**

Quando terminar, aparece um aviso "APK(s) generated successfully" com um
link "locate" — o arquivo fica em:
`app/build/outputs/apk/debug/app-debug.apk`

Esse arquivo é o seu APK. Copie pro celular (ou instale direto puxando o
projeto no Android Studio com o celular conectado via USB) e instale —
pode ser necessário permitir "instalar de fontes desconhecidas" no
Android.

## Como usar
- Na tela inicial, toque em "Editar URL" pra configurar a URL do jogo em
  cada uma das 4 janelas (uma vez só, fica salvo).
- Toque em "Abrir" pra entrar na janela — é um navegador completo, com
  barra de URL, voltar/avançar e um menu (⋮) com Recarregar, Ir para
  início, Modo Desktop e Limpar dados desta janela.
- Como cada janela roda em processo separado, dá pra abrir as 4, deixar
  todas rodando e trocar entre elas pelos apps recentes do Android,
  exatamente como 4 janelas independentes.

## Se algo não compilar
A versão do Android Studio muda com frequência. Se a sincronização do
Gradle pedir pra "atualizar o Android Gradle Plugin" ou o "Gradle
version", pode aceitar — é só a versão de build ficando mais nova, não
afeta nada do código acima.
