package com.mpiv.mpiv.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.repositories.SatelliteImageRepository;

@Service
@Transactional
public class SatelliteImageService {

    private final SatelliteImageRepository satelliteImageRepository;

    public SatelliteImageService(SatelliteImageRepository satelliteImageRepository) {
        this.satelliteImageRepository = satelliteImageRepository;
    }

    public Page<SatelliteImage> findAll(Pageable pageable) {
        return satelliteImageRepository.findAll(pageable);
    }

    public SatelliteImage findById(Long id) {
        return satelliteImageRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));
    }

    public SatelliteImage save(SatelliteImage satelliteImage) {
        attachVegetationIndices(satelliteImage, satelliteImage.getIndices());
        return satelliteImageRepository.save(satelliteImage);
    }

    public SatelliteImage update(Long id, SatelliteImage incoming) {
        SatelliteImage existing = satelliteImageRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));

        existing.setSatellite(incoming.getSatellite());
        existing.setCaptureDate(incoming.getCaptureDate());
        existing.setResolution(incoming.getResolution());
        existing.setFileUrl(incoming.getFileUrl());
        existing.setLatitude(incoming.getLatitude());
        existing.setLongitude(incoming.getLongitude());

        attachVegetationIndices(existing, incoming.getIndices());

        return satelliteImageRepository.save(existing);
    }

    public void delete(Long id) {
        SatelliteImage existing = satelliteImageRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Satellite image not found"));
        satelliteImageRepository.delete(existing);
    }

    private void attachVegetationIndices(SatelliteImage owner, List<VegetationIndex> indices) {
        if (indices == null || indices.isEmpty()) {
            if (owner.getIndices() != null) {
                owner.getIndices().clear();
            }
            return;
        }

        List<VegetationIndex> prepared = new ArrayList<>();
        for (VegetationIndex index : indices) {
            if (index == null) {
                continue;
            }
            if (index.getPasture() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Vegetation index must reference a pasture");
            }
            index.setSatelliteImage(owner);
            prepared.add(index);
        }

        if (owner.getIndices() == null) {
            owner.setIndices(prepared);
        } else {
            owner.getIndices().clear();
            owner.getIndices().addAll(prepared);
        }
    }
}
