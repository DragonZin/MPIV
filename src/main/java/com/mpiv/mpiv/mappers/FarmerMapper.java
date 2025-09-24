package com.mpiv.mpiv.mappers;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.mpiv.mpiv.dtos.FarmerResponseDTO;
import com.mpiv.mpiv.dtos.PastureResponseDTO;
import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.models.User;

@Component
public class FarmerMapper {

    public FarmerResponseDTO toDto(Farmer farmer) {
        FarmerResponseDTO dto = new FarmerResponseDTO();
        dto.setId(farmer.getId());
        dto.setCreatedAt(farmer.getCreatedAt());
        dto.setUpdatedAt(farmer.getUpdatedAt());
        dto.setName(farmer.getName());
        dto.setTaxId(farmer.getTaxId());

        if (farmer instanceof User user) {
            dto.setEmail(user.getEmail());
        }

        if (farmer.getPastures() != null) {
            dto.setPastures(
                    farmer.getPastures().stream().map(pasture -> {
                        PastureResponseDTO pastureDto = new PastureResponseDTO();
                        pastureDto.setId(pasture.getId());
                        pastureDto.setCreatedAt(pasture.getCreatedAt());
                        pastureDto.setUpdatedAt(pasture.getUpdatedAt());
                        pastureDto.setName(pasture.getName());
                        pastureDto.setAreaHectares(pasture.getAreaHectares());
                        pastureDto.setLocation(pasture.getLocation());
                        return pastureDto;
                    }).collect(Collectors.toList()));
        }

        return dto;
    }
}
