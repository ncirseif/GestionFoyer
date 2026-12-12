package tn.esprim.gestionfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.Foyer;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.repositories.FoyerRepository;
import tn.esprim.gestionfoyer.repositories.UniversiteRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class UniversiteServiceImpl implements IUniversiteService {

    private UniversiteRepository universiteRepository;
    private FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long universiteId) {
        return universiteRepository.findById(universiteId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Universite not found with id: " + universiteId));
    }

    @Override
    public Universite addUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    public void removeUniversite(Long universiteId) {
        universiteRepository.deleteById(universiteId);
    }

    @Override
    public Universite modifyUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    public Universite retrieveNomUniversite(String nomUniversite) {
        return universiteRepository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException("Universite introuvable avec le nom : " + nomUniversite));
    }

    @Transactional
    @Override
    public Universite affecterFoyerAUniversite(Long foyerId, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(foyerId)
                .orElseThrow(() -> new EntityNotFoundException("Foyer introuvable avec l'id : " + foyerId));
        Universite universite = universiteRepository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException("Universite introuvable avec le nom : " + nomUniversite));
        if (foyer.getUniversite() != null) {
            throw new IllegalStateException("Foyer " + foyerId + " deja affecte a une universite");
        }
        if (universite.getFoyer() != null) {
            throw new IllegalStateException("Universite " + nomUniversite + " deja affectee a un foyer");
        }
        universite.setFoyer(foyer);
        foyer.setUniversite(universite);
        return universite;
    }

    @Transactional
    @Override
    public Universite desaffecterFoyerAUniversite(long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite)
                .orElseThrow(() -> new EntityNotFoundException("Universite introuvable avec l'id : " + idUniversite));
        Foyer foyer = universite.getFoyer();
        if (foyer == null) {
            throw new IllegalStateException("Universite " + idUniversite + " n'est affectee a aucun foyer");
        }
        universite.setFoyer(null);
        foyer.setUniversite(null);
        return universite;
    }
}
