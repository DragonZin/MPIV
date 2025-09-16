package com.mpiv.mpiv.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.models.Pasture;
import com.mpiv.mpiv.repositories.FarmerRepository;
import com.mpiv.mpiv.repositories.PastureRepository;

@Service
@Transactional
public class PastureService {

    private final PastureRepository repository;
    private final FarmerRepository farmerRepository;

    public PastureService(PastureRepository repository, FarmerRepository farmerRepository) {
        this.repository = repository;
        this.farmerRepository = farmerRepository;
    }

    @Transactional(readOnly = true)
    public Page<Pasture> list(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Pasture getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pastagem não encontrada"));
    }

    public Pasture create(Pasture toCreate) {
        Farmer farmer = resolveFarmer(toCreate.getFarmer());
        validateNameUniqueness(farmer.getId(), toCreate.getName(), null);

        toCreate.setId(null);
        toCreate.setFarmer(farmer);
        if (toCreate.getIndices() != null) {
            toCreate.getIndices().forEach(index -> index.setPasture(toCreate));
        }

        return repository.save(toCreate);
    }

    public Pasture update(Long id, Pasture incoming) {
        Pasture current = getById(id);
        Farmer farmer = resolveFarmer(incoming.getFarmer());
        validateNameUniqueness(farmer.getId(), incoming.getName(), id);

        current.setName(incoming.getName());
        current.setAreaHectares(incoming.getAreaHectares());
        current.setLocation(incoming.getLocation());
        current.setFarmer(farmer);

        return repository.save(current);
    }

    public void delete(Long id) {
        Pasture current = getById(id);
        repository.delete(current);
    }

    private Farmer resolveFarmer(Farmer farmer) {
        if (farmer == null || farmer.getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produtor é obrigatório");
        }

        return farmerRepository.findById(farmer.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produtor não encontrado"));
    }

    private void validateNameUniqueness(Long farmerId, String name, Long currentId) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nome da pastagem é obrigatório");
        }

        boolean exists = currentId == null
            ? repository.existsByFarmerIdAndNameIgnoreCase(farmerId, name)
            : repository.existsByFarmerIdAndNameIgnoreCaseAndIdNot(farmerId, name, currentId);

        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pastagem já cadastrada para este produtor");
        }
    }
}
