# Melhorar a TV box

Ajustes feitos à mão, sem root e sem trocar o firmware. Os itens 1 a 8 também estão no app, em **Ajustes > Melhorar a box**, com atalho para cada tela.

Faça um de cada vez e use a box um pouco antes do próximo. Assim dá para saber o que ajudou.

## Comece por estes

### 1. Limite de processos em segundo plano

**Opções do desenvolvedor > Limite de processos em 2º plano > Limite padrão**

Parece bom deixar em zero, mas costuma piorar: o Android fecha cada app ao sair e precisa carregar tudo de novo na volta.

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

Deixe no automático. Com a hora errada, o YouTube e muitos sites recusam a conexão.

### 8. Calor e reinício

Deixe espaço em volta da box e não coloque nada em cima. Quente, o chip reduz a própria velocidade. Reinicie uma vez por semana, tirando da tomada por 10 segundos.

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

Abra **Ajustes > Sobre esta box** e tire uma foto. Compare as duas primeiras linhas: se a box informa Android 11, mas o nível de API indica Android 7.1, o sistema é um 7.1 com o nome trocado.

Em firmwares muito alterados, até a memória informada pode estar errada.
