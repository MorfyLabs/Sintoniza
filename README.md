# Sintoniza

Aplicativo de rádio online para Android TV, pensado para uso com controle remoto e para pessoas que precisam de uma interface clara, legível e simples.

## Objetivo

Abrir o aplicativo, escolher uma estação e ouvir. O Sintoniza combina descoberta por localização, busca global e reprodução em segundo plano.

## Escopo inicial

- Diretório internacional de estações via Radio-Browser.
- Descoberta de rádios próximas por latitude/longitude, com alternativa por país quando a TV não disponibilizar localização.
- Busca por nome, país, idioma e gênero.
- Favoritos locais, sem exigir conta.
- Reprodução de streams HTTP/HTTPS e HLS compatíveis com Android Media3.
- Controles grandes e navegação por D-pad/controle remoto.
- Serviço de reprodução em segundo plano com controles de mídia do Android.

## Plataforma e arquitetura

- Android TV, Kotlin e Jetpack Compose for TV.
- AndroidX Media3/ExoPlayer para áudio.
- Radio-Browser API como diretório de estações.
- Camadas separadas para dados, reprodução e interface.

## Privacidade

A localização só deve ser usada após autorização do sistema. Se a pessoa negar a permissão ou a TV não possuir provedor de localização, o app continua funcionando com busca por país e pelo catálogo global.

## Estado do projeto

O repositório começou vazio. Esta primeira versão estabelece a fundação funcional do app; compilação e testes em dispositivo Android TV ainda precisam ser executados em CI/emulador e hardware real.

## Desenvolvimento

Abra o projeto no Android Studio e sincronize o Gradle. Requisitos de SDK e passos completos estão em [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## Fontes de catálogo

O Radio-Browser é um diretório comunitário e gratuito, sem garantia de disponibilidade contínua. As estações e os próprios streams são operados por terceiros. Uma estação aparecer no catálogo não garante que seu sinal esteja online o tempo todo.

- Documentação: https://docs.radio-browser.info/
- Site: https://www.radio-browser.info/
