# XainoCheat
<img width="134" height="134" alt="XainoCheat logo" src="https://github.com/user-attachments/assets/30313205-a823-4b69-a89c-cb40993ab91a" />

## Development

### Requirements

- Git
- JDK 17
- JDK 8
- IntelliJ IDEA or Visual Studio Code

Project uses:

- Minecraft 1.8.9
- Forge 1.8.9
- Essential Loom
- Gradle 8.8
- Java 8 Toolchain

JDK 17 is used to run Gradle.

JDK 8 is used by the Java compiler. Make sure it is installed and detected by Gradle.

### Getting source code

Clone the repository:

```bash
git clone https://github.com/sialsialsial/xainocheat.git
cd xainocheat
```

You can also download the repository as ZIP and extract it.

Open the `xainocheat` folder. This is the main project folder.

### IDE setup

**IntelliJ IDEA**

1. Open IntelliJ IDEA.
2. Select `Open`.
3. Select the `xainocheat` folder.
4. Wait for Gradle sync.
5. Open Gradle settings.
6. Set Gradle JVM to JDK 17.
7. Make sure JDK 8 is installed and detected.

**Visual Studio Code**

1. Install Visual Studio Code.
2. Install `Extension Pack for Java`.
3. Install `Gradle for Java`.
4. Open the `xainocheat` folder.
5. Wait for the project to load.
6. Make sure Gradle uses JDK 17 and can find JDK 8.

Other text editors can be used to edit the code, but IntelliJ IDEA and VS Code are recommended for this project.

### Project structure

Main source code:

`src/main/java/com/github/sialsialsial/xainocheat/`

- `XainoCheatMain.java` — Main mod class, has AS IS disclaimer and registers CliclGui.java to Forge Event Bus. 
- `ClickGui.java` — ClickGUI, all modules, and binds.

Resources:

`src/main/resources/`

Build configuration:

- `build.gradle.kts`
- `gradle.properties`
- `gradle/wrapper/`

### Building

Gradle Wrapper is already included. You don't need to install Gradle manually.

Open terminal in the project folder.

**Windows CMD:**

```bat
gradlew.bat build
```

**Windows PowerShell:**

```powershell
.\gradlew.bat build
```

**Linux / macOS:**

```bash
./gradlew build
```

After successful build, the final remapped JAR is located in:

`build/libs/`

Intermediate JAR files are located in:

`build/intermediates/`

Use the final JAR from `build/libs/`.

### Running development client

To start the Minecraft development client:

**Windows CMD:**

```bat
gradlew.bat runClient
```

**Windows PowerShell:**

```powershell
.\gradlew.bat runClient
```

**Linux / macOS:**

```bash
./gradlew runClient
```

This starts the configured Forge 1.8.9 client.

### GitHub Actions

The repository has a GitHub Actions workflow.

It runs on:
- Push
- Pull requests

The workflow uses Temurin JDK 17 and runs:

```bash
./gradlew build
```

The workflow uploads build JAR files as an artifact named `mod-jar`.

To download it:

1. Open the repository on GitHub.
2. Go to `Actions`.
3. Select a workflow run.
4. Find `Artifacts`.
5. Download `mod-jar`.

These are CI artifacts, not GitHub Releases.

## License

This project is licensed under the MIT License.

See [LICENSE](LICENSE) for more information.
