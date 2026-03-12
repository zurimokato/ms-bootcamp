package com.bootcamp.bootcamp.domain.spi;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface IBootcampPersistencePort {

    Mono<Bootcamp> save(Bootcamp bootcamp);

    Mono<Boolean> existsByName(String name);

    Flux<Bootcamp> findAll(int page, int size, String sortBy, boolean ascending);

    Mono<Bootcamp> findById(Long id);

    Mono<Void> saveBootcampCapabilities(Long bootcampId, List<Long> capabilityIds);

    Mono<Void> deleteById(Long id);

    Flux<Long> findCapabilityIdsOnlyReferencedByBootcamp(Long bootcampId);

    Flux<Long> findTechnologyIdsByCapabilityIds(List<Long> capabilityIds);

    Mono<Boolean> isTechnologyReferencedByOtherCapabilities(Long technologyId, List<Long> excludeCapabilityIds);

    Mono<Boolean> isCapabilityReferencedByOtherBootcamps(Long capabilityId, Long excludeBootcampId);
}
