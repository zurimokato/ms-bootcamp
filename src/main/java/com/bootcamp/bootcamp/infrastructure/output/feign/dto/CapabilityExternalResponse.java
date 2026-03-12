package com.bootcamp.bootcamp.infrastructure.output.feign.dto;

import java.util.List;

public class CapabilityExternalResponse {

    private Long id;
    private String name;
    private String description;
    private List<TechnologyExternalResponse> technologies;

    public CapabilityExternalResponse() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<TechnologyExternalResponse> getTechnologies() { return technologies; }
    public void setTechnologies(List<TechnologyExternalResponse> technologies) { this.technologies = technologies; }

    public static class TechnologyExternalResponse {
        private Long id;
        private String name;

        public TechnologyExternalResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }
}
