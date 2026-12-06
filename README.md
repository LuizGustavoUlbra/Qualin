# Qualin

Aplicativo Android para registrar e consultar reposições de peças. O cadastro permite guardar informações da peça e, opcionalmente, anexar uma foto, localização ou endereço consultado pelo CEP.

## Funcionalidades

- Cadastro com código, descrição, quantidade e motivo da reposição.
- Validação dos campos obrigatórios e orientação quando algum dado está ausente ou inválido.
- Histórico local de reposições usando Room.
- Inclusão opcional de foto e localização.
- Consulta de endereço por CEP com a API pública ViaCEP.
- Tema claro e escuro.
- Mensagens de sucesso, validação, permissão e falha de conexão.

## Feito com

Kotlin, Jetpack Compose, Navigation Compose, Room, DataStore Preferences e Retrofit.

Também são usados:

- Material 3 para os componentes visuais.
- Gson para converter a resposta JSON do ViaCEP.
- Google Play Services Location para obter a localização do dispositivo.
- KSP para gerar o código de acesso ao Room.
- AndroidX Activity Compose e Lifecycle.
- Kotlin Coroutines para operações assíncronas.

## Requisitos

- Android Studio com suporte às versões de Gradle e plugins declaradas no projeto.
- Android SDK Platform 37.
- Emulador ou dispositivo Android API 37 ou superior, conforme o minSdk configurado.
- Internet para consultar o ViaCEP.

## Como abrir e executar

1. Abra a pasta raiz do projeto no Android Studio.
2. Aguarde a sincronização do Gradle.
3. Se solicitado, instale o Android SDK Platform 37 pelo SDK Manager.
4. Selecione um emulador ou dispositivo compatível.
5. Execute o módulo app.

O Android Studio cria o arquivo local.properties com o caminho do SDK instalado na máquina. Esse arquivo está no .gitignore e não deve ser enviado ao GitHub.

## Testes e verificações

### Testes automatizados

No Windows PowerShell, execute a partir da raiz do projeto:

    .\gradlew.bat :app:testDebugUnitTest :app:connectedDebugAndroidTest

Se o terminal informar que JAVA_HOME não está definido, configure-o para o JBR incluído na instalação do Android Studio. A execução pelo Android Studio usa o JDK configurado no próprio IDE.

Última execução: 6 de dezembro de 2026. Resultado: BUILD SUCCESSFUL.

- 1 teste unitário local passou. O teste já existente verifica uma operação aritmética básica.
- 3 testes instrumentados passaram no emulador Medium_Phone, API 37. Eles verificam o identificador do app, as mensagens ao enviar o formulário vazio e a preservação do código digitado após a rotação.

### Verificações manuais no emulador

- Formulário vazio: o cadastro foi bloqueado e exibiu “Confira os dados informados” e “Informe o código da peça”.
- Quantidade igual a zero: o cadastro foi bloqueado com “A quantidade precisa ser maior que zero”.
- Rotação retrato-paisagem-retrato: o app continuou aberto, manteve o texto digitado e permitiu rolar o formulário em paisagem.
- CEP incompleto: a busca foi bloqueada com “Informe um CEP com oito dígitos”.
- Falta de internet durante a consulta: o app exibiu “Não foi possível conectar ao ViaCEP. Verifique sua internet” e ofereceu “Tentar de novo”.
- Recusa da localização: o app informou “Permissão negada. Você ainda pode registrar sem localização”.

O emulador foi devolvido à orientação automática, com internet e permissão de localização restauradas. Não foi provocada uma falha real de gravação no Room; o tratamento de IOException e SQLiteException foi revisado no código, mas esse caminho não foi simulado em execução.

## Organização do código

- app/src/main/java/com/example/quali/MainActivity.kt: ponto de entrada da interface Compose.
- app/src/main/java/com/example/quali/data/local/BancoDeDados.kt: entidade, DAO e banco Room.
- app/src/main/java/com/example/quali/data/repository/RepositorioHistorico.kt: leitura e gravação do histórico e das fotos.
- app/src/main/java/com/example/quali/data/remote/ViaCep.kt: serviço Retrofit e modelo da resposta do ViaCEP.
- app/src/main/java/com/example/quali/data/preferences/PreferenciaTema.kt: preferência do tema claro ou escuro.
- app/src/main/java/com/example/quali/ui/navigation/AppNavigation.kt: estrutura principal e navegação entre telas.
- app/src/main/java/com/example/quali/ui/navigation/RotasQuali.kt: rotas e argumentos de navegação.
- app/src/main/java/com/example/quali/ui/screens/RegistroScreen.kt: formulário de reposição, validações, foto e localização.
- app/src/main/java/com/example/quali/ui/screens/HistoricoScreen.kt: histórico de registros.
- app/src/main/java/com/example/quali/ui/screens/ConsultaCep.kt: busca e tratamento de respostas do CEP.
- app/src/main/java/com/example/quali/ui/theme/: cores, tipografia e temas claro e escuro.
- app/src/androidTest/java/com/example/quali/ExampleInstrumentedTest.kt: testes instrumentados de contexto, validação e rotação.
- app/src/test/java/com/example/quali/ExampleUnitTest.kt: teste unitário local existente.

## Autor

Luiz Gustavo Santos de Oliveira · Programação para Dispositivos Móveis · ULBRA 2026/2

## Licença

Ainda não definida.