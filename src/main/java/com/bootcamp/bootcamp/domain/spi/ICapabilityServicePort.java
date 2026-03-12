package com.bootcamp.bootcamp.domain.spi;

import com.bootcamp.bootcamp.domain.model.Capability;
import reactor.core.publisher.Mono;

public interface ICapabilityServicePort {

    Mono<Capability> findById(Long id);
}
