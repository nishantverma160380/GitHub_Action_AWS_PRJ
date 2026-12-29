package com.example.githubactionawsprj;

import com.example.githubactionawsprj.service.HelloWorldService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class GitHubActionAwsPrjApplicationTest {

    @Test
    void localApplicationPrintsExactlyHelloWorldAndExits(CapturedOutput output) {
        GitHubActionAwsPrjApplication.main(new String[0]);

        assertThat(output.getOut()).isEqualTo("Hello New World!" + System.lineSeparator());
        assertThat(output.getErr()).isEmpty();
    }

    @Test
    void springRegistersTheGreetingServiceAndTheContextCanClose() {
        ConfigurableApplicationContext context = GitHubActionAwsPrjApplication.createApplicationContext();
        try (context) {
            assertThat(context.isActive()).isTrue();
            assertThat(context.getBean(HelloWorldService.class)).isNotNull();
        }
        assertThat(context.isActive()).isFalse();
    }

    @Test
    void commandLineArgumentsOverrideApplicationConfiguration() {
        try (ConfigurableApplicationContext context =
                     GitHubActionAwsPrjApplication.createApplicationContext(
                             "--spring.application.name=hello-world-test")) {
            assertThat(context.getEnvironment().getProperty("spring.application.name"))
                    .isEqualTo("hello-world-test");
        }
    }
}
