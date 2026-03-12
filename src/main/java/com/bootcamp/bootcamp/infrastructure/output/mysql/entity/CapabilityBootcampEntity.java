package com.bootcamp.bootcamp.infrastructure.output.mysql.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("capacidad_bootcamp")
public class CapabilityBootcampEntity {

    @Id
    private Long id;

    @Column("id_capacidad")
    private Long capabilityId;

    @Column("id_bootcamp")
    private Long bootcampId;

    public CapabilityBootcampEntity() {}

    public CapabilityBootcampEntity(Long capabilityId, Long bootcampId) {
        this.capabilityId = capabilityId;
        this.bootcampId = bootcampId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCapabilityId() { return capabilityId; }
    public void setCapabilityId(Long capabilityId) { this.capabilityId = capabilityId; }
    public Long getBootcampId() { return bootcampId; }
    public void setBootcampId(Long bootcampId) { this.bootcampId = bootcampId; }
}
