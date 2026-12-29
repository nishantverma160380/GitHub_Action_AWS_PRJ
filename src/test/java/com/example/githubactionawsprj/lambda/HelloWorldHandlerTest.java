package com.example.githubactionawsprj.lambda;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.util.Map;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(OutputCaptureExtension.class)
class HelloWorldHandlerTest {

    @ParameterizedTest(name = "Lambda accepts event #{index}")
    @MethodSource("events")
    void lambdaAcceptsEmptyNullAndPopulatedEvents(Map<String, Object> event, CapturedOutput output) {
        String response = new HelloWorldHandler().handleRequest(event, null);

        assertThat(response).isEqualTo("Hello New World!");
        assertThat(output.getOut()).isEqualTo("Hello New World!" + System.lineSeparator());
        assertThat(output.getErr()).isEmpty();
    }

    @Test
    void warmInvocationsAndNewHandlerInstancesRemainUsable(CapturedOutput output) {
        HelloWorldHandler firstHandler = new HelloWorldHandler();
        HelloWorldHandler secondHandler = new HelloWorldHandler();

        assertThat(firstHandler.handleRequest(Map.of(), null)).isEqualTo("Hello New World!");
        assertThat(firstHandler.handleRequest(null, null)).isEqualTo("Hello New World!");
        assertThat(secondHandler.handleRequest(Map.of(), null)).isEqualTo("Hello New World!");
        assertThat(output.getOut())
                .isEqualTo(("Hello New World!" + System.lineSeparator()).repeat(3));
        assertThat(output.getErr()).isEmpty();
    }

    private static Stream<Arguments> events() {
        return Stream.of(
                Arguments.of(Map.of()),
                Arguments.of((Object) null),
                Arguments.of(Map.of("message", "ignored", "request", Map.of("id", 123))));
    }
}
