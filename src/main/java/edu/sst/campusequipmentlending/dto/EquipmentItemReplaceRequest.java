package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Set;

public record EquipmentItemReplaceRequest(
        @NotBlank(message = "assetName is required")
        String assetName,
        String description,
        Set<String> equipmentCategories,
        @NotNull(message = "ownerId is required")
        Long ownerId
) {
}
