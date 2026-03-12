package com.bootcamp.bootcamp.infrastructure.output.mysql.repository;

import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.CapabilityBootcampEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ICapabilityBootcampRepository extends ReactiveCrudRepository<CapabilityBootcampEntity, Long> {

    Flux<CapabilityBootcampEntity> findByBootcampId(Long bootcampId);

    Mono<Void> deleteByBootcampId(Long bootcampId);

    @Query("SELECT COUNT(*) > 0 FROM capacidad_bootcamp WHERE id_capacidad = :capabilityId AND id_bootcamp != :excludeBootcampId")
    Mono<Boolean> existsByCapabilityIdAndBootcampIdNot(Long capabilityId, Long excludeBootcampId);
}
