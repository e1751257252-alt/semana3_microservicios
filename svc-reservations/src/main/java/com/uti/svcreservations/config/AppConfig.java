package com.uti.svcreservations.config;

import io.netty.channel.ChannelOption;
import io.netty.resolver.DefaultAddressResolverGroup;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.DefaultUriBuilderFactory;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

// Beans de los dos clientes HTTP que consumen svc-rooms
@Configuration
public class AppConfig {

    // Cliente sincrono y bloqueante, con timeout de conexion y lectura
    @Bean
    public RestTemplate restTemplate(@Value("${rooms.service.url}") String baseUrl,
                                     @Value("${rooms.service.timeout}") Duration timeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        RestTemplate restTemplate = new RestTemplate(factory);
        restTemplate.setUriTemplateHandler(new DefaultUriBuilderFactory(baseUrl));
        return restTemplate;
    }

    // Cliente reactivo y no bloqueante, con los mismos timeouts.
    // Usa el resolver DNS de la JVM (igual que RestTemplate) y no la cache propia de Netty,
    // para encontrar svc-rooms aunque se reinicie con otra IP
    @Bean
    public WebClient webClient(WebClient.Builder builder,
                               @Value("${rooms.service.url}") String baseUrl,
                               @Value("${rooms.service.timeout}") Duration timeout) {
        HttpClient httpClient = HttpClient.create()
                .resolver(DefaultAddressResolverGroup.INSTANCE)
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) timeout.toMillis())
                .responseTimeout(timeout);
        return builder
                .baseUrl(baseUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
