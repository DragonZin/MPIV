package com.mpiv.mpiv.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.dtos.FarmerRequestDTO;
import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PageResponse;
import com.mpiv.mpiv.mappers.FarmerMapper;
import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.repositories.FarmerRepository;

@Service
@Transactional
public class FarmerService {

    private final FarmerRepository farmerRepository;
    private final FarmerMapper farmerMapper;

    public FarmerService(FarmerRepository farmerRepository, FarmerMapper farmerMapper) {
        this.farmerRepository = farmerRepository;
        this.farmerMapper = farmerMapper;
    }

    public PageResponse<FarmerResponseDTO> findAll(Pageable pageable) {
        Page<Farmer> page = farmerRepository.findAll(pageable);

        var content = page.getContent().stream()
                .map(farmerMapper::toDto)
                .toList();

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
                .map(farmerMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));
    }

    public FarmerResponseDTO save(FarmerRequestDTO request) {
        Farmer farmer = new Farmer();
        farmer.setName(request.getName());
        farmer.setTaxId(request.getTaxId());

        Farmer saved = farmerRepository.save(farmer);
        return farmerMapper.toDto(saved);
    }

    public FarmerResponseDTO update(Long id, FarmerRequestDTO request) {
        Farmer existing = farmerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found"));

        existing.setName(request.getName());
        existing.setTaxId(request.getTaxId());

        Farmer saved = farmerRepository.save(existing);
        return farmerMapper.toDto(saved);
    }

    public void delete(Long id) {
        if (!farmerRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer not found");
        }
        farmerRepository.deleteById(id);
    }
}
