# Compilar e publicar

## Pela nuvem

Cada envio para o branch `main` gera um APK sozinho:

1. Abra a aba [Actions](../../../actions) do repositório.
2. Entre na execução mais recente de **Gerar APK**.
3. Baixe **MXQ-Home** em Artifacts. É preciso estar logado no GitHub.

## Publicar uma versão

1. Em `app/build.gradle`, aumente `versionCode` em 1 e ajuste `versionName`.
2. Envie a mudança.
3. Crie e envie a tag com o mesmo número:

```powershell
git tag v0.1.0
```

```powershell
git push origin v0.1.0
```

O APK aparece na aba Releases em alguns minutos.

## No seu PC (opcional)

Instale o [Android Studio](https://developer.android.com/studio), abra a pasta do projeto e espere a sincronização. Depois, no terminal:

```powershell
.\gradlew.bat assembleRelease
```

O APK sai em `app/build/outputs/apk/release/`.

## Teste automático

O workflow **Testar telas** abre cada tela, com a mesma resolução da MXQ testada, em um Android 7.0 virtual e falha se o app fechar sozinho. As capturas ficam no branch [`capturas`](../../../tree/capturas). O emulador não imita os defeitos do firmware da MXQ, então o teste final é sempre na box.

## Assinatura

O Android só atualiza um app se a versão nova tiver a mesma assinatura. Sem chave configurada, cada compilação na nuvem usa uma chave de teste diferente, e é preciso desinstalar antes de atualizar. Por isso, as versões com tag só são publicadas com a chave fixa.

Para ter uma chave fixa, crie uma com o `keytool`, que vem no JDK e no Android Studio:

```powershell
keytool -genkeypair -v -keystore mxq.jks -alias mxq -keyalg RSA -keysize 4096 -validity 10000
```

Guarde o `mxq.jks` e a senha fora do repositório, com cópia. Sem eles não dá para atualizar o app.

Depois, em **Settings > Secrets and variables > Actions**, crie os dois primeiros. Os outros só são necessários se o alias não for `mxq` ou se a chave tiver outra senha:

| Segredo | Valor |
| --- | --- |
| `MXQ_KEYSTORE_BASE64` | O arquivo `mxq.jks` em base64 |
| `MXQ_KEYSTORE_PASSWORD` | Senha do arquivo |
| `MXQ_KEY_ALIAS` | Opcional. Alias da chave |
| `MXQ_KEY_PASSWORD` | Opcional. Senha da chave |

Para copiar o arquivo em base64:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$PWD\mxq.jks")) | Set-Clipboard
```
