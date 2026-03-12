package com.bootcamp.bootcamp.domain.exception;

public final class DomainConstants {

    private DomainConstants() {}

    public static final int MIN_CAPABILITIES = 1;
    public static final int MAX_CAPABILITIES = 4;
    public static final String NAME_REQUIRED = "El nombre es obligatorio";
    public static final String DESCRIPTION_REQUIRED = "La descripción es obligatoria";
    public static final String LAUNCH_DATE_REQUIRED = "La fecha de lanzamiento es obligatoria";
    public static final String DURATION_REQUIRED = "La duración es obligatoria";
    public static final String CAPABILITIES_REQUIRED = "Las capacidades son obligatorias";
    public static final String MIN_CAPABILITIES_MSG = "Un bootcamp debe tener mínimo 1 capacidad asociada";
    public static final String MAX_CAPABILITIES_MSG = "Un bootcamp tiene máximo 4 capacidades";
    public static final String DUPLICATE_CAPABILITIES_MSG = "El bootcamp no puede tener capacidades repetidas";
}
