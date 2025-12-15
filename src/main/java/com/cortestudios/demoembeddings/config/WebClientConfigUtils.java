package com.cortestudios.demoembeddings.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

@Slf4j
public class WebClientConfigUtils {

    public static ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            StringBuilder sb = new StringBuilder("Request: \n");
            clientRequest
                    .headers()
                    .forEach((name, values) -> values.forEach(value ->
                            sb.append(name).append(": ").append(value).append("\n")
                    ));
            log.info(sb.toString());
            return Mono.just(clientRequest);
        });
    }

    public static ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            StringBuilder sb = new StringBuilder("Response: \n");
            clientResponse
                    .headers()
                    .asHttpHeaders()
                    .forEach((name, values) -> values.forEach(value ->
                            sb.append(name).append(": ").append(value).append("\n")
                    ));
            log.info(sb.toString());
            return Mono.just(clientResponse);
        });
    }
}
