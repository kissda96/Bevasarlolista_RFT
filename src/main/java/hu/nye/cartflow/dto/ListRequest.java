package hu.nye.cartflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ListRequest(
        @NotBlank @Size(min = 3, max = 100) String name
) {}