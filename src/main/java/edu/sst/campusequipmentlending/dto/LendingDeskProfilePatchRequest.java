package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import java.util.Set;

public record LendingDeskProfilePatchRequest(
        String deskName,
        @Email(message = "email must be valid")
        String email,
        String equipmentSummary,
        Set<String> supportedCategories
) {
}
