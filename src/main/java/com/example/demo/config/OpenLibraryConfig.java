package com.example.demo.config;

import com.example.demo.service.busca.CatalogoLivros;
import com.example.demo.service.busca.CatalogoLivrosCacheProxy;
import com.example.demo.service.busca.OpenLibraryCatalogo;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class OpenLibraryConfig {

    private static final String USER_AGENT = "Verso/1.0 (contato: seuemail@exemplo.com)";
    private static final Duration VALIDADE_DO_CACHE = Duration.ofMinutes(10);

    @Bean
    public RestTemplate openLibraryRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(10));

        RestTemplate restTemplate = new RestTemplate(factory);
        restTemplate.getInterceptors().add((request, body, execution) -> {
            request.getHeaders().set(HttpHeaders.USER_AGENT, USER_AGENT);
            return execution.execute(request, body);
        });
        return restTemplate;
    }

    /** O resto da aplicação recebe o proxy; o catálogo real fica escondido atrás dele. */
    @Bean
    public CatalogoLivros catalogoLivros(RestTemplate openLibraryRestTemplate) {
        return new CatalogoLivrosCacheProxy(
                new OpenLibraryCatalogo(openLibraryRestTemplate),
                VALIDADE_DO_CACHE,
                Clock.systemUTC());
    }
}
