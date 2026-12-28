package com.example.githubactionawsprj;

import com.example.githubactionawsprj.service.HelloWorldService;
import org.springframework.boot.Banner;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class GitHubActionAwsPrjApplication {

    public static void main(String[] args) {
        try (ConfigurableApplicationContext context = createApplicationContext(args)) {
            context.getBean(HelloWorldService.class).sayHello();
        }
    }

    /** Start Spring without an HTTP server or a startup banner. */
    public static ConfigurableApplicationContext createApplicationContext(String... args) {
        return new SpringApplicationBuilder(GitHubActionAwsPrjApplication.class)
                .web(WebApplicationType.NONE)
                .bannerMode(Banner.Mode.OFF)
                .logStartupInfo(false)
                .run(args);
    }
}
