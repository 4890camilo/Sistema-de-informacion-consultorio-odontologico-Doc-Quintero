package com.docquintero.consultorio.config;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

public final class Reloj {

    public static final ZoneId ZONA = ZoneId.of(
            System.getenv().getOrDefault("APP_ZONA_HORARIA", "America/Bogota"));

    private Reloj() {}

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }
}
