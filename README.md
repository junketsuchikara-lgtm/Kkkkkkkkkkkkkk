# Nexus-Build  — Android

Projeto Kotlin gerado pelo Nexus Build.

- Package: com.Nexus.build
- Android SDK: compile/target 36; min 23
- Android Gradle Plugin: 8.13.0
- Gradle: 8.14.4
- Kotlin Gradle Plugin: 2.4.21
- JDK: 17

## Compilar
Abra esta pasta no Android Studio com Android SDK 36 e sincronize Gradle. Use Build → Build APK(s). Ou envie o projeto ao GitHub e execute .github/workflows/android.yml; o resultado será um APK de depuração. Para publicação, configure assinatura de release e segredos fora do repositório.

## Modo webview
URL inicial: https://nexusbuild-3ac.pages.dev/. Domínios confiáveis: nexusbuild-3ac.pages.dev. O WebView mantém acesso a arquivos locais desativado, cancela erros TLS e usa callbacks de câmera, microfone, localização, seletor de arquivos e downloads quando configurados.

## Serviços
A classe de serviço é um esqueleto de integração com notificação. Conecte uma tarefa real e confirme os requisitos do tipo selecionado antes de distribuir. Android pode limitar o início e a duração dos serviços.

O ZIP contém fontes e configuração, não APK já compilado ou assinatura de produção.
