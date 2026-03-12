package com.bootcamp.bootcamp.infrastructure.input.rest.handler;

import com.bootcamp.bootcamp.domain.api.IBootcampUseCasePort;
import com.bootcamp.bootcamp.infrastructure.input.rest.dto.BootcampRequest;
import com.bootcamp.bootcamp.infrastructure.input.rest.mapper.IBootcampRequestMapper;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class BootcampHandler {

    private final IBootcampUseCasePort bootcampUseCasePort;
    private final IBootcampRequestMapper mapper;
    private final Validator validator;

    public BootcampHandler(IBootcampUseCasePort bootcampUseCasePort,
                           IBootcampRequestMapper mapper,
                           Validator validator) {
        this.bootcampUseCasePort = bootcampUseCasePort;
        this.mapper = mapper;
        this.validator = validator;
    }

    public Mono<ServerResponse> save(ServerRequest request) {
        return request.bodyToMono(BootcampRequest.class)
                .flatMap(this::validateRequest)
                .map(mapper::toDomain)
                .flatMap(bootcampUseCasePort::save)
                .map(mapper::toResponse)
                .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(response));
    }

    public Mono<ServerResponse> findAll(ServerRequest request) {
        int page = Integer.parseInt(request.queryParam("page").orElse("0"));
        int size = Integer.parseInt(request.queryParam("size").orElse("10"));
        String sortBy = request.queryParam("sortBy").orElse("name");
        boolean ascending = Boolean.parseBoolean(request.queryParam("ascending").orElse("true"));

        return bootcampUseCasePort.findAll(page, size, sortBy, ascending)
                .map(mapper::toResponse)
                .collectList()
                .flatMap(list -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(list));
    }

    public Mono<ServerResponse> deleteById(ServerRequest request) {
        Long id = Long.valueOf(request.pathVariable("id"));
        return bootcampUseCasePort.deleteById(id)
                .then(ServerResponse.noContent().build());
    }

    private Mono<BootcampRequest> validateRequest(BootcampRequest request) {
        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String message = violations.iterator().next().getMessage();
            return Mono.error(new IllegalArgumentException(message));
        }
        return Mono.just(request);
    }
}
