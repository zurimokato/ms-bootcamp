package com.bootcamp.bootcamp.infrastructure.input.rest.dto;

import java.util.List;

public class CapabilitySimpleResponse {

    private Long id;
    private String name;
    private List<TechnologySimpleResponse> technologies;

    public CapabilitySimpleResponse() {}

    public CapabilitySimpleResponse(Long id, String name, List<TechnologySimpleResponse> technologies) {
        this.id = id;
        this.name = name;
        this.technologies = technologies;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<TechnologySimpleResponse> getTechnologies() { return technologies; }
    public void setTechnologies(List<TechnologySimpleResponse> technologies) { this.technologies = technologies; }
}
