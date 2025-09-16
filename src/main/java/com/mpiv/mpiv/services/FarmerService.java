package com.mpiv.mpiv.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.mpiv.mpiv.models.Farmer;
import com.mpiv.mpiv.repositories.FarmerRepository;

@Service
@Transactional
public class FarmerService {

    private final FarmerRepository repository;

    public FarmerService(FarmerRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Farmer> listAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Farmer getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer não encontrado"));
    }

    public Farmer create(Farmer toCreate) {
        if (toCreate.getTaxId() != null && !toCreate.getTaxId().isBlank()) {
            if (repository.existsByTaxId(toCreate.getTaxId())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "taxId já cadastrado");
            }
        }

        if (toCreate.getPastures() != null) {
            toCreate.getPastures().forEach(p -> p.setFarmer(toCreate));
        }
        return repository.save(toCreate);
    }

    public Farmer update(Long id, Farmer incoming) {
        Farmer current = getById(id);

        if (incoming.getTaxId() != null && !incoming.getTaxId().isBlank()) {
            repository.findByTaxId(incoming.getTaxId()).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "taxId já cadastrado");
                }
            });
        }

        current.setName(incoming.getName());
        current.setTaxId(incoming.getTaxId());

        if (incoming.getPastures() != null) {
            current.getPastures().clear();
            incoming.getPastures().forEach(p -> {
                p.setFarmer(current);
                current.getPastures().add(p);
            });
        }

        return repository.save(current);
    }

    public void delete(Long id) {
        Farmer current = getById(id);
        repository.delete(current);
    }
}