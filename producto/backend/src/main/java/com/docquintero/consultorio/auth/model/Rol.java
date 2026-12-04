package com.docquintero.consultorio.auth.model;

public enum Rol {
    ADMINISTRADOR,
    ODONTOLOGO,
    AUXILIAR,
    RECEPCIONISTA,
    ADMIN,
    ASISTENTE;

    public static final java.util.Set<Rol> ASIGNABLES = java.util.EnumSet.of(ADMINISTRADOR, ODONTOLOGO, AUXILIAR);

    public static Rol validarUnico(java.util.Collection<Rol> roles) {
        if (roles == null || roles.size() != 1) {
            throw new IllegalArgumentException("Debe asignar un único rol: Administrador, Odontólogo o Auxiliar.");
        }
        Rol rol = roles.iterator().next();
        if (rol == RECEPCIONISTA || rol == ASISTENTE) rol = AUXILIAR;
        if (rol == ADMIN) rol = ADMINISTRADOR;
        if (!ASIGNABLES.contains(rol)) {
            throw new IllegalArgumentException("Rol no permitido.");
        }
        return rol;
    }
}
