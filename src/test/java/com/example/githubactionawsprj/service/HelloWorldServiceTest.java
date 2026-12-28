package com.example.githubactionawsprj.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class HelloWorldServiceTest {

    @Test
    void serviceReturnsAndLogsOneGreeting(CapturedOutput output) {
        String response = new HelloWorldService().sayHello();

        assertThat(response).isEqualTo("Hello World!");
        assertThat(output.getOut()).isEqualTo("Hello World!" + System.lineSeparator());
        assertThat(output.getErr()).isEmpty();
    }
}
