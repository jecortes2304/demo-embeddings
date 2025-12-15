package com.cortestudios.demoembeddings.service;

import com.cortestudios.demoembeddings.config.OllamaConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OllamaApiClient {

    private final OllamaConfig ollamaConfig;
    private final WebClient webClient;

    public OllamaApiClient(OllamaConfig ollamaConfig,
                           @Qualifier("OllamaWebClient") WebClient webClient) {
        this.ollamaConfig = ollamaConfig;
        this.webClient = webClient;
    }

    public Mono<List<Float>> generarEmbedding(String text) {
        Map<String, Object> request = Map.of(
                "model", ollamaConfig.getModel(),
                "input", text
        );

        return webClient.post()
                .uri(ollamaConfig.getEmbeddingsEndpoint())
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(res -> {
                    ArrayList<ArrayList<Double>> listEmbeddings = (ArrayList<ArrayList<Double>>) res.get("embeddings");
                    ArrayList<Double> list = listEmbeddings.getFirst();
                    return list.stream().map(Double::floatValue).toList();
                });
    }
}

