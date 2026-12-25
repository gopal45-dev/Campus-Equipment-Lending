package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record LendingDeskProfilePatchRequest(
        @Size(min = 2, max = 100, message = "deskName must be between 2 and 100 characters")
        String deskName,

        @Email(message = "email must be valid")
        @Size(max = 254, message = "email must be at most 254 characters")
        String email,

        @Size(min = 5, max = 1000, message = "equipmentSummary must be between 5 and 1000 characters")
        String equipmentSummary,

        @Size(max = 10, message = "supportedCategories must have at most 10 tags")
        Set<@NotBlank(message = "tag must not be blank") @Size(min = 1, max = 40, message = "tag must be between 1 and 40 characters") String> supportedCategories
) {
}
