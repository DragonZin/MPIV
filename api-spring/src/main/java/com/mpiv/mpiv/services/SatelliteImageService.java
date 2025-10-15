package com.mpiv.mpiv.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureSummaryDTO;
import com.mpiv.mpiv.dtos.SatelliteImageRequestDTO;
import com.mpiv.mpiv.dtos.SatelliteImageResponseDTO;
import com.mpiv.mpiv.dtos.VegetationIndexNestedRequestDTO;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.repositories.PastureRepository;
import com.mpiv.mpiv.repositories.SatelliteImageRepository;

@Service
@Transactional
public class SatelliteImageService {

    private final SatelliteImageRepository satelliteImageRepository;
    private final PastureRepository pastureRepository;

    public SatelliteImageService(
        SatelliteImageRepository satelliteImageRepository,
        PastureRepository pastureRepository
    ) {
        this.satelliteImageRepository = satelliteImageRepository;
        this.pastureRepository = pastureRepository;
    }

    public PageResponse<SatelliteImageResponseDTO> findAll(Pageable pageable) {
        Page<SatelliteImage> page = satelliteImageRepository.findAll(pageable);

        List<SatelliteImageResponseDTO> content = page.getContent().stream()
            .map(this::toDto)
            .collect(Collectors.toList());

        return new PageResponse<>(
            content,
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages(),
            page.isFirst(),
            page.isLast()
        );
    }

    public SatelliteImageResponseDTO findById(Long id) {
        return satelliteImageRepository.findById(id)
            .map(this::toDto)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));
    }

    public SatelliteImageResponseDTO save(SatelliteImageRequestDTO request) {
        SatelliteImage satelliteImage = new SatelliteImage();
        applyRequestToEntity(satelliteImage, request);

        SatelliteImage saved = satelliteImageRepository.save(satelliteImage);
        return toDto(saved);
    }

    public SatelliteImageResponseDTO update(Long id, SatelliteImageRequestDTO request) {
        SatelliteImage existing = satelliteImageRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));

        applyRequestToEntity(existing, request);

        SatelliteImage saved = satelliteImageRepository.save(existing);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!satelliteImageRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found");
        }
        satelliteImageRepository.deleteById(id);
    }

    private void applyRequestToEntity(SatelliteImage image, SatelliteImageRequestDTO request) {
        image.setSatellite(request.getSatellite());
        image.setCaptureDate(request.getCaptureDate());
        image.setResolution(request.getResolution());
        image.setFileUrl(request.getFileUrl());
        image.setLatitude(request.getLatitude());
        image.setLongitude(request.getLongitude());

        configureIndices(image, request.getVegetationIndices());
    }

    private void configureIndices(SatelliteImage image, List<VegetationIndexNestedRequestDTO> indices) {
        if (indices == null || indices.isEmpty()) {
            if (image.getIndices() != null) {
                image.getIndices().clear();
            }
            return;
        }

        List<VegetationIndex> prepared = indices.stream()
            .map(index -> prepareIndex(image, index))
            .collect(Collectors.toList());

        if (image.getIndices() == null) {
            image.setIndices(new ArrayList<>());
        } else {
            image.getIndices().clear();
        }

        image.getIndices().addAll(prepared);
    }

    private VegetationIndex prepareIndex(SatelliteImage image, VegetationIndexNestedRequestDTO index) {
        if (index == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vegetation index data is required");
        }

        Pasture pasture = resolvePasture(index.getPastureId());

        VegetationIndex entity = new VegetationIndex();
        entity.setIndexType(index.getIndexType());
        entity.setValue(index.getValue());
        entity.setCollectionDate(index.getCollectionDate());
        entity.setPasture(pasture);
        entity.setSatelliteImage(image);
        return entity;
    }

    private Pasture resolvePasture(Long pastureId) {
        if (pastureId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pasture reference is required");
        }
        return pastureRepository.findById(pastureId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasture not found"));
    }

    private SatelliteImageResponseDTO toDto(SatelliteImage image) {
        SatelliteImageResponseDTO dto = new SatelliteImageResponseDTO();
        dto.setId(image.getId());
        dto.setCreatedAt(image.getCreatedAt());
        dto.setUpdatedAt(image.getUpdatedAt());
        dto.setSatellite(image.getSatellite());
        dto.setCaptureDate(image.getCaptureDate());
        dto.setImageUrl(image.getFileUrl());

        Pasture pasture = null;
        if (image.getIndices() != null) {
            pasture = image.getIndices().stream()
                .map(VegetationIndex::getPasture)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
        }

        if (pasture != null) {
            dto.setPasture(toSummary(pasture));
        }

        return dto;
    }

    private PastureSummaryDTO toSummary(Pasture pasture) {
        PastureSummaryDTO dto = new PastureSummaryDTO();
        dto.setId(pasture.getId());
        dto.setName(pasture.getName());
        return dto;
    }
}