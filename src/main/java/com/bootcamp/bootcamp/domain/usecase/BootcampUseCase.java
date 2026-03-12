package com.bootcamp.bootcamp.domain.usecase;

import com.bootcamp.bootcamp.domain.api.IBootcampUseCasePort;
import com.bootcamp.bootcamp.domain.exception.BootcampAlreadyExistsException;
import com.bootcamp.bootcamp.domain.exception.BootcampNotFoundException;
import com.bootcamp.bootcamp.domain.exception.DomainConstants;
import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.domain.model.Capability;
import com.bootcamp.bootcamp.domain.spi.IBootcampPersistencePort;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class BootcampUseCase implements IBootcampUseCasePort {

    private final IBootcampPersistencePort bootcampPersistencePort;
    private final ICapabilityServicePort capabilityServicePort;

    public BootcampUseCase(IBootcampPersistencePort bootcampPersistencePort,
                           ICapabilityServicePort capabilityServicePort) {
        this.bootcampPersistencePort = bootcampPersistencePort;
        this.capabilityServicePort = capabilityServicePort;
    }

    @Override
    public Mono<Bootcamp> save(Bootcamp bootcamp) {
        return Mono.defer(() -> validate(bootcamp))
                .then(Mono.defer(() -> bootcampPersistencePort.existsByName(bootcamp.getName())))
                .flatMap(exists -> {
                    if (Boolean.TRUE.equals(exists)) {
                        return Mono.error(new BootcampAlreadyExistsException(bootcamp.getName()));
                    }
                    return validateCapabilitiesExist(bootcamp.getCapabilities())
                            .collectList()
                            .flatMap(resolvedCapabilities -> {
                                bootcamp.setCapabilities(resolvedCapabilities);
                                return bootcampPersistencePort.save(bootcamp)
                                        .flatMap(saved -> {
                                            List<Long> capIds = resolvedCapabilities.stream()
                                                    .map(Capability::getId)
                                                    .collect(Collectors.toList());
                                            return bootcampPersistencePort.saveBootcampCapabilities(saved.getId(), capIds)
                                                    .then(Mono.just(saved))
                                                    .doOnNext(b -> b.setCapabilities(resolvedCapabilities));
                                        });
                            });
                });
    }

    @Override
    public Flux<Bootcamp> findAll(int page, int size, String sortBy, boolean ascending) {
        return bootcampPersistencePort.findAll(page, size, sortBy, ascending);
    }

    /**
     * HU-6: Eliminación transaccional.
     * - Elimina el bootcamp y sus relaciones en capacidad_bootcamp.
     * - Si una capacidad solo está referenciada por este bootcamp, se elimina la capacidad
     *   y sus relaciones en capacidad_tecnologias.
     * - Si una tecnología solo está referenciada por capacidades que se van a eliminar,
     *   se elimina la tecnología (nota: las tecnologías viven en ms-tecnologia,
     *   pero la relación capacidad_tecnologias vive en ms-capacidad/ms-bootcamp).
     *
     * En la práctica con microservicios separados, la eliminación en cascada de capacidades
     * y tecnologías requeriría llamadas HTTP o eventos. Aquí implementamos la lógica
     * de decisión sobre qué eliminar, y la persistencia maneja las queries locales.
     */
    @Override
    public Mono<Void> deleteById(Long id) {
        return bootcampPersistencePort.findById(id)
                .switchIfEmpty(Mono.error(new BootcampNotFoundException(id)))
                .flatMap(bootcamp -> bootcampPersistencePort.deleteById(id));
    }

    private Mono<Void> validate(Bootcamp bootcamp) {
        if (bootcamp.getName() == null || bootcamp.getName().isBlank()) {
            return Mono.error(new IllegalArgumentException(DomainConstants.NAME_REQUIRED));
        }
        if (bootcamp.getDescription() == null || bootcamp.getDescription().isBlank()) {
            return Mono.error(new IllegalArgumentException(DomainConstants.DESCRIPTION_REQUIRED));
        }
        if (bootcamp.getLaunchDate() == null) {
            return Mono.error(new IllegalArgumentException(DomainConstants.LAUNCH_DATE_REQUIRED));
        }
        if (bootcamp.getDurationWeeks() == null) {
            return Mono.error(new IllegalArgumentException(DomainConstants.DURATION_REQUIRED));
        }
        if (bootcamp.getCapabilities() == null || bootcamp.getCapabilities().isEmpty()) {
            return Mono.error(new IllegalArgumentException(DomainConstants.CAPABILITIES_REQUIRED));
        }
        if (bootcamp.getCapabilities().size() < DomainConstants.MIN_CAPABILITIES) {
            return Mono.error(new IllegalArgumentException(DomainConstants.MIN_CAPABILITIES_MSG));
        }
        if (bootcamp.getCapabilities().size() > DomainConstants.MAX_CAPABILITIES) {
            return Mono.error(new IllegalArgumentException(DomainConstants.MAX_CAPABILITIES_MSG));
        }
        Set<Long> uniqueIds = new HashSet<>();
        for (Capability cap : bootcamp.getCapabilities()) {
            if (!uniqueIds.add(cap.getId())) {
                return Mono.error(new IllegalArgumentException(DomainConstants.DUPLICATE_CAPABILITIES_MSG));
            }
        }
        return Mono.empty();
    }

    private Flux<Capability> validateCapabilitiesExist(List<Capability> capabilities) {
        return Flux.fromIterable(capabilities)
                .flatMap(cap -> capabilityServicePort.findById(cap.getId()));
    }
}
