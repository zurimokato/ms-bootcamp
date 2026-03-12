package com.bootcamp.bootcamp.infrastructure.output.mysql.repository;

import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IBootcampRepository extends ReactiveCrudRepository<BootcampEntity, Long> {

    Mono<Boolean> existsByName(String name);

    @Query("SELECT * FROM bootcamp ORDER BY nombre ASC LIMIT :limit OFFSET :offset")
    Flux<BootcampEntity> findAllByNameAsc(int limit, int offset);

    @Query("SELECT * FROM bootcamp ORDER BY nombre DESC LIMIT :limit OFFSET :offset")
    Flux<BootcampEntity> findAllByNameDesc(int limit, int offset);

    @Query("""
            SELECT b.* FROM bootcamp b
            LEFT JOIN capacidad_bootcamp cb ON b.id = cb.id_bootcamp
            GROUP BY b.id, b.nombre, b.descripcion, b.fecha_lanzamiento, b.duracion_semanas
            ORDER BY COUNT(cb.id_capacidad) ASC
            LIMIT :limit OFFSET :offset
            """)
    Flux<BootcampEntity> findAllByCapCountAsc(int limit, int offset);

    @Query("""
            SELECT b.* FROM bootcamp b
            LEFT JOIN capacidad_bootcamp cb ON b.id = cb.id_bootcamp
            GROUP BY b.id, b.nombre, b.descripcion, b.fecha_lanzamiento, b.duracion_semanas
            ORDER BY COUNT(cb.id_capacidad) DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<BootcampEntity> findAllByCapCountDesc(int limit, int offset);
}
