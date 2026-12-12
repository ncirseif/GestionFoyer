package tn.esprim.gestionfoyer.services;

import tn.esprim.gestionfoyer.dto.ReservationResponseDto;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface IReservationService {
    // Consultation (Workshop DTO - scenario 2)
    List<ReservationResponseDto> retrieveAllReservations();
    List<ReservationResponseDto> getReservationsParCinEtudiant(Long cinEtudiant);
    ReservationResponseDto toResponseDto(Reservation reservation);

    // CRUD
    Reservation retrieveReservation(String reservationId);
    Reservation addReservation(Reservation reservation);
    void removeReservation(String reservationId);
    Reservation modifyReservation(Reservation reservation);

    // Partie 5 : services avances
    Reservation ajouterReservation(Long idBloc, Long cinEtudiant);
    Reservation annulerReservation(Long cinEtudiant);
    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite, String nomUniversite);
}
