# Vaga Certa

Aplicativo Android de gestão do estacionamento do campus. A portaria consulta a placa e registra passagens. A aba Cadastros permite editar responsáveis e veículos. A aba Ocupação conta visitas abertas e organiza as entradas por data e turno.

## Executar no Android Studio no Windows

1. Instale o [Android Studio](https://developer.android.com/studio) com o Android SDK. Em **More Actions → SDK Manager** (ou **Tools → SDK Manager**), instale **Android SDK Platform 35**. Em **SDK Tools**, marque **Android SDK Platform-Tools**, **Android Emulator** e **Android SDK Build-Tools 34.0.0** (ative **Show Package Details** para escolher a versão).
2. Clique em **Open** e selecione a pasta **Vaga Certa**, onde está `settings.gradle.kts`. Aguarde a sincronização do Gradle. Na primeira vez é preciso internet para baixar as dependências. Se solicitado, aceite as licenças após lê-las.
3. Em **Settings → Build, Execution, Deployment → Build Tools → Gradle**, configure o **Gradle JDK** para JDK 17 ou 21. Use o Gradle Wrapper do projeto. Se o SDK não for encontrado, confira o caminho em **SDK Manager → Android SDK Location**.
4. Em **Tools → Device Manager**, crie um dispositivo virtual, selecione um telefone e uma imagem Android API 35, conclua e inicie o emulador. Para usar um aparelho físico com Android 8.0 ou superior, ative a depuração USB, conecte o cabo e autorize o computador no aparelho.
5. Na barra superior, escolha **app**, selecione o dispositivo e clique em **▶ Run**. Ao abrir o aplicativo, comece pela aba **Cadastros**.

## Demonstrar em cinco minutos

1. Cadastre **Lia Exemplo**, identificação **DEMO01**. Cadastre um veículo temporário ativo **ABC1D23**, modelo **Compacto**, cor **azul**, e selecione Lia como responsável.
2. Em Portaria, consulte **abc-1d23**. Confira responsável e autorização. Registre a entrada. Abra Ocupação e confira um veículo presente.
3. Feche e reabra o aplicativo. Confira a permanência e registre a saída pela mesma placa. O total passa a zero e o histórico preserva os horários.
4. Edite o veículo em Cadastros e desmarque **Cadastro ativo**. Consulte a placa novamente para demonstrar o bloqueio de entrada.

## Testes e APK

No terminal PowerShell do Android Studio, aberto na pasta Vaga Certa:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Os testes cobrem normalização, formato da placa e limites dos turnos. Os testes de integração usam Robolectric e Room para verificar duplicatas, autorização, bloqueio de edição durante a visita e preservação do histórico. A primeira execução também baixa o ambiente de teste do Android. O APK de demonstração fica em `app/build/outputs/apk/debug/app-debug.apk`. Para instalar pelo terminal com um dispositivo conectado, use `.\gradlew.bat installDebug`.

## Estrutura e decisões

O módulo app contém a interface Compose em MainActivity.kt. Patio.kt reúne as entidades Pessoa, Veiculo e Visita, as validações, o DAO transacional e o banco Room. O histórico guarda a placa da época da entrada. Índices únicos protegem a identificação funcional e a placa. O aplicativo usa o relógio e o fuso do dispositivo. Os dados ficam no armazenamento privado e são apagados ao limpar os dados do aplicativo.

As hipóteses para validação com o professor, o backlog e os critérios de aceite estão em [Projeto acadêmico](ACADEMICO.md).

## Diagramas

- [Casos de uso da portaria](docs/diagramas/casos-de-uso-portaria.md)
- [Casos de uso de cadastros](docs/diagramas/casos-de-uso-cadastros.md)
- [Arquitetura do aplicativo](docs/diagramas/arquitetura.md)

Os arquivos usam Mermaid. Abra a prévia Markdown com suporte a Mermaid para visualizar os diagramas.
