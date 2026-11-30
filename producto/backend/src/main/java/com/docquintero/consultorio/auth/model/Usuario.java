package com.docquintero.consultorio.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

@Document(collection = "users")
@TypeAlias("com.docquintero.consultorio.model.User")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    private String id;

    @Field("full_name")
    private String nombre;

    @Indexed(unique = true)
    private String email;

    @JsonIgnore
    @Field("password_hash")
    private String password;

    @Field("role")
    private Rol rol;

    @Field("is_active")
    @Builder.Default
    private boolean active = true;

    @Field("professional")
    private Professional professional;

    @Field("last_login_at")
    private LocalDateTime lastLoginAt;

    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Professional {
        @Field("license_number")
        private String licenseNumber;
        private String specialty;
        @Field("working_hours")
        @Builder.Default
        private List<WorkingHour> workingHours = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkingHour {

        private int weekday;

        @Field("start_time")
        private String startTime;

        @Field("end_time")
        private String endTime;

        @Field("slot_minutes")
        private int slotMinutes;
    }

    public Set<Rol> getRoles() {
        return rol == null ? Set.of() : Set.of(rol);
    }

    public void setRoles(Collection<Rol> roles) {
        this.rol = rolPrincipal(roles);
    }

    public static Rol rolPrincipal(Collection<Rol> roles) {
        if (roles == null || roles.isEmpty()) {
            return null;
        }
        if (roles.contains(Rol.ADMINISTRADOR) || roles.contains(Rol.ADMIN)) {
            return Rol.ADMINISTRADOR;
        }
        if (roles.contains(Rol.ODONTOLOGO)) {
            return Rol.ODONTOLOGO;
        }
        return Rol.AUXILIAR;
    }

    public static class UsuarioBuilder {
        public UsuarioBuilder roles(Collection<Rol> roles) {
            this.rol = rolPrincipal(roles);
            return this;
        }
    }
}
