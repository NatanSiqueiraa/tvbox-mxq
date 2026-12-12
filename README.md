# MXQ Home

Tela inicial leve para TV box MXQ Pro 4K 5G e parecidas, com um guia para deixar a box melhor no dia a dia.

Feita em Java, só com o que já vem no Android: sem bibliotecas, sem propaganda e sem acesso à internet.

> **Estado:** versão 0.2.1, testada em uma MXQ Pro 4K 5G real, com chip Allwinner H3 e Android 7.0.

![Tela inicial com relógio, data e favoritos](docs/imagens/home.png)

| Todos os apps | Wallpaper |
| --- | --- |
| ![Grade de apps](docs/imagens/todos-os-apps.png) | ![Escolha do fundo](docs/imagens/wallpaper.png) |

Imagens do teste automático, em um Android 7.0 virtual.

## O que ela faz

- **Home limpa:** relógio, data e os seus apps favoritos.
- **Wallpaper:** cinco fundos prontos ou uma foto sua no pendrive.
- **Todos os apps:** em grade, com opção de ocultar o que você não usa.
- **Melhorar a box:** ajustes recomendados, com atalho para a tela certa do Android.
- **Sobre esta box:** mostra o chip, a memória e o Android que o sistema informa, já que a caixa costuma exagerar.
- **Modo forte (opcional):** traz a MXQ Home de volta quando a box insiste em abrir o launcher de fábrica.

Funciona com teclado, mouse e controle remoto.

## Instalar

1. Baixe o `MXQ-Home.apk` na aba [Releases](../../releases).
2. Copie para um pendrive e abra pelo gerenciador de arquivos da box.
3. Abra a MXQ Home e vá em **Ajustes > Definir como tela inicial**.

Passo a passo completo e solução de problemas: [docs/INSTALAR.md](docs/INSTALAR.md).

## Documentação

| Quero... | Leia |
| --- | --- |
| Instalar, atualizar ou remover | [docs/INSTALAR.md](docs/INSTALAR.md) |
| Deixar a box mais rápida | [docs/MELHORIAS.md](docs/MELHORIAS.md) |
| Saber o que foi usado e por quê | [docs/TECNOLOGIAS.md](docs/TECNOLOGIAS.md) |
| Achar algo no código | [docs/ARQUITETURA.md](docs/ARQUITETURA.md) |
| Compilar ou publicar uma versão | [docs/COMPILAR.md](docs/COMPILAR.md) |

## O que ela não faz

- Não remove o launcher de fábrica. Ele é um app de sistema, e isso exigiria root ou ADB.
- Não aumenta a memória nem muda o processador. O ganho vem de usar menos recursos e acertar as configurações.
- Não inclui filmes, canais ou aplicativos de terceiros.

## Licença

[MIT](LICENSE). Pode usar, modificar e distribuir, mantendo o aviso de licença.

Projeto independente, sem ligação com a fabricante da MXQ.
