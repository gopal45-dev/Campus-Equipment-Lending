package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
        @NotBlank(message = "deskName is required")
        String deskName,
        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email,
        String equipmentSummary,
        Set<String> supportedCategories
) {
}
