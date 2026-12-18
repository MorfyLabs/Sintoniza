# Sintoniza

Aplicativo de rádio online **mobile-first**, feito para descobrir e ouvir estações do Brasil e do mundo. A experiência prioriza uma interface simples, legível e confortável para usar com uma mão, com botões grandes, busca direta e reprodução sempre acessível.

## Objetivo

Abrir o aplicativo, encontrar uma rádio e ouvir. A descoberta deve priorizar estações próximas da localização da pessoa, sem limitar o catálogo ao município ou ao país.

## Experiência do produto

- Tela inicial vertical, pensada primeiro para celulares Android.
- Identidade visual retrô contemporânea: amarelo manteiga suave, verde-petróleo, verde sálvia e fundo marfim, com degradês tonais discretos e contraste confortável.
- Modos claro e escuro com alternância manual, preferência salva no aparelho e detecção inicial do tema do sistema.
- Navegação inferior simples: Início, Explorar, Favoritos e Localização.
- Busca por nome da estação, cidade, país, idioma e gênero musical.
- Rádios próximas ordenadas por distância quando houver coordenadas disponíveis.
- Catálogo global com filtros por país, idioma e gênero.
- Favoritos armazenados localmente, sem exigir conta.
- Player compacto persistente e tela de reprodução completa.
- Acessibilidade: alvos de toque confortáveis, textos legíveis, descrição para leitores de tela e suporte a tamanhos de fonte maiores.

## Localização e privacidade

- Solicitar localização somente quando a pessoa pedir para encontrar rádios próximas.
- Usar permissões do Android em tempo de execução; não bloquear o app quando a permissão for negada.
- Quando GPS/rede não estiverem disponíveis, permitir escolher país ou navegar pelo catálogo global.
- Calcular proximidade a partir das coordenadas da estação e da localização autorizada do aparelho.
- Não manter histórico de localização. Preferir processar as coordenadas apenas para a consulta de descoberta.

## Reprodução

- AndroidX Media3 / ExoPlayer para streams de áudio compatíveis.
- Suporte a URLs HTTP/HTTPS e HLS quando o formato e o servidor da estação permitirem.
- Serviço de reprodução em segundo plano, notificação e controles de mídia do Android.
- Tratamento de stream indisponível, timeout, reconexão e troca de estação.
- Informar claramente quando a estação está carregando, tocando ou indisponível.

## Plataforma e arquitetura

- Android nativo com Kotlin e Jetpack Compose + Material 3.
- Camadas separadas para interface, domínio, catálogo e reprodução.
- Radio-Browser como diretório inicial de estações, com possibilidade de adicionar outros provedores.
- A experiência deverá ser adaptável a telas maiores e Android TV em uma etapa posterior; celular é a plataforma prioritária.

## Estado do projeto

O repositório começou vazio. Este README registra a direção do produto e os requisitos iniciais. O protótipo HTML de interface é demonstrativo: dados de estações, distância e reprodução ainda precisam ser conectados aos serviços reais. Compilação, testes automatizados e validação em aparelhos físicos ainda são necessários.

## Fonte de catálogo

O Radio-Browser é um diretório comunitário. As estações e os streams são operados por terceiros; sua presença no catálogo não garante disponibilidade contínua nem autorização para redistribuição de conteúdo.

- Documentação: https://docs.radio-browser.info/
- Diretório: https://www.radio-browser.info/
