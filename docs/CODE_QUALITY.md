# Tests, SonarLint and code quality

## What is included

| Feature | Where it runs | Setup needed |
|---|---|---|
| JUnit 5 unit and Spring integration tests | Maven / GitHub Actions | JDK 21 |
| JaCoCo HTML and XML coverage reports | Maven / GitHub Actions | Included in the POM |
| Minimum 90% overall production-code line coverage | Maven `verify` | Included in the POM |
| Checkstyle static checks | Maven `validate` and later phases | Included in the POM |
| SonarQube for IDE, formerly SonarLint | IntelliJ IDEA or VS Code | Install the IDE extension |
| Optional SonarScanner and remote quality gate | Maven / a manually selected GitHub Actions run | SonarQube project, URL and token |

SonarQube for IDE is an IDE extension, not a Maven dependency. It must be installed in your IDE. This archive includes setup instructions and a VS Code extension recommendation; it does not install software on your computer. A server analysis is separately configured and does not run automatically in the default build.

## Run the checks locally

From the project root in Windows PowerShell:

```powershell
.\mvnw.cmd clean verify
```

On macOS/Linux:

```bash
bash ./mvnw clean verify
```

The build runs Checkstyle, compiles the application, runs the tests, builds the local/Lambda packages, generates coverage reports and enforces the coverage threshold. The build fails when a required check fails.

To run tests only:

```powershell
.\mvnw.cmd test
```

`test` collects JaCoCo execution data. Use `verify` to also generate reports and enforce the coverage gate.

## Reports

| Location | Contents |
|---|---|
| `target/surefire-reports/` | JUnit execution results |
| `target/site/jacoco/index.html` | Human-readable coverage report; open in a browser |
| `target/site/jacoco/jacoco.xml` | Coverage report consumed by SonarScanner |
| `target/checkstyle-result.xml` | Static-check results |

JaCoCo is configured in `pom.xml`. The 90% line-coverage minimum is the `jacoco.minimum.line.coverage` property. No production classes are excluded to inflate coverage. This local threshold is separate from a SonarQube server's quality gate, which may apply additional requirements such as new-code coverage.

Checkstyle configuration is in `config/checkstyle/checkstyle.xml`. It checks tabs, final newlines, long Java lines, wildcard/unused imports, empty statements, equals/hashCode consistency and multiple statements on one line. It also rejects direct `System.out` / `System.err` printing in Java code. The application uses SLF4J logging with a message-only console pattern, preserving the exact `Hello World!` output.

## Enable SonarLint / SonarQube for IDE in IntelliJ IDEA

1. Open this Maven project and select JDK 21.
2. Open **Settings → Plugins → Marketplace**.
3. Search for **SonarQube for IDE** (the extension previously named SonarLint).
4. Install it and restart IntelliJ if requested.
5. Import Maven changes and build the project so Java classpath information is available.
6. Open a Java file to see supported local findings. You can also right-click a file and choose the SonarQube analysis action.

Standalone IDE analysis can be used without binding the project to a server. If you already use SonarQube Server or SonarQube Cloud, configure Connected Mode in the IDE and bind to the corresponding project to synchronise supported quality-profile settings. Keep personal connections and tokens in the IDE's credential storage, outside this repository.

SonarQube for IDE and a server scanner have different capabilities. An absence of local IDE findings is not a claim that the server quality gate will pass.

## Optional VS Code setup

The tracked `.vscode/extensions.json` recommends the Java Extension Pack and `SonarSource.sonarlint-vscode`. Open Extensions, install the recommendations and import the Java project. This is a recommendation, not an automatic installation or a stored server binding.

## Optional SonarQube Server analysis

The `sonar` Maven profile pins SonarScanner for Maven. Coverage and JUnit report paths are already configured in `pom.xml`.

You need an existing reachable SonarQube project and an authorised token before running a server scan. Configure `SONAR_TOKEN` through your local secret-management process rather than committing it to a file or placing the token on a command line.

Example PowerShell invocation, after setting the environment variables:

```powershell
.\mvnw.cmd -Psonar clean verify sonar:sonar `
  "-Dsonar.host.url=$env:SONAR_HOST_URL" `
  "-Dsonar.projectKey=$env:SONAR_PROJECT_KEY" `
  "-Dsonar.qualitygate.wait=true"
```

Example Bash invocation:

```bash
bash ./mvnw -Psonar clean verify sonar:sonar \
  "-Dsonar.host.url=$SONAR_HOST_URL" \
  "-Dsonar.projectKey=$SONAR_PROJECT_KEY" \
  -Dsonar.qualitygate.wait=true
```

For SonarQube Cloud, also pass the project organisation through `-Dsonar.organization` and follow the project's generated scanner configuration, including any region-specific settings. Use the endpoint and configuration supplied by your Sonar project rather than assuming that an AWS region determines the Sonar endpoint.

The scanner sends source/analysis information to the configured Sonar service. No server scan or code upload has been performed while preparing this project.

## GitHub Actions configuration

On PR creation/update, the workflow runs the local lint, tests and coverage gate. It uploads test/coverage/lint reports even when a later check fails, where those reports exist. Build packages are uploaded only after the required successful steps.

A remote Sonar analysis is an explicit opt-in on a **manual workflow run**. To configure it:

1. In your GitHub repository, open **Settings → Secrets and variables → Actions**.
2. Add the following values:

   | Kind | Name | Meaning |
   |---|---|---|
   | Secret | `SONAR_TOKEN` | Token authorised for the Sonar project |
   | Variable | `SONAR_HOST_URL` | Reachable Sonar server/project endpoint |
   | Variable | `SONAR_PROJECT_KEY` | Exact Sonar project key |
   | Optional variable | `SONAR_ORGANIZATION` | Organisation key for applicable Cloud projects |

3. In **Actions → Java tests and code quality → Run workflow**, select **Run a remote SonarQube analysis**.
4. The workflow validates the required settings, runs the scanner and waits for the server's quality gate. Missing settings or a failed quality gate fail that opted-in run.

The default PR build does not require a token, run a privileged PR-target workflow or upload code to Sonar. The manual scan option does not by itself provide automatic PR decoration or a required Sonar PR check. Those require the appropriate Sonar/GitHub integration and repository policy configuration.

This project has not installed an IDE plugin, created a Sonar account, bound a remote project or executed a live Sonar analysis. Checkstyle results and JaCoCo coverage are the locally verified checks; they are not presented as a substitute Sonar report.

## Official documentation

- [SonarQube for IntelliJ installation](https://docs.sonarsource.com/sonarqube-for-intellij/getting-started/installation)
- [SonarQube for VS Code installation](https://docs.sonarsource.com/sonarqube-for-vs-code/getting-started/installation)
- [SonarScanner for Maven](https://docs.sonarsource.com/sonarqube-server/analyzing-source-code/scanners/sonarscanner-for-maven)
- [Java coverage and Sonar](https://docs.sonarsource.com/sonarqube-cloud/analyzing-source-code/test-coverage/java-test-coverage)
- [JaCoCo coverage checks](https://www.jacoco.org/jacoco/trunk/doc/check-mojo.html)
- [Maven Checkstyle Plugin](https://maven.apache.org/plugins/maven-checkstyle-plugin/usage.html)
