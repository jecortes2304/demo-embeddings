package com.cortestudios.demoembeddings.config;


import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

import static com.cortestudios.demoembeddings.config.WebClientConfigUtils.logRequest;
import static com.cortestudios.demoembeddings.config.WebClientConfigUtils.logResponse;

@Configuration
@Getter
@Slf4j
public class FakeStoreApiClientConfig {

    public FakeStoreApiClientConfig() {
    }

    @Bean("FakeStoreApiWebClient")
    public WebClient webClient() {
        int maxInMemorySize = 10 * 1024 * 1024; // 10 MB
        return WebClient.builder()
                .baseUrl("https://fakestoreapi.com")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(maxInMemorySize)
                )
                .filters(exchangeFilterFunctions -> {
                    exchangeFilterFunctions.add(logRequest());
                    exchangeFilterFunctions.add(logResponse());
                })
                .build();
    }

}
