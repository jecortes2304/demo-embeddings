package com.cortestudios.demoembeddings;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class DemoEmbeddingsApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoEmbeddingsApplication.class, args);
    }

}
