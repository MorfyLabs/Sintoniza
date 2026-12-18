<p align="center"><img src="https://raw.githubusercontent.com/MorfyLabs/.github/main/assets/sintoniza-v4.png" alt="Sintoniza — rádios online" width="100%"></p>

<h1 align="center">Sintoniza</h1>

<p align="center">
  Descubra e ouça rádios online do Brasil e do mundo no Android.<br>
  Busque por cidade, explore estilos e salve suas estações favoritas.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-Nativo-7954D9?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-UI-4268D6?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Cat%C3%A1logo-Radio--Browser-34584B?style=for-the-badge" alt="Radio-Browser">
</p>

---

## Visão geral

Aplicativo **Android nativo** para descobrir e ouvir rádios online do Brasil e do mundo. A interface foi reconstruída em Kotlin + Jetpack Compose para seguir a identidade visual aprovada: amarelo manteiga, verde-petróleo, verde-sálvia, fundo marfim, degradês suaves e modos claro/escuro.

> O protótipo HTML aprovado anteriormente foi usado apenas como especificação visual. A interface do APK foi reconstruída em Compose nativo. O HTML não é empacotado nem carregado pelo aplicativo. O APK não usa WebView, navegador ou site hospedado.

## Funcionalidades

- Interface nativa Compose, vertical e otimizada para celular.
- Ícone e nome próprios do aplicativo.
- Tema claro, tema escuro e detecção inicial do tema do Android; a escolha manual fica salva localmente.
- Busca global por nome, cidade/estado, país, idioma e tags.
- Catálogo por país e catálogo mundial com paginação.
- Categorias musicais (MPB, Pop, Sertanejo, Rock, Notícias e Religiosa).
- Descoberta por localização autorizada, usando latitude/longitude das estações para calcular a distância no aparelho.
- Favoritos locais, sem conta ou cadastro.
- Reprodução com AndroidX Media3/ExoPlayer, serviço `MediaSessionService`, áudio em segundo plano e controles de mídia do Android.
- Streams HTTP/HTTPS e HLS quando o formato e o servidor da estação oferecem suporte.
- Tentativas em espelhos alternativos do diretório e mensagens para falhas de catálogo/reprodução.
- GitHub Actions para executar testes unitários e gerar um APK de debug.

## Catálogo de rádios

O Sintoniza usa o diretório comunitário Radio-Browser. O app consulta estações cadastradas e usa `url_resolved` quando disponível. O diretório oferece filtros por país, idioma, tag/gênero, coordenadas e UUID.

**Limite importante:** nenhum diretório único consegue garantir literalmente todas as rádios existentes. O Sintoniza mostra estações públicas cadastradas no Radio-Browser; rádios não listadas, privadas, sem coordenadas ou com streams fora do ar podem não aparecer. Cada transmissão é operada por terceiros, então disponibilidade, qualidade, anúncios, direitos e compatibilidade variam por estação. O Radio-Browser é gratuito, mas não oferece garantia de disponibilidade contínua.

## Localização e privacidade

- A localização só é solicitada quando a pessoa escolhe “Encontrar rádios próximas”.
- O app continua funcionando sem permissão de localização, por país ou pelo catálogo mundial.
- As coordenadas do aparelho são usadas localmente para calcular a distância até as estações; a consulta ao Radio-Browser usa o código do país e o filtro de estações com dados geográficos.
- Favoritos e preferência de tema ficam no armazenamento local.
- Não existe conta, login ou backend próprio nesta primeira versão.

## Requisitos

- Android 8.0 (API 26) ou superior.
- JDK 17, Android SDK Platform 37.2 (Android 17 QPR2), Android Build Tools 36.0.0, Android Gradle Plugin 9.5.0 e Gradle 9.6.0 para compilar. O app compila com API 37.2, mas mira API 36 e instala desde Android 8.0 (API 26). O app compila com API 37.2, mas mira API 36 e instala desde Android 8.0 (API 26).

## Gerar o APK

Na raiz do projeto:

```bash
gradle --no-daemon testDebugUnitTest assembleDebug
```

APK de debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

O workflow `.github/workflows/android.yml` executa testes e compilação em cada push para `main` e publica o arquivo como artefato `Sintoniza-debug-apk` por 30 dias. O APK de debug serve para instalação e testes; uma versão de distribuição assinada exige uma chave de release configurada separadamente.

## Estrutura

```text
app/src/main/java/com/morfy3d/sintoniza/
  MainActivity.kt                 # Interface e navegação Compose
  data/RadioStation.kt            # Modelo e cálculo de distância
  data/RadioBrowserRepository.kt  # Catálogo e pesquisa de estações
  playback/PlaybackManager.kt     # Ligação com a sessão de mídia
  playback/RadioPlaybackService.kt# Reprodução em segundo plano
  ui/SintonizaPalette.kt          # Tokens de tema claro e escuro
docs/
  ARCHITECTURE.md
  DESIGN_PARITY.md
```
