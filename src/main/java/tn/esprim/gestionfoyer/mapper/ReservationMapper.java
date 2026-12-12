package tn.esprim.gestionfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprim.gestionfoyer.dto.ReservationResponseDto;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    // Reservation ne connait pas sa chambre (relation unidirectionnelle Chambre -> Reservation) :
    // la chambre est donc passee en second parametre par le service.
    @Mapping(target = "idReservation", source = "reservation.idReservation")
    @Mapping(target = "anneeUniversitaire", source = "reservation.anneeUniversitaire")
    @Mapping(target = "estValide", source = "reservation.estValide")
    @Mapping(target = "numeroChambre", source = "chambre.numeroChambre")
    @Mapping(target = "typeChambre", source = "chambre.typeC")
    @Mapping(target = "nomBloc", source = "chambre.bloc.nomBloc")
    @Mapping(target = "etudiants", source = "reservation.etudiants")
    ReservationResponseDto toResponseDto(Reservation reservation, Chambre chambre);

    // Chaque etudiant sous la forme "Nom Prenom"
    default List<String> toNomsComplets(Set<Etudiant> etudiants) {
        if (etudiants == null) {
            return List.of();
        }
        return etudiants.stream()
                .map(e -> e.getNomEt() + " " + e.getPrenomEt())
                .sorted(Comparator.naturalOrder())
                .toList();
    }
}
