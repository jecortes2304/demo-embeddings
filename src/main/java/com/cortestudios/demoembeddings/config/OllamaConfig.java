package com.cortestudios.demoembeddings.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;


@Getter
@Setter
@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "ollama-config")
public class OllamaConfig {

    @NotBlank
    private String baseUrl;
    @NotBlank
    private String model;
    @NotBlank
    private String apiKey;
    @NotBlank
    private String embeddingsEndpoint;
}
