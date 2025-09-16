package com.mpiv.mpiv.services;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.models.SatelliteImage;
import com.mpiv.mpiv.models.VegetationIndex;
import com.mpiv.mpiv.repositories.PastureRepository;
import com.mpiv.mpiv.repositories.SatelliteImageRepository;
import com.mpiv.mpiv.repositories.VegetationIndexRepository;

@Service
@Transactional
public class VegetationIndexService {

    private final VegetationIndexRepository repository;
    private final PastureRepository pastureRepository;
    private final SatelliteImageRepository satelliteImageRepository;

    public VegetationIndexService(
            VegetationIndexRepository repository,
            PastureRepository pastureRepository,
            SatelliteImageRepository satelliteImageRepository) {
        this.repository = repository;
        this.pastureRepository = pastureRepository;
        this.satelliteImageRepository = satelliteImageRepository;
    }

    @Transactional(readOnly = true)
    public Page<VegetationIndex> list(
            Pageable pageable,
            Long pastureId,
            Long satelliteImageId,
            LocalDate startDate,
            LocalDate endDate,
            String indexType) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período de coleta inválido");
        }

        Specification<VegetationIndex> specification = (root, query, cb) -> cb.conjunction();

        if (pastureId != null) {
            specification = specification.and(
                    (root, query, cb) -> cb.equal(root.get("pasture").get("id"), pastureId));
        }
        if (satelliteImageId != null) {
            specification = specification.and(
                    (root, query, cb) -> cb.equal(root.get("satelliteImage").get("id"), satelliteImageId));
        }
        if (startDate != null) {
            specification = specification.and(
                    (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("collectionDate"), startDate));
        }
        if (endDate != null) {
            specification = specification.and(
                    (root, query, cb) -> cb.lessThanOrEqualTo(root.get("collectionDate"), endDate));
        }
        if (StringUtils.hasText(indexType)) {
            specification = specification.and((root, query, cb) -> cb.like(
                    cb.lower(root.get("indexType")), "%" + indexType.toLowerCase() + "%"));
        }

        return repository.findAll(specification, pageable);
    }

    @Transactional(readOnly = true)
    public VegetationIndex getById(Long id) {
        return repository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Índice de vegetação não encontrado"));
    }

    public VegetationIndex create(VegetationIndex toCreate) {
        validatePayload(toCreate);

        Pasture pasture = resolvePasture(toCreate.getPasture().getId());
        SatelliteImage satelliteImage = resolveSatelliteImage(toCreate.getSatelliteImage().getId());

        toCreate.setId(null);
        toCreate.setPasture(pasture);
        toCreate.setSatelliteImage(satelliteImage);

        return repository.save(toCreate);
    }

    public VegetationIndex update(Long id, VegetationIndex incoming) {
        VegetationIndex current = getById(id);
        validatePayload(incoming);

        Pasture pasture = resolvePasture(incoming.getPasture().getId());
        SatelliteImage satelliteImage = resolveSatelliteImage(incoming.getSatelliteImage().getId());

        current.setIndexType(incoming.getIndexType());
        current.setValue(incoming.getValue());
        current.setCollectionDate(incoming.getCollectionDate());
        current.setPasture(pasture);
        current.setSatelliteImage(satelliteImage);

        return repository.save(current);
    }

    public void delete(Long id) {
        VegetationIndex current = getById(id);
        repository.delete(current);
    }

    private void validatePayload(VegetationIndex payload) {
        if (payload == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dados obrigatórios não informados");
        }

        if (!StringUtils.hasText(payload.getIndexType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "indexType é obrigatório");
        }

        if (payload.getValue() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "value é obrigatório");
        }

        if (payload.getValue() < -1.0 || payload.getValue() > 1.0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "value deve estar entre -1 e 1");
        }

        if (payload.getCollectionDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "collectionDate é obrigatório");
        }

        if (payload.getCollectionDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "collectionDate não pode estar no futuro");
        }

        if (payload.getPasture() == null || payload.getPasture().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pasture é obrigatório");
        }

        if (payload.getSatelliteImage() == null || payload.getSatelliteImage().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "satelliteImage é obrigatório");
        }
    }

    private Pasture resolvePasture(Long pastureId) {
        return pastureRepository
                .findById(pastureId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pasture inválida"));
    }

    private SatelliteImage resolveSatelliteImage(Long satelliteImageId) {
        return satelliteImageRepository
                .findById(satelliteImageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Imagem de satélite inválida"));
    }
}
