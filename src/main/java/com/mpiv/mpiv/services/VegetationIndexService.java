package com.mpiv.mpiv.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureSummaryDTO;
import com.mpiv.mpiv.dtos.VegetationIndexResponseDTO;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.repositories.PastureRepository;
import com.mpiv.mpiv.repositories.SatelliteImageRepository;
import com.mpiv.mpiv.repositories.VegetationIndexRepository;

@Service
@Transactional
public class VegetationIndexService {

    private final VegetationIndexRepository vegetationIndexRepository;
    private final PastureRepository pastureRepository;
    private final SatelliteImageRepository satelliteImageRepository;

    public VegetationIndexService(
        VegetationIndexRepository vegetationIndexRepository,
        PastureRepository pastureRepository,
        SatelliteImageRepository satelliteImageRepository
    ) {
        this.vegetationIndexRepository = vegetationIndexRepository;
        this.pastureRepository = pastureRepository;
        this.satelliteImageRepository = satelliteImageRepository;
    }

    public PageResponse<VegetationIndexResponseDTO> findAll(Pageable pageable) {
        Page<VegetationIndex> page = vegetationIndexRepository.findAll(pageable);
        List<VegetationIndexResponseDTO> content = page.getContent().stream()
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

    public VegetationIndexResponseDTO findById(Long id) {
        return vegetationIndexRepository.findById(id)
            .map(this::toDto)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vegetation index not found"));
    }

    public VegetationIndexResponseDTO save(VegetationIndex vegetationIndex) {
        attachRelationships(vegetationIndex);
        VegetationIndex saved = vegetationIndexRepository.save(vegetationIndex);
        return toDto(saved);
    }

    public VegetationIndexResponseDTO update(Long id, VegetationIndex incoming) {
        VegetationIndex existing = vegetationIndexRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vegetation index not found"));

        existing.setIndexType(incoming.getIndexType());
        existing.setValue(incoming.getValue());
        existing.setCollectionDate(incoming.getCollectionDate());

        if (incoming.getPasture() != null) {
            existing.setPasture(resolvePasture(incoming.getPasture().getId()));
        }

        if (incoming.getSatelliteImage() != null) {
            existing.setSatelliteImage(resolveSatelliteImage(incoming.getSatelliteImage().getId()));
        }

        VegetationIndex saved = vegetationIndexRepository.save(existing);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!vegetationIndexRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vegetation index not found");
        }
        vegetationIndexRepository.deleteById(id);
    }

    private void attachRelationships(VegetationIndex vegetationIndex) {
        if (vegetationIndex.getPasture() == null || vegetationIndex.getPasture().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pasture is required");
        }
        if (vegetationIndex.getSatelliteImage() == null || vegetationIndex.getSatelliteImage().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Satellite image is required");
        }

        vegetationIndex.setPasture(resolvePasture(vegetationIndex.getPasture().getId()));
        vegetationIndex.setSatelliteImage(resolveSatelliteImage(vegetationIndex.getSatelliteImage().getId()));
    }

    private Pasture resolvePasture(Long pastureId) {
        if (pastureId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pasture id is required");
        }
        return pastureRepository.findById(pastureId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasture not found"));
    }

    private SatelliteImage resolveSatelliteImage(Long satelliteImageId) {
        if (satelliteImageId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Satellite image id is required");
        }
        return satelliteImageRepository.findById(satelliteImageId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));
    }

    private VegetationIndexResponseDTO toDto(VegetationIndex vegetationIndex) {
        VegetationIndexResponseDTO dto = new VegetationIndexResponseDTO();
        dto.setId(vegetationIndex.getId());
        dto.setCreatedAt(vegetationIndex.getCreatedAt());
        dto.setUpdatedAt(vegetationIndex.getUpdatedAt());
        dto.setIndexType(vegetationIndex.getIndexType());
        dto.setValue(vegetationIndex.getValue());
        dto.setCalculationDate(vegetationIndex.getCollectionDate());

        if (vegetationIndex.getPasture() != null) {
            PastureSummaryDTO pastureDto = new PastureSummaryDTO();
            pastureDto.setId(vegetationIndex.getPasture().getId());
            pastureDto.setName(vegetationIndex.getPasture().getName());
            dto.setPasture(pastureDto);
        }

        return dto;
    }
}