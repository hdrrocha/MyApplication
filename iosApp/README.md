# iosApp

App iOS que hospeda a UI Compose Multiplatform do módulo `:shared`.

Os arquivos Swift (`iOSApp.swift`, `ContentView.swift`) já estão prontos, mas o
**projeto Xcode (`iosApp.xcodeproj`) não pode ser gerado fora do Xcode** — crie-o uma vez:

## Como montar (uma vez)

1. **Gere o framework do shared:**
   ```bash
   export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
   ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
   ```
   Isso baixa a toolchain Kotlin/Native (konan) e produz `Shared.framework`.

2. **Crie o projeto Xcode** (App SwiftUI) em `iosApp/`, ou use o assistente
   **Kotlin Multiplatform** do Android Studio (plugin KMP) que gera o `iosApp` já ligado
   ao `:shared`. Adicione os dois `.swift` deste diretório ao target.

3. **Linke o framework**: em Build Settings do target iOS, aponte
   `Framework Search Paths` para a saída do `:shared` e adicione um *Run Script* que rode
   `./gradlew :shared:embedAndSignAppleFrameworkForXcode` (gerado pelo plugin KMP).

4. **Firebase (Fase 6)**: adicione `GoogleService-Info.plist` ao target e configure o
   Firebase via SPM/CocoaPods quando ativarmos o Firestore no iOS.

> Em `ContentView.swift`, `MainViewControllerKt.MainViewController()` é a função exportada
> por `shared/src/iosMain/.../MainViewController.kt`.
