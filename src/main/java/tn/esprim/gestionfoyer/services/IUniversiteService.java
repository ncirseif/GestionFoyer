package tn.esprim.gestionfoyer.services;

import tn.esprim.gestionfoyer.entities.Universite;

import java.util.List;

public interface IUniversiteService {
    List<Universite> retrieveAllUniversites();
    Universite retrieveUniversite(Long universiteId);
    Universite addUniversite(Universite universite);
    void removeUniversite(Long universiteId);
    Universite modifyUniversite(Universite universite);
    Universite retrieveNomUniversite(String nomUniversite);
    Universite affecterFoyerAUniversite(Long foyerId, String nomUniversite);
    Universite desaffecterFoyerAUniversite(long idUniversite);
}
