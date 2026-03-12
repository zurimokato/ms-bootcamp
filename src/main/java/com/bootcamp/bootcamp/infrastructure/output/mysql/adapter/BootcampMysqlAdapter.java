package com.bootcamp.bootcamp.infrastructure.output.mysql.adapter;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.domain.spi.IBootcampPersistencePort;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.CapabilityBootcampEntity;
import com.bootcamp.bootcamp.infrastructure.output.mysql.mapper.IBootcampEntityMapper;
import com.bootcamp.bootcamp.infrastructure.output.mysql.repository.IBootcampRepository;
import com.bootcamp.bootcamp.infrastructure.output.mysql.repository.ICapabilityBootcampRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class BootcampMysqlAdapter implements IBootcampPersistencePort {

    private final IBootcampRepository bootcampRepository;
    private final ICapabilityBootcampRepository capBootcampRepository;
    private final IBootcampEntityMapper mapper;
    private final ICapabilityServicePort capabilityServicePort;

    public BootcampMysqlAdapter(IBootcampRepository bootcampRepository,
                                ICapabilityBootcampRepository capBootcampRepository,
                                IBootcampEntityMapper mapper,
                                ICapabilityServicePort capabilityServicePort) {
        this.bootcampRepository = bootcampRepository;
        this.capBootcampRepository = capBootcampRepository;
        this.mapper = mapper;
        this.capabilityServicePort = capabilityServicePort;
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return bootcampRepository.save(mapper.toEntity(bootcamp))
                .map(mapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return bootcampRepository.existsByName(name);
    }

    @Override
    public Flux<Bootcamp> findAll(int page, int size, String sortBy, boolean ascending) {
        int offset = page * size;

        Flux<com.bootcamp.bootcamp.infrastructure.output.mysql.entity.BootcampEntity> entities;

        if ("capabilityCount".equalsIgnoreCase(sortBy)) {
            entities = ascending
                    ? bootcampRepository.findAllByCapCountAsc(size, offset)
                    : bootcampRepository.findAllByCapCountDesc(size, offset);
        } else {
            entities = ascending
                    ? bootcampRepository.findAllByNameAsc(size, offset)
                    : bootcampRepository.findAllByNameDesc(size, offset);
        }

        return entities.map(mapper::toDomain)
                .flatMap(this::enrichWithCapabilities);
    }

    @Override
    public Mono<Bootcamp> findById(Long id) {
        return bootcampRepository.findById(id)
                .map(mapper::toDomain)
                .flatMap(this::enrichWithCapabilities);
    }

    @Override
    public Mono<Void> saveBootcampCapabilities(Long bootcampId, List<Long> capabilityIds) {
        return Flux.fromIterable(capabilityIds)
                .map(capId -> new CapabilityBootcampEntity(capId, bootcampId))
                .flatMap(capBootcampRepository::save)
                .then();
    }

    @Override
    @Transactional
    public Mono<Void> deleteById(Long id) {
        return capBootcampRepository.deleteByBootcampId(id)
                .then(bootcampRepository.deleteById(id));
    }

    @Override
    public Flux<Long> findCapabilityIdsOnlyReferencedByBootcamp(Long bootcampId) {
        return capBootcampRepository.findByBootcampId(bootcampId)
                .map(CapabilityBootcampEntity::getCapabilityId)
                .filterWhen(capId -> capBootcampRepository
                        .existsByCapabilityIdAndBootcampIdNot(capId, bootcampId)
                        .map(referenced -> !referenced));
    }

    @Override
    public Flux<Long> findTechnologyIdsByCapabilityIds(List<Long> capabilityIds) {
        // In a real scenario this would query capacidad_tecnologias,
        // but that table lives in ms-capacidad's DB. This would require
        // a WebClient call to ms-capacidad. Returning empty for now.
        return Flux.empty();
    }

    @Override
    public Mono<Boolean> isTechnologyReferencedByOtherCapabilities(Long technologyId, List<Long> excludeCapabilityIds) {
        return Mono.just(false);
    }

    @Override
    public Mono<Boolean> isCapabilityReferencedByOtherBootcamps(Long capabilityId, Long excludeBootcampId) {
        return capBootcampRepository.existsByCapabilityIdAndBootcampIdNot(capabilityId, excludeBootcampId);
    }

    private Mono<Bootcamp> enrichWithCapabilities(Bootcamp bootcamp) {
        return capBootcampRepository.findByBootcampId(bootcamp.getId())
                .flatMap(cb -> capabilityServicePort.findById(cb.getCapabilityId()))
                .collectList()
                .map(caps -> {
                    bootcamp.setCapabilities(caps);
                    return bootcamp;
                });
    }
}
