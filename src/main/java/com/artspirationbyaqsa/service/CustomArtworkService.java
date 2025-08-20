package com.artspirationbyaqsa.service;

import com.artspirationbyaqsa.model.CustomArtworkRequest;
import com.artspirationbyaqsa.repository.CustomArtworkRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Custom Artwork Request service extending BaseService (Inheritance)
 */
@Service
public class CustomArtworkService extends BaseService<CustomArtworkRequest> {

    private final CustomArtworkRequestRepository customRequestRepository;

    @Autowired
    public CustomArtworkService(CustomArtworkRequestRepository customRequestRepository) {
        super(customRequestRepository);
        this.customRequestRepository = customRequestRepository;
    }

    @Override
    public Page<CustomArtworkRequest> search(String query, Pageable pageable) {
        return customRequestRepository.searchRequests(query, null, pageable);
    }

    public Page<CustomArtworkRequest> searchRequests(String query, CustomArtworkRequest.CustomRequestStatus status, Pageable pageable) {
        return customRequestRepository.searchRequests(query, status, pageable);
    }

    public List<CustomArtworkRequest> findByStatus(CustomArtworkRequest.CustomRequestStatus status) {
        return customRequestRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public long countByStatus(CustomArtworkRequest.CustomRequestStatus status) {
        return customRequestRepository.countByStatus(status);
    }

    public CustomArtworkRequest updateStatus(Long id, CustomArtworkRequest.CustomRequestStatus status) {
        CustomArtworkRequest request = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Custom request not found"));
        request.setStatus(status);
        return save(request);
    }

    @Override
    protected void validate(CustomArtworkRequest request) {
        super.validate(request);

        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Full name is required");
        }

        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required");
        }

        if (request.getSize() == null || request.getSize().trim().isEmpty()) {
            throw new IllegalArgumentException("Size is required");
        }
    }
}