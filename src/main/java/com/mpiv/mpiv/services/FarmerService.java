package com.mpiv.mpiv.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.repositories.FarmerRepository;
import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PastureResponseDTO;

@Service
@Transactional
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    public List<FarmerResponseDTO> findAll() {
        return farmerRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public FarmerResponseDTO findById(Long id) {
        return farmerRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));
    }

    public FarmerResponseDTO save(Farmer farmer) {
        if (farmer.getPastures() != null) {
            for (Pasture p : farmer.getPastures()) {
                p.setFarmer(farmer);
            }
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
                farmer.getPastures().stream()
                    .map(p -> {
                        PastureResponseDTO pastureDto = new PastureResponseDTO();
                        pastureDto.setId(p.getId());
                        pastureDto.setName(p.getName());
                        pastureDto.setAreaHectares(p.getAreaHectares());
                        pastureDto.setLocation(p.getLocation());
                        return pastureDto;
                    }).collect(Collectors.toList())
            );
        }

        return dto;
    }
}