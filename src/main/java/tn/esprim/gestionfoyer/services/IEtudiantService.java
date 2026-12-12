package tn.esprim.gestionfoyer.services;

import tn.esprim.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprim.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprim.gestionfoyer.entities.Etudiant;

import java.util.List;

public interface IEtudiantService {
    List<Etudiant> retrieveAllEtudiants();
    EtudiantResponseDto retrieveEtudiant(Long etudiantId);
    EtudiantResponseDto addEtudiant(EtudiantRequestDto dto);
    List<Etudiant> addEtudiants(List<Etudiant> etudiants);
    void removeEtudiant(Long etudiantId);
    Etudiant modifyEtudiant(Etudiant etudiant);
}
