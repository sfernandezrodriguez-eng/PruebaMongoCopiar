package org.example.service;

import org.example.model.Adestrador;
import org.example.repository.AdestradorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdestradorService {

    private final AdestradorRepository adestradorRepository;

    public AdestradorService(AdestradorRepository adestradorRepository) {
        this.adestradorRepository = adestradorRepository;
    }

    public Adestrador upsert(Adestrador adestrador) {
        return adestradorRepository.save(adestrador);
    }

    public List<Adestrador> listAdestradores() {
        return adestradorRepository.findAll();
    }

    public Optional<Adestrador> getAdestradorById(String id) {
        return adestradorRepository.findById(id);
    }

    public void deleteAdestrador(String id) {
        adestradorRepository.deleteById(id);
    }
}
