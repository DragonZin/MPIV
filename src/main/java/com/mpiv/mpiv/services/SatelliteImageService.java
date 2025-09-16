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
import com.mpiv.mpiv.dtos.SatelliteImageResponseDTO;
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

    public SatelliteImageResponseDTO save(SatelliteImage satelliteImage) {
        configureIndices(satelliteImage, satelliteImage.getIndices());
        SatelliteImage saved = satelliteImageRepository.save(satelliteImage);
        return toDto(saved);
    }

    public SatelliteImageResponseDTO update(Long id, SatelliteImage incoming) {
        SatelliteImage existing = satelliteImageRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));

        existing.setSatellite(incoming.getSatellite());
        existing.setCaptureDate(incoming.getCaptureDate());
        existing.setResolution(incoming.getResolution());
        existing.setFileUrl(incoming.getFileUrl());
        existing.setLatitude(incoming.getLatitude());
        existing.setLongitude(incoming.getLongitude());

        configureIndices(existing, incoming.getIndices());

        SatelliteImage saved = satelliteImageRepository.save(existing);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!satelliteImageRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found");
        }
        satelliteImageRepository.deleteById(id);
    }

    private void configureIndices(SatelliteImage image, List<VegetationIndex> indices) {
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

    private VegetationIndex prepareIndex(SatelliteImage image, VegetationIndex index) {
        if (index == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vegetation index data is required");
        }

        Pasture pasture = resolvePasture(index.getPasture());
        index.setPasture(pasture);
        index.setSatelliteImage(image);
        return index;
    }

    private Pasture resolvePasture(Pasture pasture) {
        if (pasture == null || pasture.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pasture reference is required");
        }
        return pastureRepository.findById(pasture.getId())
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