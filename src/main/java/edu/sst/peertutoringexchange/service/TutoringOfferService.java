package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.TutoringOfferCreateRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferPatchRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferReplaceRequest;
import edu.sst.peertutoringexchange.dto.TutoringOfferResponse;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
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
 * Business logic for tutoring offers. Every offer must belong to an
 * existing tutor profile, which this service checks before saving.
 */
@Service
public class TutoringOfferService {

    private final TutoringOfferRepository tutoringOfferRepository;
    private final TutorProfileRepository tutorProfileRepository;

    public TutoringOfferService(TutoringOfferRepository tutoringOfferRepository,
                                TutorProfileRepository tutorProfileRepository) {
        this.tutoringOfferRepository = tutoringOfferRepository;
        this.tutorProfileRepository = tutorProfileRepository;
    }

    @Transactional
    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutorProfile owner = findOwnerOrThrow(request.getOwnerId());

        TutoringOffer offer = new TutoringOffer(
                request.getTitle().trim(),
                request.getDescription().trim(),
                normalizeTags(request.getTopicTags()),
                owner);
        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return tutoringOfferRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(findOfferOrThrow(id));
    }

    @Transactional
    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = findOfferOrThrow(id);
        TutorProfile owner = findOwnerOrThrow(request.getOwnerId());

        // PUT supplies the full editable state. The generated ID never changes.
        offer.setTitle(request.getTitle().trim());
        offer.setDescription(request.getDescription().trim());
        offer.setTopicTags(normalizeTags(request.getTopicTags()));
        offer.setOwner(owner);
        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional
    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = findOfferOrThrow(id);

        // PATCH changes only supplied fields. A null field (sent as null or
        // left out of the JSON) keeps its current value.
        if (request.getTitle() != null) {
            offer.setTitle(request.getTitle().trim());
        }
        if (request.getDescription() != null) {
            offer.setDescription(request.getDescription().trim());
        }
        if (request.getTopicTags() != null) {
            offer.setTopicTags(normalizeTags(request.getTopicTags()));
        }
        if (request.getOwnerId() != null) {
            offer.setOwner(findOwnerOrThrow(request.getOwnerId()));
        }
        return toResponse(tutoringOfferRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        }
        return tutoringOfferRepository.findDistinctByTag(tag.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        // An unknown owner is a 404, while a known owner with no offers
        // simply returns an empty list.
        findOwnerOrThrow(ownerId);
        return tutoringOfferRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private TutoringOffer findOfferOrThrow(Long id) {
        return tutoringOfferRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutoring offer not found: " + id));
    }

    private TutorProfile findOwnerOrThrow(Long ownerId) {
        return tutorProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Tutor profile not found: " + ownerId));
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

    private TutoringOfferResponse toResponse(TutoringOffer offer) {
        return new TutoringOfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                new ArrayList<>(offer.getTopicTags()),
                offer.getOwner().getId());
    }
}
