package com.gestion.eventos.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "DTO para la creación o actualización de un evento, incluyendo validaciones y detalles necesarios para la gestión de eventos.")
public class EventRequestDto {

    @Schema(description = "Nombre del evento", example = "Conferencia de Tecnología 2024")
    @NotBlank(message = "El nombre del evento no puede estar vacío.")
    private String name;

    @NotNull(message = "La fecha no puede ser nula.")
    private LocalDate date;

    @NotBlank(message = "La ubicación no puede estar vacía.")
    private String location;

    @NotNull(message = "La categoría es obligatoria.")
    private Long categoryId;

    private Set<Long> speakersIds;
}
