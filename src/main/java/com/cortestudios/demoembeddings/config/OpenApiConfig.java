package com.cortestudios.demoembeddings.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for OpenAPI documentation
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Product Semantic Search API")
                        .description("""
                    REST API for managing products with:
                    - Traditional filtering
                    - Semantic search using embeddings
                    - PostgreSQL + pgvector
                    """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Corte Studios")
                                .url("https://portfolio.cortestudios.online")
                        )
                );
    }
}

