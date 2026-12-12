package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.dto.ReservationResponseDto;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.services.IReservationService;

import java.util.Date;
import java.util.List;

@Tag(name = "Gestion Reservation")
@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationRestController {

    private IReservationService reservationService;

    // ======================= Consultation (DTO) =======================

    // http://localhost:8089/tpfoyer/reservation/retrieve-all-reservations
    @Operation(description = "Récupérer toutes les reservations (DTO)")
    @GetMapping("/retrieve-all-reservations")
    public List<ReservationResponseDto> getReservations() {
        return reservationService.retrieveAllReservations();
    }

    // http://localhost:8089/tpfoyer/reservation/reservations/etudiant/12345678
    @Operation(description = "Récupérer les reservations d'un etudiant par son CIN (DTO)")
    @GetMapping("/reservations/etudiant/{cinEtudiant}")
    public List<ReservationResponseDto> getReservationsParCinEtudiant(@PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.getReservationsParCinEtudiant(cinEtudiant);
    }

    // ======================= CRUD =======================

    // http://localhost:8089/tpfoyer/reservation/retrieve-reservation/1-A-2026-2027
    @Operation(description = "Récupérer un reservation par son id")
    @GetMapping("/retrieve-reservation/{reservation-id}")
    public Reservation retrieveReservation(@PathVariable("reservation-id") String id) {
        return reservationService.retrieveReservation(id);
    }

    // http://localhost:8089/tpfoyer/reservation/add-reservation
    @Operation(description = "Ajouter un reservation")
    @PostMapping("/add-reservation")
    public Reservation addReservation(@RequestBody Reservation reservation) {
        return reservationService.addReservation(reservation);
    }

    // http://localhost:8089/tpfoyer/reservation/remove-reservation/1
    @Operation(description = "Supprimer un reservation")
    @DeleteMapping("/remove-reservation/{reservation-id}")
    public void removeReservation(@PathVariable("reservation-id") String id) {
        reservationService.removeReservation(id);
    }

    // http://localhost:8089/tpfoyer/reservation/modify-reservation
    @Operation(description = "Modifier un reservation")
    @PutMapping("/modify-reservation")
    public Reservation modifyReservation(@RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }

    // ======================= Partie 5 : services avances =======================

    // http://localhost:8089/tpfoyer/reservation/ajouter-reservation/1/12345678
    @Operation(description = "Ajouter une reservation et l'affecter a une chambre du bloc et a l'etudiant")
    @PostMapping("/ajouter-reservation/{idBloc}/{cinEtudiant}")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDto ajouterReservation(@PathVariable("idBloc") Long idBloc,
                                                     @PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.toResponseDto(reservationService.ajouterReservation(idBloc, cinEtudiant));
    }

    // http://localhost:8089/tpfoyer/reservation/annuler-reservation/12345678
    @Operation(description = "Annuler la reservation d'un etudiant selon son CIN")
    @PutMapping("/annuler-reservation/{cinEtudiant}")
    public ReservationResponseDto annulerReservation(@PathVariable("cinEtudiant") Long cinEtudiant) {
        return reservationService.toResponseDto(reservationService.annulerReservation(cinEtudiant));
    }

    // http://localhost:8089/tpfoyer/reservation/reservations-par-annee-et-universite?anneeUniversite=2026-12-10&nomUniversite=ESPRIT
    @Operation(description = "Reservations d'une annee universitaire (date au format yyyy-MM-dd) pour une universite")
    @GetMapping("/reservations-par-annee-et-universite")
    public List<ReservationResponseDto> getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam("anneeUniversite") @DateTimeFormat(pattern = "yyyy-MM-dd") Date anneeUniversite,
            @RequestParam("nomUniversite") String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(anneeUniversite, nomUniversite)
                .stream().map(reservationService::toResponseDto).toList();
    }
}
