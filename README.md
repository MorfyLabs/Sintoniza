<p align="center"><img src="./.github/assets/sintoniza-overview-v1.png" alt="Sintoniza — rádios online. Busca por estilo e idioma, Favoritas e histórico, Áudio em segundo plano." width="100%"></p>

<h1 align="center">Sintoniza</h1>

<p align="center">Rádios online do Brasil e do mundo no Android, com visual grande e simples.</p>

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

1. Abra a aba **Actions** do repositório e entre no build mais recente.
2. Baixe o artefato **Sintoniza-apk** (otimizado) e instale. **Sintoniza-debug-apk** é só reserva.
3. Depois da primeira instalação, use **Atualizar o app** dentro do app.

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
