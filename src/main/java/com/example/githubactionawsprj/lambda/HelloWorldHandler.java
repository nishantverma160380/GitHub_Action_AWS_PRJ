package com.example.githubactionawsprj.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.githubactionawsprj.GitHubActionAwsPrjApplication;
import com.example.githubactionawsprj.service.HelloWorldService;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.Map;

/** Lambda invokes this handler; the Spring context is reused for warm invocations. */
public class HelloWorldHandler implements RequestHandler<Map<String, Object>, String> {

    private static final class SpringContextHolder {
        private static final ConfigurableApplicationContext CONTEXT =
                GitHubActionAwsPrjApplication.createApplicationContext();

        private SpringContextHolder() {
        }
    }

    @Override
    public String handleRequest(Map<String, Object> event, Context context) {
        return SpringContextHolder.CONTEXT.getBean(HelloWorldService.class).sayHello();
    }
}
