package com.mpiv.mpiv.services;

import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.repositories.FarmerRepository;

@Service
@Transactional
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    public PageResponse<FarmerResponseDTO> findAll(Pageable pageable) {
        Page<Farmer> page = farmerRepository.findAll(pageable);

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

    public FarmerResponseDTO findById(Long id) {
        return farmerRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));
    }

    public FarmerResponseDTO save(Farmer farmer) {
        if (farmer.getPastures() != null) {
            for (Pasture p : farmer.getPastures()) p.setFarmer(farmer);
        }
        Farmer saved = farmerRepository.save(farmer);
        return toDto(saved);
    }

    public FarmerResponseDTO update(Long id, Farmer incoming) {
        Farmer existing = farmerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));

        existing.setName(incoming.getName());
        existing.setTaxId(incoming.getTaxId());

        existing.getPastures().clear();
        if (incoming.getPastures() != null) {
            for (Pasture p : incoming.getPastures()) {
                p.setFarmer(existing);
                existing.getPastures().add(p);
            }
        }

        Farmer saved = farmerRepository.save(existing);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!farmerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found");
        }
        farmerRepository.deleteById(id);
    }

    // ---- Mapper ----
    private FarmerResponseDTO toDto(Farmer farmer) {
        FarmerResponseDTO dto = new FarmerResponseDTO();
        dto.setId(farmer.getId());
        dto.setCreatedAt(farmer.getCreatedAt());
        dto.setUpdatedAt(farmer.getUpdatedAt());
        dto.setName(farmer.getName());
        dto.setTaxId(farmer.getTaxId());

        if (farmer.getPastures() != null) {
            dto.setPastures(
                farmer.getPastures().stream().map(p -> {
                    PastureResponseDTO pd = new PastureResponseDTO();
                    pd.setId(p.getId());
                    pd.setCreatedAt(p.getCreatedAt());
                    pd.setUpdatedAt(p.getUpdatedAt());
                    pd.setName(p.getName());
                    pd.setAreaHectares(p.getAreaHectares());
                    pd.setLocation(p.getLocation());
                    return pd;
                }).collect(Collectors.toList())
            );
        }
        return dto;
    }
}