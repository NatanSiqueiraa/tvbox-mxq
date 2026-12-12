# Melhorar a TV box

Ajustes feitos à mão, sem root e sem trocar o firmware. Os itens 1 a 8 também estão no app, em **Ajustes > Melhorar a box**, com atalho para cada tela.

Faça um de cada vez e use a box um pouco antes do próximo. Assim dá para saber o que ajudou.

## Comece por estes

### 1. Limite de processos em segundo plano

**Opções do desenvolvedor > Limite de processos em 2º plano > Limite padrão**

Parece bom deixar em zero, mas costuma piorar: o Android fecha cada app ao sair e precisa carregar tudo de novo na volta.

**Em algumas boxes, o valor volta a zero a cada reinício.** Aconteceu na MXQ com Allwinner H3. O Android não deixa um app comum mudar esse ajuste, então é preciso refazer à mão. Quando isso acontece, a MXQ Home mostra o botão **Corrigir lentidão** no alto da tela, que some depois do ajuste. Para repetir menos, deixe a box em espera em vez de tirar da tomada.

Se as opções do desenvolvedor não aparecem, abra **Configurações > Sobre** e clique 7 vezes em **Número da versão**.

### 2. Espaço livre

Deixe pelo menos 1 GB livre. Apague APKs já instalados, vídeos baixados e o cache do navegador e do YouTube.

Limpe o cache só quando faltar espaço. Limpar todo dia faz os apps abrirem mais devagar.

### 3. Apps que você não usa

Em **Configurações > Apps**, desinstale o que for seu e desative o que veio de fábrica, se o botão deixar.

Não desative itens com nomes como Android System, WebView, Google Play Services, Configurações ou teclado. Outros apps dependem deles.

Evite apps de "limpar memória" e "acelerar". Eles ficam abertos o tempo todo e disputam a pouca memória da box.

## Vídeo e rede

### 4. Resolução

Use **1080p a 60 Hz**. A caixa promete 4K, mas o chip dessas boxes costuma sofrer para manter 4K na tela inteira. No YouTube, comece em 1080p e baixe para 720p se travar.

### 5. Rede

Nesta ordem de preferência:

1. Cabo de rede.
2. Wi-Fi de 5 GHz, se a box enxergar a rede.
3. Wi-Fi de 2,4 GHz, com a box longe da parte de trás da TV e de outros cabos USB.

## Ajustes menores

### 6. Animações do sistema

Em **Opções do desenvolvedor**, deixe as três escalas de animação em **0,5x** ou **desativadas**. A box não fica mais potente, só para de esperar a animação terminar. A transição da MXQ Home continua funcionando com elas desligadas.

### 7. Data e hora

Deixe no automático, em **Configurações > Data e hora**, com o fuso horário certo.

Se a box ligar marcando **31 de dezembro** ou **1º de janeiro**, ela perdeu a hora ao ficar sem energia. É a data zero do Android, de 1970. Isso aconteceu na MXQ com Allwinner H3, e a hora certa voltou depois.

Enquanto a hora está errada, o YouTube e muitos sites podem recusar a conexão. Nesse tempo, a MXQ Home mostra **Esperando a internet para acertar a hora** no lugar do relógio. Se o aviso não sumir em alguns minutos, confira a rede e o ajuste automático.

### 8. Calor e reinício

Deixe espaço em volta da box e não coloque nada em cima. Quente, o chip reduz a própria velocidade. Reinicie quando ela ficar lenta, tirando da tomada por 10 segundos, e depois confira o item 1.

## Segurança

Vale para qualquer TV box Android sem certificação, e não só para a MXQ.

Em junho de 2025, o FBI [alertou](https://www.ic3.gov/PSA/2025/PSA250605) sobre o BADBOX 2.0, um malware encontrado em aparelhos Android baratos, inclusive boxes de streaming. Ele pode vir de fábrica ou entrar por lojas de apps não oficiais. Isso não quer dizer que a sua box está infectada, mas compensa se prevenir:

- Não use banco, e-mail principal nem compras na box.
- Entre no YouTube com uma conta Google separada.
- Se o roteador tiver rede de convidados, coloque a box nela.
- Instale só apps de origem conhecida.
- Desligue a depuração USB quando não estiver usando.

Trocar de tela inicial não remove malware.

## O que não recomendamos

- **Firmware da internet:** caixas iguais têm placas diferentes por dentro. O arquivo errado pode inutilizar a box.
- **Root:** o risco é parecido, e o ganho no uso diário é pequeno.
- **Forçar renderização por GPU** nas opções do desenvolvedor: em chips gráficos fracos, pode piorar.

## Descobrir o hardware real

Abra **Ajustes > Sobre esta box** e compare:

- **Android:** vale o nível de API. O outro texto pode ter sido trocado pelo vendedor.
- **RAM:** a estimativa do app soma a memória livre e a que está em uso. Ela pode ficar um pouco abaixo do real: de 700 MB a 1 GB indicam 1 GB. Se a box informa 8 GB e a estimativa não chega perto, o valor é falso.

## Exemplo: MXQ Pro 4K 5G com Allwinner H3

Dados lidos em uma box real, em dezembro de 2026:

| Item | A box informa | O que parece ser |
| --- | --- | --- |
| Android | 11.1 | 7.0 (API 24) |
| Chip | sun8iw7p1 | Allwinner H3 ou H2+, 4 núcleos de 32 bits |
| Velocidade | 1,0 GHz | Igual |
| RAM | 8 GB | 1 GB: o app estimou 0,98 GB |
| Espaço para apps | 4,1 GB | Igual, com 1,8 GB livre |
| Tela do Android | 1280 x 720 | Igual. Menus e apps são desenhados em 720p |

O que muda na prática:

- **Um app pesado por vez.** Feche o navegador antes de abrir vídeo.
- **Espaço é o ponto fraco.** Com 4,1 GB no total, instale só o que usa e guarde arquivos no pendrive.
- **Vídeo:** pelo [material da Allwinner](https://www.allwinnertech.com/uploads/pdf/201608011519593c.pdf), o H3 decodifica 1080p a 60 quadros em H.264 e H.265. Outros formatos podem cair no processador e travar. Nesse caso, use 720p.
- **Navegador:** o Chrome 119 foi a [última versão para Android 7](https://groups.google.com/a/chromium.org/g/chromium-dev/c/B9AYI3WAvRo). Ele não recebe mais correções de segurança, então não faça login em contas importantes.
- **Apps novos podem não instalar.** Muitos já pedem um Android mais recente, mesmo que a box diga ser 11.
