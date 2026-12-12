package tn.esprim.gestionfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.dto.ReservationResponseDto;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.mapper.ReservationMapper;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.EtudiantRepository;
import tn.esprim.gestionfoyer.repositories.ReservationRepository;
import tn.esprim.gestionfoyer.utils.AnneeUniversitaireUtils;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private ReservationRepository reservationRepository;
    private BlocRepository blocRepository;
    private ChambreRepository chambreRepository;
    private EtudiantRepository etudiantRepository;
    private ReservationMapper reservationMapper;

    // ======================= Consultation (DTO) =======================

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> retrieveAllReservations() {
        return reservationRepository.findAll().stream().map(this::toResponseDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> getReservationsParCinEtudiant(Long cinEtudiant) {
        if (etudiantRepository.findByCin(cinEtudiant) == null) {
            throw new EntityNotFoundException("Etudiant introuvable avec le cin : " + cinEtudiant);
        }
        return reservationRepository.findByEtudiantsCin(cinEtudiant).stream().map(this::toResponseDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponseDto toResponseDto(Reservation reservation) {
        Chambre chambre = chambreRepository.findByReservationsIdReservation(reservation.getIdReservation())
                .orElse(null);
        return reservationMapper.toResponseDto(reservation, chambre);
    }

    // ======================= CRUD =======================

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("Reservation introuvable : " + reservationId));
    }

    @Override
    public Reservation addReservation(Reservation reservation) {
        if (reservation.getIdReservation() == null || reservation.getIdReservation().isBlank()) {
            reservation.setIdReservation(UUID.randomUUID().toString());
        }
        return reservationRepository.save(reservation);
    }

    @Override
    public void removeReservation(String reservationId) {
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    // ======================= Partie 5 : services avances =======================

    /**
     * Ajoute une reservation pour l'etudiant dans la premiere chambre du bloc dont la capacite
     * (SIMPLE = 1, DOUBLE = 2, TRIPLE = 3) n'est pas encore atteinte pour l'annee universitaire en cours.
     * numReservation (idReservation) = numChambre-nomBloc-anneeUniversitaire, estValide = true.
     * Une chambre DOUBLE/TRIPLE a donc une seule reservation par annee, partagee par ses etudiants.
     */
    @Override
    @Transactional
    public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable avec l'id : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new EntityNotFoundException("Etudiant introuvable avec le cin : " + cinEtudiant);
        }

        LocalDate aujourdhui = LocalDate.now();
        Date debut = AnneeUniversitaireUtils.debut(aujourdhui);
        Date fin = AnneeUniversitaireUtils.fin(aujourdhui);
        String annee = AnneeUniversitaireUtils.libelle(aujourdhui);

        if (!reservationRepository.findReservationsValidesEtudiantParPeriode(cinEtudiant, debut, fin).isEmpty()) {
            throw new IllegalStateException("L'etudiant " + cinEtudiant
                    + " a deja une reservation valide pour l'annee universitaire " + annee);
        }

        Chambre chambreDisponible = chambreRepository.findByBlocIdBlocOrderByNumeroChambreAsc(idBloc).stream()
                .filter(c -> c.getTypeC() != null)
                .filter(c -> chambreRepository.countEtudiantsReservesParPeriode(c.getIdChambre(), debut, fin)
                        < c.getTypeC().getCapacite())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Capacite maximale atteinte : aucune chambre disponible dans le bloc "
                        + bloc.getNomBloc() + " pour l'annee universitaire " + annee));

        String numReservation = chambreDisponible.getNumeroChambre() + "-" + bloc.getNomBloc() + "-" + annee;

        // Le format impose ne contient pas l'universite : deux blocs de meme nom peuvent produire le meme numero.
        // On refuse alors la reservation (409) au lieu de reutiliser celle d'une autre chambre.
        chambreRepository.findByReservationsIdReservation(numReservation)
                .filter(c -> !c.getIdChambre().equals(chambreDisponible.getIdChambre()))
                .ifPresent(c -> {
                    throw new IllegalStateException("Le numero de reservation " + numReservation
                            + " est deja utilise par une chambre d'un autre bloc portant le meme nom");
                });

        // Si la reservation de cette chambre existe deja (chambre partagee, ou reservation annulee), on la reutilise
        Reservation reservation = reservationRepository.findById(numReservation).orElseGet(() -> {
            Reservation r = new Reservation();
            r.setIdReservation(numReservation);
            return r;
        });
        reservation.setAnneeUniversitaire(new Date());
        reservation.setEstValide(true);
        if (reservation.getEtudiants() == null) {
            reservation.setEtudiants(new HashSet<>());
        }
        reservation.getEtudiants().add(etudiant);
        Reservation saved = reservationRepository.save(reservation);

        // Chambre est le cote proprietaire de la relation Chambre -> Reservation
        if (chambreDisponible.getReservations() == null) {
            chambreDisponible.setReservations(new HashSet<>());
        }
        boolean dejaLiee = chambreDisponible.getReservations().stream()
                .anyMatch(r -> numReservation.equals(r.getIdReservation()));
        if (!dejaLiee) {
            chambreDisponible.getReservations().add(saved);
        }
        return saved;
    }

    /**
     * Annule la reservation valide (la plus recente) de l'etudiant :
     *  - desaffecte l'etudiant ;
     *  - s'il etait le dernier etudiant : estValide = false et la chambre est desaffectee ;
     *  - la place liberee est immediatement disponible (capacite de la chambre mise a jour).
     */
    @Override
    @Transactional
    public Reservation annulerReservation(Long cinEtudiant) {
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant);
        if (etudiant == null) {
            throw new EntityNotFoundException("Etudiant introuvable avec le cin : " + cinEtudiant);
        }
        Reservation reservation = reservationRepository
                .findByEtudiantsCinAndEstValideTrueOrderByAnneeUniversitaireDesc(cinEtudiant).stream()
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune reservation valide pour l'etudiant de cin : " + cinEtudiant));

        // Desaffecter l'etudiant associe (Reservation est le cote proprietaire de Reservation <-> Etudiant)
        reservation.getEtudiants().removeIf(e -> e.getIdEtudiant().equals(etudiant.getIdEtudiant()));

        Chambre chambre = chambreRepository.findByReservationsIdReservation(reservation.getIdReservation())
                .orElse(null);
        if (reservation.getEtudiants().isEmpty()) {
            reservation.setEstValide(false);
            // Desaffecter la chambre associee
            if (chambre != null) {
                chambre.getReservations().removeIf(r -> r.getIdReservation().equals(reservation.getIdReservation()));
            }
        }
        if (chambre != null && chambre.getTypeC() != null) {
            int placesLibres = chambre.getTypeC().getCapacite() - reservation.getEtudiants().size();
            log.info("Reservation {} annulee pour l'etudiant {} : la chambre {} a maintenant {} place(s) disponible(s)",
                    reservation.getIdReservation(), cinEtudiant, chambre.getNumeroChambre(), placesLibres);
        }
        return reservationRepository.save(reservation);
    }

    // NB : le nom d'une universite est unique
    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(Date anneeUniversite,
                                                                               String nomUniversite) {
        LocalDate date = AnneeUniversitaireUtils.toLocalDate(anneeUniversite);
        return reservationRepository.findReservationsParNomUniversiteEtPeriode(nomUniversite,
                AnneeUniversitaireUtils.debut(date), AnneeUniversitaireUtils.fin(date));
    }
}
