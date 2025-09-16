package com.mpiv.mpiv.services;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.FarmerSummaryDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.dtos.PastureSummaryDTO;
import com.mpiv.mpiv.dtos.SatelliteImageResponseDTO;
import com.mpiv.mpiv.dtos.VegetationIndexResponseDTO;
import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.repositories.FarmerRepository;
import com.mpiv.mpiv.repositories.PastureRepository;

@Service
@Transactional
public class PastureService {

    private final PastureRepository pastureRepository;
    private final FarmerRepository farmerRepository;

    public PastureService(PastureRepository pastureRepository, FarmerRepository farmerRepository) {
        this.pastureRepository = pastureRepository;
        this.farmerRepository = farmerRepository;
    }

    public PageResponse<PastureResponseDTO> findAll(Pageable pageable) {
        Page<Pasture> page = pastureRepository.findAll(pageable);

        var content = page.getContent().stream()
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

    public PastureResponseDTO findById(Long id) {
        return pastureRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasture not found"));
    }

    public PastureResponseDTO save(Pasture pasture) {
        Farmer farmer = extractFarmer(pasture);
        pasture.setFarmer(farmer);

        if (pasture.getIndices() != null) {
            for (VegetationIndex index : pasture.getIndices()) {
                index.setPasture(pasture);
            }
        }

        Pasture saved = pastureRepository.save(pasture);
        return toDto(saved);
    }

    public PastureResponseDTO update(Long id, Pasture incoming) {
        Pasture existing = pastureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasture not found"));

        existing.setName(incoming.getName());
        existing.setAreaHectares(incoming.getAreaHectares());
        existing.setLocation(incoming.getLocation());

        Farmer farmer = extractFarmer(incoming);
        existing.setFarmer(farmer);

        if (existing.getIndices() != null) {
            existing.getIndices().clear();
        }

        if (incoming.getIndices() != null && !incoming.getIndices().isEmpty()) {
            if (existing.getIndices() == null) {
                existing.setIndices(new ArrayList<>());
            }
            for (VegetationIndex index : incoming.getIndices()) {
                index.setPasture(existing);
                existing.getIndices().add(index);
            }
        }

        Pasture saved = pastureRepository.save(existing);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!pastureRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Pasture not found");
        }
        pastureRepository.deleteById(id);
    }

    private Farmer extractFarmer(Pasture pasture) {
        if (pasture.getFarmer() == null || pasture.getFarmer().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Farmer reference is required");
        }
        return farmerRepository.findById(pasture.getFarmer().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));
    }

    private PastureResponseDTO toDto(Pasture pasture) {
        PastureResponseDTO dto = new PastureResponseDTO();
        dto.setId(pasture.getId());
        dto.setCreatedAt(pasture.getCreatedAt());
        dto.setUpdatedAt(pasture.getUpdatedAt());
        dto.setName(pasture.getName());
        dto.setAreaHectares(pasture.getAreaHectares());
        dto.setLocation(pasture.getLocation());

        if (pasture.getFarmer() != null) {
            dto.setFarmer(toFarmerSummary(pasture.getFarmer()));
        }

        if (pasture.getIndices() != null) {
            dto.setVegetationIndices(
                pasture.getIndices().stream().map(index -> {
                    VegetationIndexResponseDTO idxDto = new VegetationIndexResponseDTO();
                    idxDto.setId(index.getId());
                    idxDto.setCreatedAt(index.getCreatedAt());
                    idxDto.setUpdatedAt(index.getUpdatedAt());
                    idxDto.setIndexType(index.getIndexType());
                    idxDto.setValue(index.getValue());
                    idxDto.setCalculationDate(index.getCollectionDate());
                    idxDto.setPasture(toSummary(pasture));
                    return idxDto;
                }).collect(Collectors.toList())
            );

            Map<Long, SatelliteImage> images = pasture.getIndices().stream()
                    .map(VegetationIndex::getSatelliteImage)
                    .filter(Objects::nonNull)
                    .filter(image -> image.getId() != null)
                    .collect(Collectors.toMap(
                        SatelliteImage::getId,
                        image -> image,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                    ));

            if (!images.isEmpty()) {
                dto.setSatelliteImages(
                    images.values().stream().map(image -> {
                        SatelliteImageResponseDTO imageDto = new SatelliteImageResponseDTO();
                        imageDto.setId(image.getId());
                        imageDto.setCreatedAt(image.getCreatedAt());
                        imageDto.setUpdatedAt(image.getUpdatedAt());
                        imageDto.setSatellite(image.getSatellite());
                        imageDto.setCaptureDate(image.getCaptureDate());
                        imageDto.setImageUrl(image.getFileUrl());
                        imageDto.setPasture(toSummary(pasture));
                        return imageDto;
                    }).collect(Collectors.toList())
                );
            }
        }

        return dto;
    }

    private FarmerSummaryDTO toFarmerSummary(Farmer farmer) {
        FarmerSummaryDTO dto = new FarmerSummaryDTO();
        dto.setId(farmer.getId());
        dto.setName(farmer.getName());
        return dto;
    }

    private PastureSummaryDTO toSummary(Pasture pasture) {
        PastureSummaryDTO dto = new PastureSummaryDTO();
        dto.setId(pasture.getId());
        dto.setName(pasture.getName());
        return dto;
    }
}