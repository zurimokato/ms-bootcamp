package com.bootcamp.bootcamp.infrastructure.output.feign.adapter;

import com.bootcamp.bootcamp.domain.model.Capability;
import com.bootcamp.bootcamp.domain.model.Technology;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import com.bootcamp.bootcamp.infrastructure.output.feign.dto.CapabilityExternalResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CapabilityWebClientAdapter implements ICapabilityServicePort {

    private final WebClient webClient;

    public CapabilityWebClientAdapter(@Value("${external.capability-service.url}") String baseUrl,
                                      WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    public Mono<Capability> findById(Long id) {
        return webClient.get()
                .uri("/api/capabilities/{id}", id)
                .retrieve()
                .onStatus(status -> status.is4xxClientError(),
                        response -> Mono.error(new RuntimeException("Capacidad con id " + id + " no encontrada")))
                .bodyToMono(CapabilityExternalResponse.class)
                .map(this::toDomain);
    }

    private Capability toDomain(CapabilityExternalResponse ext) {
        List<Technology> technologies = ext.getTechnologies() == null ? List.of() :
                ext.getTechnologies().stream()
                        .map(t -> new Technology(t.getId(), t.getName()))
                        .collect(Collectors.toList());
        return new Capability(ext.getId(), ext.getName(), technologies);
    }
}
