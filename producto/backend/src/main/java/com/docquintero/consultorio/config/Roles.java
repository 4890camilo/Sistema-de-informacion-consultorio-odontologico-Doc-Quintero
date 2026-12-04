package com.docquintero.consultorio.config;

public final class Roles {

    private Roles() {}

    public static final String[] ADMIN = {"ADMINISTRADOR", "ADMIN"};

    public static final String[] CLINICO = {"ODONTOLOGO", "ADMINISTRADOR", "ADMIN"};

    public static final String[] AGENDA = {"AUXILIAR", "RECEPCIONISTA", "ASISTENTE", "ADMINISTRADOR", "ADMIN"};

    public static final String[] TODOS = {"ADMINISTRADOR", "ADMIN", "ODONTOLOGO", "AUXILIAR", "RECEPCIONISTA", "ASISTENTE"};
}
