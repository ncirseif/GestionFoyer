package tn.esprim.gestionfoyer.dto;

// DTO de sortie : le CIN et la date de naissance (donnees personnelles) ne sortent plus de l'API
public record EtudiantResponseDto(
        Long idEtudiant,
        String nomEt,
        String prenomEt,
        String ecole
) {}
