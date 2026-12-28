# GitHub_Action_AWS_PRJ

A minimal **Java 21 + Spring Boot + AWS Lambda** project.

Running the local application prints exactly:

```text
Hello World!
```

Invoking the AWS Lambda handler prints the same message to its logs and returns the string `Hello World!`.

## Prerequisite

Install **JDK 21** and set `JAVA_HOME` to the JDK installation if needed. A JRE alone is insufficient for compiling. Maven Wrapper is included, so installing Maven separately is optional. The first build requires access to Maven Central to download Maven and project dependencies.

## Build and run locally

Open a terminal inside the extracted `GitHub_Action_AWS_PRJ` folder.

The download includes prebuilt local and Lambda packages in `target/`. To run immediately with Java 21, use `java -jar target/GitHub_Action_AWS_PRJ-1.0.0-exec.jar`. Use the full commands below when you want to rebuild and run the tests.

**Windows PowerShell:**

```powershell
.\mvnw.cmd clean verify
java -jar target/GitHub_Action_AWS_PRJ-1.0.0-exec.jar
```

**macOS / Linux / Git Bash:**

```bash
bash ./mvnw clean verify
java -jar target/GitHub_Action_AWS_PRJ-1.0.0-exec.jar
```

The application prints `Hello World!` and exits. It is a console application; it does not start an HTTP server.

You can also run the main class in IntelliJ IDEA:

1. Extract the ZIP and open the project folder or `pom.xml`.
2. Select JDK 21 as the Project SDK and Maven runner/importer JDK.
3. Allow Maven to import the dependencies.
4. Open `GitHubActionAwsPrjApplication.java`.
5. Run its `main` method using the green Run icon.

## What the files do

| File | Purpose |
|---|---|
| `pom.xml` | Dependencies, Java version, local executable JAR and Lambda ZIP packaging |
| `GitHubActionAwsPrjApplication.java` | Local entry point and shared Spring context factory |
| `service/HelloWorldService.java` | Spring-managed service that prints and returns the greeting |
| `lambda/HelloWorldHandler.java` | AWS Lambda entry point; uses the same service |
| `application.properties` | Console-only application with a message-only logging pattern |
| `src/assembly/lambda.xml` | Packages the ordinary application JAR and runtime dependencies under `lib/` |
| `events/hello.json` | Example Lambda event |
| `.github/workflows/ci.yml` | Tests, lint, coverage and packaging on PR updates; optional manual Sonar scan |
| `config/checkstyle/checkstyle.xml` | Build-time static checks |
| `docs/TEST_CASES.md` | Test-case descriptions |
| `docs/CODE_QUALITY.md` | SonarLint / SonarQube for IDE setup, coverage and optional server analysis |

The Lambda handler creates the Spring context on its first invocation and retains it for warm invocations. It does not call the local `main` method. Both entry points call the same `HelloWorldService`.

## Build outputs

After `clean verify`, the `target` directory contains:

| Artifact | Use |
|---|---|
| `GitHub_Action_AWS_PRJ-1.0.0-exec.jar` | Run locally with `java -jar` |
| `GitHub_Action_AWS_PRJ-1.0.0-lambda.zip` | Upload this ZIP to AWS Lambda |
| `GitHub_Action_AWS_PRJ-1.0.0.jar` | Ordinary application JAR used within the Lambda ZIP |

The Lambda ZIP has `lib/` at its root and contains the ordinary application JAR plus its runtime dependency JARs. Use the Lambda ZIP for Lambda, and the executable JAR for local execution.

## Run on AWS Lambda

These are instructions; the project has not been deployed to your AWS account.

1. Build the project using `clean verify`.
2. In AWS Lambda, choose **Create function → Author from scratch**.
3. Use function name `GitHub_Action_AWS_PRJ` and runtime **Java 21**.
4. Use an execution role with basic Lambda logging permissions, such as the managed policy `AWSLambdaBasicExecutionRole`.
5. Upload `target/GitHub_Action_AWS_PRJ-1.0.0-lambda.zip` using **Upload from → .zip file**.
6. Under **Runtime settings**, set the handler to:

   ```text
   com.example.githubactionawsprj.lambda.HelloWorldHandler::handleRequest
   ```

7. For this Spring example, start with **512 MB memory** and **30 seconds timeout** to allow initial startup.
8. Create a test event with this JSON, then choose **Test**:

   ```json
   {}
   ```

Expected Lambda response:

```json
"Hello World!"
```

The function log includes `Hello World!`. AWS also adds its normal invocation metadata to CloudWatch logs.

## Tests

```powershell
.\mvnw.cmd test
```

The suite contains 8 test cases covering local output, Spring bean registration/context lifecycle, command-line overrides, the greeting service, empty/null/populated Lambda events and repeated invocations. They verify the responses and output without invoking the AWS service or simulating the entire managed Lambda runtime. Details are in `docs/TEST_CASES.md`.

## SonarLint and build-time quality checks

Install **SonarQube for IDE** (formerly SonarLint) through **IntelliJ Settings → Plugins → Marketplace**. A VS Code recommendation is also included. The plugin runs in your IDE; it is not a Maven library or automatically installed by this archive.

Run all build checks with:

```powershell
.\mvnw.cmd clean verify
```

This runs Checkstyle, the tests and a JaCoCo coverage gate requiring at least 90% overall production-code line coverage. Open `target/site/jacoco/index.html` to view coverage. JUnit results are in `target/surefire-reports/`.

The application uses SLF4J logging instead of direct `System.out` calls, with the console pattern configured so the visible output remains exactly `Hello World!`.

An optional `sonar` Maven profile and manual GitHub Actions scan option are included. A real Sonar analysis requires your Sonar project URL, key and token. No remote scan runs during an ordinary build or PR by default. See `docs/CODE_QUALITY.md` for setup and commands.

## GitHub Actions

Push the contents of this project folder to the root of a GitHub repository. The included workflow runs `clean verify` when a PR is opened, edited, reopened or updated, and can also be started manually from Actions.

The workflow runs linting, tests, coverage checks and packaging, then uploads packages and quality reports. A manual run can optionally analyse the project on a configured Sonar server and wait for its quality gate. It does not deploy to AWS or introduce an arbitrary PR title convention. Branch approval rules and a future deployment workflow can be added when the target repository and AWS settings are known.

## Reference documentation

- [Spring Boot requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html)
- [AWS Java Lambda handlers](https://docs.aws.amazon.com/lambda/latest/dg/java-handler.html)
- [Java Lambda deployment packages](https://docs.aws.amazon.com/lambda/latest/dg/java-package.html)
- [Maven Wrapper](https://maven.apache.org/tools/wrapper/)
