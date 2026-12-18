# Arquitetura nativa

## Princípio

O Sintoniza é um aplicativo Android instalável e executado no próprio aparelho. A interface é implementada com Kotlin e Jetpack Compose. Não existe WebView, página remota, navegador embutido ou dependência de hospedagem web.

## Camadas

- **Interface (`MainActivity.kt`)**: telas, navegação inferior, pesquisa, categorias, seleção de país, cartões, diálogos, temas e estados de carregamento.
- **Dados (`RadioBrowserRepository.kt`)**: chamadas HTTP com OkHttp para os espelhos do Radio-Browser, transformação dos objetos JSON e pesquisa/paginação.
- **Domínio (`RadioStation.kt`)**: modelo de estação, texto auxiliar, distância Haversine e formatação em português.
- **Reprodução (`RadioPlaybackService.kt`)**: ExoPlayer em `MediaSessionService`, permitindo áudio em segundo plano e integração com controles de mídia do Android.
- **Conexão de mídia (`PlaybackManager.kt`)**: criação e gestão do `MediaController` usado pela interface.
- **Preferências**: SharedPreferences para tema e UUIDs dos favoritos.

## Descoberta por localização

1. A pessoa toca em “Encontrar rádios próximas”.
2. O Android solicita as permissões coarse/fine.
3. O Fused Location Provider obtém a posição atual.
4. O Geocoder tenta identificar país e cidade.
5. O repositório busca estações do país com coordenadas cadastradas.
6. O app calcula Haversine localmente e ordena por distância.

O catálogo não promete um raio exato: o Radio-Browser fornece coordenadas de estações, mas não é um serviço de cobertura de sinal FM. Rádios sem coordenadas não entram na ordenação geográfica e podem aparecer em buscas por país ou no catálogo global.

## Reprodução

A tela envia o endereço `url_resolved` (ou `url` como fallback) para o ExoPlayer. O serviço de mídia mantém a sessão enquanto a interface não está visível. A transmissão é obtida diretamente do operador da rádio; o app não retransmite nem hospeda o áudio.

## Tolerância a falhas

As consultas tentam espelhos diferentes do Radio-Browser. Estações marcadas como quebradas são filtradas nas consultas que aceitam `hidebroken=true`, mas isso não garante que a transmissão continue ativa no instante da reprodução. Se um stream falhar, o player sinaliza o erro e o usuário pode escolher outra estação.
