package com.bootcamp.bootcamp.infrastructure.input.rest.mapper;

import com.bootcamp.bootcamp.domain.model.Bootcamp;
import com.bootcamp.bootcamp.domain.model.Capability;
import com.bootcamp.bootcamp.domain.model.Technology;
import com.bootcamp.bootcamp.infrastructure.input.rest.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface IBootcampRequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "capabilities", source = "capabilityIds", qualifiedByName = "idsToCapabilities")
    Bootcamp toDomain(BootcampRequest request);

    @Mapping(target = "capabilities", source = "capabilities", qualifiedByName = "capToSimple")
    BootcampResponse toResponse(Bootcamp bootcamp);

    @Named("idsToCapabilities")
    default List<Capability> idsToCapabilities(List<Long> ids) {
        if (ids == null) return List.of();
        return ids.stream()
                .map(id -> new Capability(id, null, null))
                .collect(Collectors.toList());
    }

    @Named("capToSimple")
    default List<CapabilitySimpleResponse> capToSimple(List<Capability> capabilities) {
        if (capabilities == null) return List.of();
        return capabilities.stream()
                .map(cap -> new CapabilitySimpleResponse(
                        cap.getId(),
                        cap.getName(),
                        cap.getTechnologies() == null ? List.of() :
                                cap.getTechnologies().stream()
                                        .map(t -> new TechnologySimpleResponse(t.getId(), t.getName()))
                                        .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }
}
