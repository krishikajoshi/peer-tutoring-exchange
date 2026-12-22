package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutorProfileCreateRequest;
import edu.sst.peertutoringexchange.dto.TutorProfilePatchRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutorProfileResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for tutor profiles. Controllers delegate to this service,
 * and only DTOs cross the API boundary; entities stay in this layer.
 */
@Service
public class TutorProfileService {

    private final TutorProfileRepository tutorProfileRepository;

    public TutorProfileService(TutorProfileRepository tutorProfileRepository) {
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.getEmail().trim();
        checkEmailIsAvailable(email, null);

        TutorProfile profile = new TutorProfile(
                request.getName().trim(),
                email,
                request.getBio().trim(),
                normalizeTags(request.getSubjectTags()));
        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return tutorProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(findProfileOrThrow(id));
    }

    @Transactional
    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = findProfileOrThrow(id);
        String email = request.getEmail().trim();
        checkEmailIsAvailable(email, id);

        // PUT supplies the full editable state. The generated ID never changes.
        profile.setName(request.getName().trim());
        profile.setEmail(email);
        profile.setBio(request.getBio().trim());
        profile.setSubjectTags(normalizeTags(request.getSubjectTags()));
        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional
    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = findProfileOrThrow(id);

        // PATCH changes only supplied fields. A null field (sent as null or
        // left out of the JSON) keeps its current value.
        if (request.getName() != null) {
            profile.setName(request.getName().trim());
        }
        if (request.getEmail() != null) {
            String email = request.getEmail().trim();
            checkEmailIsAvailable(email, id);
            profile.setEmail(email);
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio().trim());
        }
        if (request.getSubjectTags() != null) {
            profile.setSubjectTags(normalizeTags(request.getSubjectTags()));
        }
        return toResponse(tutorProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return tutorProfileRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfile findProfileOrThrow(Long id) {
        return tutorProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + id));
    }

    private void checkEmailIsAvailable(String email, Long ownProfileId) {
        tutorProfileRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(ownProfileId))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Email already in use: " + email);
                });
    }

    // Tags are stored trimmed and in lowercase, without duplicates, so that
    // searching by tag is predictable.
    private Set<String> normalizeTags(List<String> tags) {
        Set<String> normalized = new LinkedHashSet<>();
        for (String tag : tags) {
            normalized.add(tag.trim().toLowerCase(Locale.ROOT));
        }
        return normalized;
    }

    private TutorProfileResponse toResponse(TutorProfile profile) {
        return new TutorProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getBio(),
                new ArrayList<>(profile.getSubjectTags()));
    }
}
