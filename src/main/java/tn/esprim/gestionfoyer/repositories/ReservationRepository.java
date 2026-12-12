package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Reservation;

import java.util.Date;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    // Toutes les reservations d'un etudiant (keywords)
    List<Reservation> findByEtudiantsCin(Long cin);

    // Reservations valides d'un etudiant, la plus recente en premier (keywords)
    List<Reservation> findByEtudiantsCinAndEstValideTrueOrderByAnneeUniversitaireDesc(Long cin);

    // Reservations valides d'un etudiant sur une annee universitaire [debut, fin[
    @Query("SELECT r FROM Reservation r JOIN r.etudiants e " +
           "WHERE e.cin = :cin AND r.estValide = true " +
           "AND r.anneeUniversitaire >= :debut AND r.anneeUniversitaire < :fin")
    List<Reservation> findReservationsValidesEtudiantParPeriode(@Param("cin") Long cin,
                                                                @Param("debut") Date debut,
                                                                @Param("fin") Date fin);

    // Reservation ne connait pas sa chambre : on part de Chambre (relation unidirectionnelle Chambre -> Reservation)
    @Query("SELECT r FROM Chambre c JOIN c.reservations r " +
           "WHERE c.bloc.foyer.universite.nomUniversite = :nom " +
           "AND r.anneeUniversitaire >= :debut AND r.anneeUniversitaire < :fin")
    List<Reservation> findReservationsParNomUniversiteEtPeriode(@Param("nom") String nomUniversite,
                                                                @Param("debut") Date debut,
                                                                @Param("fin") Date fin);
}
