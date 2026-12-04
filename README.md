# Três Telas — Android em Java

**Nome:** Daniel fontes de Jesus Freitas

**Turma:** G101662

Aplicativo com três Activities que compara duas formas de devolver dados à Home.

## Como executar

1. Abra esta pasta no Android Studio.
2. Configure o Gradle JDK como **JDK 17** e instale o **Android SDK 35** pelo SDK Manager.
3. Aguarde a sincronização do Gradle.
4. Execute o módulo `app` em um emulador ou celular com Android 6.0 (API 23) ou superior.

O projeto inclui Gradle Wrapper 8.11.1 e Android Gradle Plugin 8.9.2. Não é necessário instalar Gradle separadamente. A primeira compilação precisa de internet para baixar as dependências.

No Windows:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

No Linux/macOS:

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Configure o SDK pelo Android Studio, pela variável `ANDROID_HOME` ou por um `local.properties` local (não versionado).

## Fluxos implementados

| Tela | Recebe | Envia | Mecanismo |
| --- | --- | --- | --- |
| MainActivity (Home) | Cidade e resultado da cor | Nome para Second e Third | `startActivity` para Second; launcher para Third |
| SecondActivity | Nome | Cidade para uma nova Home | `startActivity`, sem `setResult` e sem `finish` |
| ThirdActivity | Nome | Cor para a Home que a abriu | `setResult(RESULT_OK, intent)` e `finish()` |

O launcher da Third é um campo de `MainActivity`, registrado com `registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), ...)`. Ao usar Voltar na Third sem enviar uma cor, o resultado padrão é `RESULT_CANCELED`: a Home exibe exatamente **Nenhuma cor escolhida**.

“Com launcher” refere-se ao `ActivityResultLauncher`, não a um ícone extra do aplicativo. Somente MainActivity possui o filtro `MAIN/LAUNCHER` no Manifest. As três Activities estão registradas; Second e Third são internas (`exported="false"`).

### Diferença na pilha de telas

Na Second, a sequência é `Home original → Second → nova Home`. Pressionar Voltar nessa nova Home mostra a Second, pois ela não foi encerrada. Esse comportamento é intencional e faz parte da comparação solicitada. Nome e resposta anterior da cor são transportados para a nova Home.

Na Third, a sequência é `Home → Third → mesma Home`: a Third termina depois de devolver o resultado. A resposta da cidade permanece na Home.

O estado das respostas é salvo durante recriações da Home, como uma rotação. Os campos têm IDs para restauração automática do texto. Cidade e cor vazias mostram erro no próprio campo; nome vazio recebe a saudação “Olá, visitante!”. Os layouts são roláveis e respeitam barras do sistema e teclado.

## Validação realizada

`assembleDebug`, `testDebugUnitTest` e `lintDebug` concluídos com **BUILD SUCCESSFUL** usando JDK 17, Gradle 8.11.1 e SDK 35. Os **7 testes Robolectric (API 34)** passaram, sem falhas ou testes ignorados:

- Nome e cidade no fluxo Second → nova Home, sem encerrar a Second.
- Nome e cor no fluxo do launcher da Third, preservando a cidade.
- Voltar da Third com `RESULT_CANCELED` e a mensagem exigida.
- Nome e respostas preservados após recriação da Home.
- Cidade vazia sem navegação.
- Cor vazia sem encerrar a Third.
- Resultado sem Intent tratado sem falha.

O Lint terminou sem erros; restam 3 avisos informativos (versões mais novas de duas bibliotecas e regras de backup do Android 12). A assinatura do APK debug foi verificada com `apksigner`. Os testes usam Android simulado pelo Robolectric; não houve execução em aparelho físico ou emulador. O roteiro abaixo permite conferir a interface nesses dispositivos.

## Roteiro de verificação manual

1. Digite “Daniel” na Home e abra a cidade. Confira “Olá, Daniel!”.
2. Digite “Salvador” e envie. Confira “Cidade: Salvador” no primeiro texto da nova Home.
3. Abra a cor, confira a saudação, digite “Azul” e devolva. Confira “Cor favorita: Azul” no segundo texto e a cidade preservada.
4. Abra a cor novamente e use Voltar do sistema. Confira “Nenhuma cor escolhida”. Se o teclado estiver aberto, o primeiro Voltar pode apenas ocultá-lo; o próximo sai da tela.
5. Gire a Home e confira o nome e as duas respostas preservados.
6. Tente enviar cidade/cor vazias: a tela deve permanecer aberta, com um erro no campo.
7. Confira o histórico da Second usando Voltar na nova Home. Sair da Home original com Voltar é a navegação normal do Android, não um fechamento inesperado.

## Referências

- [Activity Result APIs — Android Developers](https://developer.android.com/training/basics/intents/result)
- [Activities e pilha de navegação — Android Developers](https://developer.android.com/guide/components/activities/tasks-and-back-stack)
- [Compatibilidade do AGP 8.9 — Android Developers](https://developer.android.com/build/releases/agp-8-9-0-release-notes)
