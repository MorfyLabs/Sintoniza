# Correspondência visual com o protótipo

O protótipo HTML aprovado anteriormente registra a referência visual. A interface foi reconstruída com componentes Jetpack Compose nativos; nenhum HTML é empacotado ou executado no APK.

## Regras de interface

- Primeiro foco em celular, orientação vertical e largura máxima de conteúdo equivalente a um layout de telefone.
- Cabeçalho com marca Sintoniza, botão de tema e seletor de localização.
- Saudação, busca, cartão de descoberta, lista de estações, chips de gênero e cartão de região.
- Player compacto persistente acima da navegação inferior.
- Navegação: Início, Explorar, Favoritos e Localização.
- Cartões arredondados, sombras discretas, títulos fortes e texto auxiliar menor.

## Tokens principais

| Token | Claro | Escuro |
|---|---|---|
| Fundo | `#F4F0E5` | `#151C19` |
| Superfície | `#FFFDF7` | `#202A26` |
| Superfície 2 | `#F0E9DA` | `#2A3630` |
| Texto | `#2D4540` | `#F0EDE2` |
| Texto secundário | `#78847C` | `#AEBBB0` |
| Amarelo manteiga | `#E8D18F` | `#E8D18F` |
| Verde-petróleo | `#527C77` | `#A5C8BA` |
| Petróleo escuro | `#315D58` | `#9DBBAE` |
| Verde-sálvia | `#B8C9B7` | `#789889` |

Cores, gradientes, proporções dos cartões e hierarquia de conteúdo foram traduzidos para componentes Compose nativos. A renderização pode variar ligeiramente entre aparelhos por densidade, fonte do sistema e versão do Android; não é uma captura HTML dentro do APK.
