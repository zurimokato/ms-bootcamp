package com.bootcamp.bootcamp.domain.usecase;

import com.bootcamp.bootcamp.domain.exception.BootcampAlreadyExistsException;
import com.bootcamp.bootcamp.domain.exception.BootcampNotFoundException;
import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.domain.model.Capability;
import com.bootcamp.bootcamp.domain.model.Technology;
import com.bootcamp.bootcamp.domain.spi.IBootcampPersistencePort;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BootcampUseCaseTest {

    @Mock
    private IBootcampPersistencePort persistencePort;

    @Mock
    private ICapabilityServicePort capabilityServicePort;

    @InjectMocks
    private BootcampUseCase useCase;

    private Bootcamp validBootcamp;

    @BeforeEach
    void setUp() {
        List<Capability> caps = Arrays.asList(
                new Capability(1L, "Backend", List.of(new Technology(1L, "Java"))),
                new Capability(2L, "Frontend", List.of(new Technology(2L, "Angular")))
        );
        validBootcamp = new Bootcamp(null, "Bootcamp Fullstack", "Bootcamp completo",
                LocalDate.of(2025, 6, 1), 12, caps);
    }

    @Nested
    @DisplayName("save() - HU-4")
    class SaveTests {

        @Test
        @DisplayName("Debe guardar bootcamp cuando datos son válidos")
        void save_WhenValid_ShouldSave() {
            Bootcamp saved = new Bootcamp(1L, "Bootcamp Fullstack", "Bootcamp completo",
                    LocalDate.of(2025, 6, 1), 12, null);

            when(persistencePort.existsByName(anyString())).thenReturn(Mono.just(false));
            when(capabilityServicePort.findById(anyLong())).thenAnswer(inv -> {
                Long id = inv.getArgument(0);
                return Mono.just(new Capability(id, "Cap" + id, List.of()));
            });
            when(persistencePort.save(any())).thenReturn(Mono.just(saved));
            when(persistencePort.saveBootcampCapabilities(anyLong(), anyList())).thenReturn(Mono.empty());

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectNextMatches(b -> b.getId().equals(1L))
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe lanzar error cuando nombre ya existe")
        void save_WhenNameExists_ShouldThrow() {
            when(persistencePort.existsByName(anyString())).thenReturn(Mono.just(true));

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectError(BootcampAlreadyExistsException.class)
                    .verify();

            verify(persistencePort, never()).save(any());
        }

        @Test
        @DisplayName("Debe lanzar error cuando nombre es nulo")
        void save_WhenNameNull_ShouldThrow() {
            validBootcamp.setName(null);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("nombre es obligatorio"))
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando descripción es nula")
        void save_WhenDescriptionNull_ShouldThrow() {
            validBootcamp.setDescription(null);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectError(IllegalArgumentException.class)
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando fecha lanzamiento es nula")
        void save_WhenLaunchDateNull_ShouldThrow() {
            validBootcamp.setLaunchDate(null);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("fecha"))
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando duración es nula")
        void save_WhenDurationNull_ShouldThrow() {
            validBootcamp.setDurationWeeks(null);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("duración"))
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando no hay capacidades")
        void save_WhenNoCapabilities_ShouldThrow() {
            validBootcamp.setCapabilities(null);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("capacidades son obligatorias"))
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando hay más de 4 capacidades")
        void save_WhenMoreThan4Capabilities_ShouldThrow() {
            List<Capability> tooMany = LongStream.rangeClosed(1, 5)
                    .mapToObj(i -> new Capability(i, "Cap" + i, List.of()))
                    .collect(Collectors.toList());
            validBootcamp.setCapabilities(tooMany);

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("máximo 4"))
                    .verify();
        }

        @Test
        @DisplayName("Debe lanzar error cuando hay capacidades duplicadas")
        void save_WhenDuplicateCapabilities_ShouldThrow() {
            validBootcamp.setCapabilities(Arrays.asList(
                    new Capability(1L, "Backend", List.of()),
                    new Capability(1L, "Backend", List.of())
            ));

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectErrorMatches(e -> e instanceof IllegalArgumentException
                            && e.getMessage().contains("repetidas"))
                    .verify();
        }

        @Test
        @DisplayName("Debe guardar con exactamente 1 capacidad (boundary min)")
        void save_WithExactly1Capability_ShouldSave() {
            validBootcamp.setCapabilities(List.of(new Capability(1L, "Backend", List.of())));
            Bootcamp saved = new Bootcamp(1L, validBootcamp.getName(), validBootcamp.getDescription(),
                    validBootcamp.getLaunchDate(), validBootcamp.getDurationWeeks(), null);

            when(persistencePort.existsByName(anyString())).thenReturn(Mono.just(false));
            when(capabilityServicePort.findById(1L)).thenReturn(Mono.just(new Capability(1L, "Backend", List.of())));
            when(persistencePort.save(any())).thenReturn(Mono.just(saved));
            when(persistencePort.saveBootcampCapabilities(anyLong(), anyList())).thenReturn(Mono.empty());

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectNextCount(1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe guardar con exactamente 4 capacidades (boundary max)")
        void save_WithExactly4Capabilities_ShouldSave() {
            List<Capability> caps4 = LongStream.rangeClosed(1, 4)
                    .mapToObj(i -> new Capability(i, "Cap" + i, List.of()))
                    .collect(Collectors.toList());
            validBootcamp.setCapabilities(caps4);
            Bootcamp saved = new Bootcamp(1L, validBootcamp.getName(), validBootcamp.getDescription(),
                    validBootcamp.getLaunchDate(), validBootcamp.getDurationWeeks(), null);

            when(persistencePort.existsByName(anyString())).thenReturn(Mono.just(false));
            when(capabilityServicePort.findById(anyLong())).thenAnswer(inv ->
                    Mono.just(new Capability(inv.getArgument(0), "C", List.of())));
            when(persistencePort.save(any())).thenReturn(Mono.just(saved));
            when(persistencePort.saveBootcampCapabilities(anyLong(), anyList())).thenReturn(Mono.empty());

            StepVerifier.create(useCase.save(validBootcamp))
                    .expectNextCount(1)
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("findAll() - HU-5")
    class FindAllTests {

        @Test
        @DisplayName("Debe retornar bootcamps ordenados por nombre")
        void findAll_ByName_ShouldReturn() {
            Bootcamp b1 = new Bootcamp(1L, "Alpha", "Desc", LocalDate.now(), 8, List.of());

            when(persistencePort.findAll(0, 10, "name", true)).thenReturn(Flux.just(b1));

            StepVerifier.create(useCase.findAll(0, 10, "name", true))
                    .expectNext(b1)
                    .verifyComplete();
        }

        @Test
        @DisplayName("Debe retornar vacío cuando no hay bootcamps")
        void findAll_Empty_ShouldReturnEmpty() {
            when(persistencePort.findAll(0, 10, "name", true)).thenReturn(Flux.empty());

            StepVerifier.create(useCase.findAll(0, 10, "name", true))
                    .verifyComplete();
        }
    }

    @Nested
    @DisplayName("deleteById() - HU-6")
    class DeleteTests {

        @Test
        @DisplayName("Debe eliminar bootcamp cuando existe")
        void delete_WhenExists_ShouldDelete() {
            Bootcamp existing = new Bootcamp(1L, "Boot", "Desc", LocalDate.now(), 8, List.of());

            when(persistencePort.findById(1L)).thenReturn(Mono.just(existing));
            when(persistencePort.deleteById(1L)).thenReturn(Mono.empty());

            StepVerifier.create(useCase.deleteById(1L))
                    .verifyComplete();

            verify(persistencePort).deleteById(1L);
        }

        @Test
        @DisplayName("Debe lanzar error cuando el bootcamp no existe")
        void delete_WhenNotExists_ShouldThrow() {
            when(persistencePort.findById(99L)).thenReturn(Mono.empty());

            StepVerifier.create(useCase.deleteById(99L))
                    .expectError(BootcampNotFoundException.class)
                    .verify();

            verify(persistencePort, never()).deleteById(anyLong());
        }
    }
}
