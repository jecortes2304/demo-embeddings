package com.cortestudios.demoembeddings.service;

import com.cortestudios.demoembeddings.model.ProductFakeStoreApiModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
@Service
@Slf4j
public class FakeStoreApiClient {

    private final WebClient webClient;

    public FakeStoreApiClient(@Qualifier("FakeStoreApiWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public List<ProductFakeStoreApiModel> fetchProducts() {
        return webClient.get()
                .uri("/products")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ProductFakeStoreApiModel>>() {})
                .block();
    }
}
