package tn.esprim.gestionfoyer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

// DTO d'entree : seulement ce que le client a le droit d'envoyer (ni idEtudiant, ni reservations)
public record EtudiantRequestDto(
        @NotBlank(message = "Le nom est obligatoire")
        String nomEt,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenomEt,

        @NotNull(message = "Le CIN est obligatoire")
        @Positive(message = "Le CIN doit être un nombre positif")
        Long cin,

        // facultatifs
        String ecole,

        @Past(message = "La date de naissance doit être dans le passé")
        LocalDate dateNaissance
) {}
