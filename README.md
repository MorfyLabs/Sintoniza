<p align="center"><img src="./docs/assets/sintoniza-overview-v2.webp" alt="Sintoniza para Android: rádios do Brasil e do mundo, busca por cidade, idioma ou estilo, favoritas, áudio em segundo plano e atualizações pelo app." width="100%"></p>

<h1 align="center">Sintoniza</h1>

<p align="center">Rádios online do Brasil e do mundo no Android, com visual grande e simples.</p>

<p align="center">
  <a href="https://github.com/MorfyLabs/Sintoniza/releases/latest/download/Sintoniza.apk"><img src="./docs/assets/botao-android.svg" alt="Baixar para Android" width="250" height="64"></a>
</p>

---

## O que o app faz

- **Início:** card grande com a **última rádio ouvida**, lista das **últimas rádios ouvidas** (até 10, sempre atualizada) e sugestões do catálogo.
- **Explorar:** busca por nome, cidade, país, idioma ou estilo; estilos musicais; rádios de qualquer país.
- **Favoritas:** as rádios que você guardou.
- **Perto:** rádios perto de você, pela cidade e pela distância real (precisa da permissão de localização).
- **Tocando:** mini player, notificação e controle em segundo plano, com reconexão automática e fontes alternativas quando o stream cai.
- **Atualizar o app:** botão no fim do Início que procura a versão nova gerada pelo GitHub (veja [docs/ATUALIZACAO.md](docs/ATUALIZACAO.md)).
- Botões do Android escondidos: aparecem ao arrastar a borda de baixo para cima.
- A **Rádio T Maringá** é uma estação fixa do app e aparece junto com as do catálogo [Radio-Browser](https://www.radio-browser.info/).

## Como instalar

Precisa de Android 8 ou mais novo.

1. No celular, baixe o [Sintoniza.apk](https://github.com/MorfyLabs/Sintoniza/releases/latest/download/Sintoniza.apk).
2. Abra o arquivo e permita a instalação quando o Android perguntar.
3. Depois, use **Atualizar o app** dentro do app.

## Estrutura

| Pasta | Conteúdo |
| --- | --- |
| `app/src/main/java/.../MainActivity.kt` | Telas e navegação (Jetpack Compose) |
| `.../data/` | Catálogo Radio-Browser, modelo de rádio, estações fixas |
| `.../playback/` | Player em segundo plano (Media3) |
| `.../update/` | Campo de atualização pelo GitHub |
| `.../ui/` | Cores e temas |
| `.github/workflows/android.yml` | Build, testes e publicação do Release |
| `docs/` | Arquitetura, logo, banner e protótipos HTML em `docs/mockups/` |

## Desenvolvimento

Requer JDK 17 e Android SDK 37.2. O build oficial roda no GitHub Actions (`gradle testDebugUnitTest assembleRelease`).
O número de versão (`versionCode`) é o número da execução do Actions.
