# O que foi usado e por quê

## No app

| Item | Escolha | Motivo |
| --- | --- | --- |
| Linguagem | Java 11 | Pedido do projeto. Não acrescenta biblioteca ao APK |
| Interface | Views nativas e layouts XML | São o caminho mais leve no Android |
| Bibliotecas | Nenhuma | Menos memória, APK menor e menos coisa para atualizar |
| Dados salvos | SharedPreferences | Só guarda favoritos, ocultos e wallpaper |
| Fundos prontos | Degradês em XML | Não precisam de arquivos de imagem |
| Android mínimo | 4.4 (API 19) | Cobre MXQ antigas |
| Android alvo (`targetSdk`) | 9 (API 28) | Lê fotos do pendrive do mesmo jeito em todas as versões |

## Na compilação

| Ferramenta | Versão | Para quê |
| --- | --- | --- |
| Gradle | 9.6.1 | Organiza a compilação |
| Android Gradle Plugin | 9.5.3 | Gera o APK |
| JDK (Temurin) | 21 | Executa o Gradle e compila o Java |
| Android SDK | API 36 | Referência para compilar |
| R8 | Incluído no plugin | Remove o que não é usado |
| GitHub Actions | Nuvem, grátis em repositório público | Compila e testa sem instalar nada no PC |
| Git para Windows | 2.56.1 | Envia o código ao GitHub |

O teste automático abre o app em um Android 7.0 virtual com 1 GB de RAM e tela de 720p. Usa o [android-emulator-runner](https://github.com/ReactiveCircus/android-emulator-runner).

## Permissões

| Permissão | Uso |
| --- | --- |
| `READ_EXTERNAL_STORAGE` | Ler fotos do pendrive. Só é pedida na tela Wallpaper |
| Acessibilidade | Só no modo forte, que a pessoa liga à mão |

Não há permissão de internet, então o app não consegue enviar dados.

## O que ficou de fora

- **Kotlin com Jetpack Compose e Flutter:** bons para outros projetos, mas colocam mais código e memória em uma box que pode ter 1 GB de RAM.
- **Tela em HTML (WebView):** manteria um navegador aberto o tempo todo.
- **Biblioteca Leanback, do Android TV:** pesada para uma tela tão simples.
- **Desfoque e vídeo de fundo:** exigem demais da placa de vídeo.
- **Previsão do tempo:** precisaria de internet e de atualização em segundo plano.

## Cuidados com a memória

- O wallpaper é reduzido ao tamanho da tela e usa 2 bytes por pixel, em vez de 4.
- Os ícones ficam em um cache de no máximo 4 MB, esvaziado quando o Android pede memória.
- Nenhum serviço fica ligado, a não ser o modo forte, se você ativar.
