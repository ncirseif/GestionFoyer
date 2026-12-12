package tn.esprim.gestionfoyer.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;

// Consultation des reservations : infos essentielles de la chambre + etudiants sous la forme "Nom Prenom"
public record ReservationResponseDto(
        String idReservation,
        @JsonFormat(pattern = "yyyy-MM-dd")
        Date anneeUniversitaire,
        boolean estValide,
        Long numeroChambre,
        TypeChambre typeChambre,
        String nomBloc,
        List<String> etudiants
) {}
