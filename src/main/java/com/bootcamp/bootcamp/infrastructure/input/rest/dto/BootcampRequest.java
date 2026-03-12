package com.bootcamp.bootcamp.infrastructure.input.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public class BootcampRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    @NotBlank(message = "La descripción es obligatoria")
    private String description;

    @NotNull(message = "La fecha de lanzamiento es obligatoria")
    private LocalDate launchDate;

    @NotNull(message = "La duración es obligatoria")
    private Integer durationWeeks;

    @NotEmpty(message = "Las capacidades son obligatorias")
    @Size(min = 1, max = 4, message = "Debe tener entre 1 y 4 capacidades")
    private List<Long> capabilityIds;

    public BootcampRequest() {}

    public BootcampRequest(String name, String description, LocalDate launchDate,
                           Integer durationWeeks, List<Long> capabilityIds) {
        this.name = name;
        this.description = description;
        this.launchDate = launchDate;
        this.durationWeeks = durationWeeks;
        this.capabilityIds = capabilityIds;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getLaunchDate() { return launchDate; }
    public void setLaunchDate(LocalDate launchDate) { this.launchDate = launchDate; }
    public Integer getDurationWeeks() { return durationWeeks; }
    public void setDurationWeeks(Integer durationWeeks) { this.durationWeeks = durationWeeks; }
    public List<Long> getCapabilityIds() { return capabilityIds; }
    public void setCapabilityIds(List<Long> capabilityIds) { this.capabilityIds = capabilityIds; }
}
