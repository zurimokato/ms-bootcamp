package com.bootcamp.bootcamp.infrastructure.output.mysql.mapper;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.infrastructure.output.mysql.entity.BootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IBootcampEntityMapper {

    @Mapping(target = "capabilities", ignore = true)
    Bootcamp toDomain(BootcampEntity entity);

    BootcampEntity toEntity(Bootcamp bootcamp);
}
