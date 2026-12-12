# Onde fica cada coisa

## Pastas

```text
tvbox-mxq/
├── app/
│   ├── build.gradle            versão do app, Android mínimo e assinatura
│   └── src/main/
│       ├── AndroidManifest.xml telas, permissões e modo forte
│       ├── java/.../tvboxmxq/  código (tabela abaixo)
│       └── res/
│           ├── layout/         desenho das telas
│           ├── drawable/       fundos, cartões e ícone
│           └── values/         textos, cores e estilos
├── docs/                       esta documentação
├── ferramentas/                script do teste automático
└── .github/workflows/          compilação e teste na nuvem
```

## Código

Caminho base: `app/src/main/java/io/github/natansiqueiraa/tvboxmxq/`

| Pasta | O que tem |
| --- | --- |
| `home/` | `HomeActivity`: relógio, favoritos e botões |
| `apps/` | `AllAppsActivity`: grade com todos os apps |
| `settings/` | Ajustes, Melhorar a box e Sobre esta box. `ListScreenActivity` é a base das três |
| `wallpaper/` | `WallpaperActivity` é a tela, `ImageFinder` procura as fotos e `Wallpapers` mostra e salva |
| `guard/` | `HomeGuardService`: modo forte |
| `data/` | `AppRepository` lista os apps, `Prefs` guarda as escolhas e `ProcessLimit` lê o limite de processos |
| `ui/` | `TvActivity` é a base de todas as telas e corrige o tamanho em 720p, 1080p ou 4K. Também tem as peças comuns: cartão, menu do app, ícones, transição e trabalho em segundo plano |

## Caminho entre as telas

```mermaid
flowchart LR
    Home --> Todos[Todos os apps]
    Home --> Ajustes
    Home --> App[App escolhido]
    Todos --> App
    Ajustes --> Wallpaper
    Ajustes --> Melhorar[Melhorar a box]
    Ajustes --> Sobre[Sobre esta box]
    Melhorar --> Android[Configurações do Android]
```

## Quero mudar...

| O quê | Onde |
| --- | --- |
| Um texto | `res/values/strings.xml` |
| A cor do foco ou dos cartões | `res/values/colors.xml` |
| O tamanho dos cartões da home | `res/layout/item_favorite.xml` |
| Os favoritos sugeridos na primeira vez | `AppRepository.suggestFavorites` |
| Os fundos prontos | `res/drawable/wall_*.xml` e a lista em `Wallpapers.BuiltIn` |
| As dicas de melhoria | `OptimizeActivity` e `docs/MELHORIAS.md` |
| A velocidade da transição | `Ui.FADE_MS` |

## Regras do projeto

1. Nada pesado na thread da tela. Use `Background.run`.
2. Nenhuma biblioteca nova sem motivo registrado em [TECNOLOGIAS.md](TECNOLOGIAS.md).
3. Toda tela precisa funcionar só com setas e Enter, e também só com mouse.
4. Uma tela do Android pode não existir na box. Abra com `Ui.openFirst` e passe alternativas.
