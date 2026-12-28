package com.example.githubactionawsprj.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class HelloWorldService {

    private static final Logger LOGGER = LoggerFactory.getLogger(HelloWorldService.class);
    private static final String MESSAGE = "Hello New World!";

    public String sayHello() {
        LOGGER.info(MESSAGE);
        return MESSAGE;
    }
}
