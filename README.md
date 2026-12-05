# Vaga Certa

Aplicativo Android para gerenciar o estacionamento do campus. Feito com Kotlin, Jetpack Compose e Room. Os dados ficam armazenados no aparelho.

## Como rodar

1. Abra no Android Studio a pasta que contém o arquivo `settings.gradle.kts`.
2. No **SDK Manager**, instale o **Android SDK Platform 35** e o **Build-Tools 34.0.0**. Use **JDK 17 ou 21** no Gradle e aguarde a sincronização.
3. Selecione **app** e um emulador ou celular com Android 8.0 ou superior. Clique em **Run**.

Para experimentar, cadastre uma pessoa e um veículo com a placa `ABC1D23`. Consulte a placa na **Portaria**, registre a entrada e veja o resultado em **Ocupação**.

## Gerar o APK no Windows

```powershell
.\gradlew.bat assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.