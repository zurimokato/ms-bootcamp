package com.bootcamp.bootcamp.domain.api;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IBootcampUseCasePort {

    Mono<Bootcamp> save(Bootcamp bootcamp);

    Flux<Bootcamp> findAll(int page, int size, String sortBy, boolean ascending);

    Mono<Void> deleteById(Long id);
}
