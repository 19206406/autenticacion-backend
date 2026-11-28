package com.udea.tecnica.authentication_backend.dto;

import java.time.LocalDate;
import com.udea.tecnica.authentication_backend.model.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos que el frontend envía para crear o actualizar el perfil de un usuario")
public record UserProfileRequest(
        @NotNull(message = "El tipo de documento es obligatorio") @Schema(example = "CC") DocumentType documentType,

        @NotBlank(message = "El número de documento es obligatorio") @Size(max = 30, message = "El número de documento no puede superar 30 caracteres") @Schema(example = "1020304050") String documentNumber,

        @NotBlank(message = "La dirección es obligatoria") @Size(max = 255, message = "La dirección no puede superar 255 caracteres") @Schema(example = "Calle 10 # 20-30") String address,

        @NotBlank(message = "La ciudad es obligatoria") @Size(max = 100, message = "La ciudad no puede superar 100 caracteres") @Schema(example = "Medellín") String city,

        @NotBlank(message = "El teléfono es obligatorio") @Pattern(regexp = "^[0-9]{7,15}$", message = "El teléfono debe tener entre 7 y 15 dígitos") @Schema(example = "3001234567") String phone,

        @NotNull(message = "La fecha de nacimiento es obligatoria") @Past(message = "La fecha de nacimiento debe ser una fecha pasada") @Schema(example = "2000-05-15") LocalDate birthDate) {

}
