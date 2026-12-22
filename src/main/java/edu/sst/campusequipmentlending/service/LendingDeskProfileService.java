package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class LendingDeskProfileService {

    private final LendingDeskProfileRepository repository;

    public LendingDeskProfileService(LendingDeskProfileRepository repository) {
        this.repository = repository;
    }

    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        String normalizedEmail = request.email().trim();
        repository.findByEmailIgnoreCase(normalizedEmail).ifPresent(existing -> {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        });

        LendingDeskProfile profile = new LendingDeskProfile();
        profile.setDeskName(request.deskName().trim());
        profile.setEmail(normalizedEmail);
        profile.setEquipmentSummary(request.equipmentSummary());
        profile.setSupportedCategories(sanitizeCategories(request.supportedCategories()));

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = getProfileOrThrow(id);
        String normalizedEmail = request.email().trim();

        repository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
                });

        profile.setDeskName(request.deskName().trim());
        profile.setEmail(normalizedEmail);
        profile.setEquipmentSummary(request.equipmentSummary());
        profile.setSupportedCategories(sanitizeCategories(request.supportedCategories()));

        return toResponse(repository.save(profile));
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = getProfileOrThrow(id);

        if (request.deskName() != null) {
            if (request.deskName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "deskName must not be blank");
            }
            profile.setDeskName(request.deskName().trim());
        }

        if (request.email() != null) {
            if (request.email().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email must not be blank");
            }
            String normalizedEmail = request.email().trim();
            repository.findByEmailIgnoreCase(normalizedEmail)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
                    });
            profile.setEmail(normalizedEmail);
        }

        if (request.equipmentSummary() != null) {
            profile.setEquipmentSummary(request.equipmentSummary());
        }

        if (request.supportedCategories() != null) {
            profile.setSupportedCategories(sanitizeCategories(request.supportedCategories()));
        }

        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            return List.of();
        }
        return repository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private LendingDeskProfile getProfileOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "LendingDeskProfile not found: " + id));
    }

    private Set<String> sanitizeCategories(Set<String> categories) {
        if (categories == null) {
            return new LinkedHashSet<>();
        }
        Set<String> sanitized = new LinkedHashSet<>();
        for (String category : categories) {
            if (category != null && !category.isBlank()) {
                sanitized.add(category.trim());
            }
        }
        return sanitized;
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(
                profile.getId(),
                profile.getDeskName(),
                profile.getEmail(),
                profile.getEquipmentSummary(),
                Set.copyOf(profile.getSupportedCategories())
        );
    }
}
