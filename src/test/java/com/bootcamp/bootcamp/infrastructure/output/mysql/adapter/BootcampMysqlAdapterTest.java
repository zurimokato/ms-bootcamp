package com.bootcamp.bootcamp.infrastructure.output.mysql.adapter;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.domain.model.Capability;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.CapabilityBootcampEntity;
import com.bootcamp.bootcamp.infrastructure.output.mysql.mapper.IBootcampEntityMapper;
import com.bootcamp.bootcamp.infrastructure.output.mysql.repository.IBootcampRepository;
import com.bootcamp.bootcamp.infrastructure.output.mysql.repository.ICapabilityBootcampRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootcampMysqlAdapterTest {

    @Mock
    private IBootcampRepository bootcampRepository;

    @Mock
    private ICapabilityBootcampRepository capBootcampRepository;

    @Mock
    private IBootcampEntityMapper mapper;

    @Mock
    private ICapabilityServicePort capabilityServicePort;

    @InjectMocks
    private BootcampMysqlAdapter adapter;

    @Test
    @DisplayName("save - debe persistir y retornar")
    void save_ShouldPersist() {
        Bootcamp domain = new Bootcamp(null, "Boot", "Desc", LocalDate.now(), 8, null);
        BootcampEntity entity = new BootcampEntity(null, "Boot", "Desc", LocalDate.now(), 8);
        BootcampEntity saved = new BootcampEntity(1L, "Boot", "Desc", LocalDate.now(), 8);
        Bootcamp result = new Bootcamp(1L, "Boot", "Desc", LocalDate.now(), 8, null);

        when(mapper.toEntity(domain)).thenReturn(entity);
        when(bootcampRepository.save(entity)).thenReturn(Mono.just(saved));
        when(mapper.toDomain(saved)).thenReturn(result);

        StepVerifier.create(adapter.save(domain))
                .expectNextMatches(b -> b.getId().equals(1L))
                .verifyComplete();
    }

    @Test
    @DisplayName("deleteById - debe eliminar relaciones y bootcamp (transaccional)")
    void deleteById_ShouldDeleteRelationsAndBootcamp() {
        when(capBootcampRepository.deleteByBootcampId(1L)).thenReturn(Mono.empty());
        when(bootcampRepository.deleteById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById(1L))
                .verifyComplete();

        verify(capBootcampRepository).deleteByBootcampId(1L);
        verify(bootcampRepository).deleteById(1L);
    }

    @Test
    @DisplayName("findAll por nombre - debe enriquecer con capacidades")
    void findAll_ByName_ShouldEnrich() {
        BootcampEntity entity = new BootcampEntity(1L, "Boot", "Desc", LocalDate.now(), 8);
        Bootcamp domain = new Bootcamp(1L, "Boot", "Desc", LocalDate.now(), 8, null);
        CapabilityBootcampEntity cb = new CapabilityBootcampEntity(10L, 1L);
        cb.setId(1L);

        when(bootcampRepository.findAllByNameAsc(10, 0)).thenReturn(Flux.just(entity));
        when(mapper.toDomain(entity)).thenReturn(domain);
        when(capBootcampRepository.findByBootcampId(1L)).thenReturn(Flux.just(cb));
        when(capabilityServicePort.findById(10L)).thenReturn(Mono.just(new Capability(10L, "Backend", List.of())));

        StepVerifier.create(adapter.findAll(0, 10, "name", true))
                .expectNextMatches(b -> b.getCapabilities() != null && b.getCapabilities().size() == 1)
                .verifyComplete();
    }

    @Test
    @DisplayName("saveBootcampCapabilities - debe guardar relaciones")
    void saveBootcampCapabilities_ShouldSave() {
        when(capBootcampRepository.save(any(CapabilityBootcampEntity.class)))
                .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(adapter.saveBootcampCapabilities(1L, List.of(10L, 20L)))
                .verifyComplete();
    }

    @Test
    @DisplayName("isCapabilityReferencedByOtherBootcamps - debe delegar al repository")
    void isCapabilityReferenced_ShouldDelegate() {
        when(capBootcampRepository.existsByCapabilityIdAndBootcampIdNot(10L, 1L)).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.isCapabilityReferencedByOtherBootcamps(10L, 1L))
                .expectNext(true)
                .verifyComplete();
    }
}
