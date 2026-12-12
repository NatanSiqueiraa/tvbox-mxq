# Instalar a MXQ Home

Você precisa de um pendrive e de um teclado, mouse ou controle.

## Antes: se você usou a TV Início

A TV Início foi o app de teste deste projeto. O modo forte dela cobre qualquer outra tela inicial.

1. Na box, abra **Configurações > Acessibilidade** e desative **TV Início**.
2. Abra **Configurações > Apps > TV Início** e desinstale.

## Instalar

1. No PC, baixe o `MXQ-Home.apk` na aba [Releases](../../../releases) e copie para o pendrive.
2. Na box, ative **Configurações > Segurança > Fontes desconhecidas**. No Android 8 ou mais novo, a box pede essa permissão na hora de instalar.
3. Abra o gerenciador de arquivos, entre no pendrive e abra o `MXQ-Home.apk`.
4. Abra a **MXQ Home** pela lista de apps.

## Deixar como tela inicial

1. Na MXQ Home, abra **Ajustes > Definir como tela inicial**.
2. Escolha **MXQ Home**.
3. Reinicie a box e veja qual tela abre.

Abriu a MXQ Home? Está pronto. Abriu o launcher de fábrica? Ligue o modo forte.

## Modo forte

Use só se a box ignorar a sua escolha.

1. Abra **Ajustes > Modo forte > Continuar**.
2. Na lista de Acessibilidade, entre em **MXQ Home (modo forte)** e ative.
3. Reinicie para testar.

Ao ligar, o launcher de fábrica ainda pode aparecer por alguns segundos. O Android só inicia esse recurso depois de carregar o sistema.

**O que ele acessa:** apenas o nome do app que abriu. Ele não lê o conteúdo da tela, e o app nem tem permissão de internet. O código está em [HomeGuardService.java](../app/src/main/java/io/github/natansiqueiraa/tvboxmxq/guard/HomeGuardService.java).

## Usar no dia a dia

| Para | Faça |
| --- | --- |
| Abrir um app | OK, Enter ou clique |
| Ver as opções de um app | Segure OK, Enter ou o clique, ou aperte a tecla Menu |
| Adicionar ou mudar a ordem dos favoritos | Opções do app |
| Ocultar um app | Opções do app > Ocultar |
| Ver os ocultos | Todos os apps > Mostrar ocultos |
| Voltar para a home | Tecla Windows do teclado ou botão Home |

Ocultar só tira o app das telas da MXQ Home. Ele continua instalado.

## Atualizar

Instale o APK novo por cima do antigo.

Se aparecer "app não instalado", a nova versão foi assinada com outra chave. Desinstale a antiga e instale a nova. Os favoritos e o wallpaper serão perdidos. Isso vale para quem vem da 0.1.0 ou da 0.2.0. Da 0.2.1 em diante, a chave é fixa e as versões novas instalam por cima. Veja [COMPILAR.md](COMPILAR.md#assinatura).

## Remover

1. Desative o modo forte em **Configurações > Acessibilidade**, se estiver ligado.
2. Desinstale a MXQ Home em **Configurações > Apps**. O launcher de fábrica volta sozinho.

## Problemas comuns

**As fotos do pendrive não aparecem em Wallpaper.** Aceite a permissão de arquivos, use JPG ou PNG e deixe as fotos em uma pasta no começo do pendrive. A busca entra em poucos níveis de pastas para não travar.

**"Esta box não tem essa opção".** O firmware veio sem aquela tela. Procure o ajuste em **Ajustes > Configurações do Android**.

**O YouTube ou o navegador não apareceu nos favoritos.** Abra **Todos os apps**, segure sobre ele e escolha **Adicionar aos favoritos**.
