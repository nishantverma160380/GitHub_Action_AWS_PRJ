# Test cases

The test suite uses JUnit 5, AssertJ and Spring Boot's output-capture support. It runs locally without an AWS account or a live Sonar server.

| ID | Case | Expected behaviour | Test class |
|---|---|---|---|
| TC-01 | Run the local application | Exactly one `Hello World!` line, no stderr, successful return | `GitHubActionAwsPrjApplicationTest` |
| TC-02 | Start and close the Spring context | Greeting service is registered, context active before close and inactive after close | `GitHubActionAwsPrjApplicationTest` |
| TC-03 | Supply a command-line application-name override | Spring environment uses the supplied value | `GitHubActionAwsPrjApplicationTest` |
| TC-04 | Invoke the greeting service | Returns `Hello World!` and logs exactly one greeting | `HelloWorldServiceTest` |
| TC-05 | Invoke Lambda with an empty JSON object | Returns and logs the greeting | `HelloWorldHandlerTest` parameterised case |
| TC-06 | Invoke Lambda with a null event | Returns and logs the greeting without dereferencing the event | `HelloWorldHandlerTest` parameterised case |
| TC-07 | Invoke Lambda with unrelated/nested event fields | Ignores event fields and returns/logs the greeting | `HelloWorldHandlerTest` parameterised case |
| TC-08 | Repeat invocations and create another handler instance | Each invocation returns/logs one greeting and remains usable | `HelloWorldHandlerTest` |

The repeated-invocation test verifies observable behaviour; it does not depend on reflection into the private context holder. The source retains a shared lazy-initialised Spring context for Lambda warm invocations.

`clean verify` also enforces static checks and a minimum 90% overall production-code line-coverage ratio. The build does not exclude production classes from the coverage calculation. See `CODE_QUALITY.md` for commands and report paths.

The tests exercise local Java/Spring execution and direct handler calls. They do not claim to emulate the complete AWS-managed runtime, IAM policies or live CloudWatch delivery. The packaged executable and Lambda ZIP are additionally smoke-tested when preparing the downloadable project; details are recorded in `VERIFICATION.md`.
