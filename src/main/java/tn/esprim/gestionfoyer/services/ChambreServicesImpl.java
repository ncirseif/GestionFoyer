package tn.esprim.gestionfoyer.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.UniversiteRepository;
import tn.esprim.gestionfoyer.utils.AnneeUniversitaireUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class ChambreServicesImpl implements IChambreService {

    private ChambreRepository chambreRepository;
    private BlocRepository blocRepository;
    private UniversiteRepository universiteRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return chambreRepository.findById(chambreId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Chambre not found with id: " + chambreId));
    }

    @Override
    public Chambre addChambre(Chambre c) {
        return chambreRepository.save(c);
    }

    @Override
    public void removeChambre(Long chambreId) {
        chambreRepository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    // ======================= Partie 5 : services avances =======================

    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.trouverChambreParNomUniversite(nomUniversite);
    }

    @Override
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocIdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeJPQL(long idBloc, TypeChambre typeC) {
        return chambreRepository.trouverChambresParBlocEtTypeJPQL(idBloc, typeC);
    }

    // Chambres d'un type donne, de l'universite (son foyer), sans reservation valide pendant l'annee universitaire en cours
    @Override
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type) {
        if (universiteRepository.findByNomUniversite(nomUniversite).isEmpty()) {
            throw new EntityNotFoundException("Universite introuvable avec le nom : " + nomUniversite);
        }
        LocalDate aujourdhui = LocalDate.now();
        return chambreRepository.trouverChambresNonReservees(nomUniversite, type,
                AnneeUniversitaireUtils.debut(aujourdhui), AnneeUniversitaireUtils.fin(aujourdhui));
    }

    // ======================= Schedulers =======================
    // Les expressions cron sont dans application.properties ("-" = desactive, utilise par les tests)

    // Service 01 : toutes les minutes
    @Override
    @Scheduled(cron = "${foyer.scheduler.liste-chambres-par-bloc.cron:0 * * * * *}")
    public void listeChambresParBloc() {
        for (Bloc bloc : blocRepository.findAll()) {
            log.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            List<Chambre> chambres = chambreRepository.findByBlocIdBlocOrderByNumeroChambreAsc(bloc.getIdBloc());
            if (chambres.isEmpty()) {
                log.info("Pas de chambre disponible dans ce bloc");
            } else {
                log.info("La liste des chambres pour ce bloc:");
                chambres.forEach(c -> log.info("NumChambre: {} type: {}", c.getNumeroChambre(), c.getTypeC()));
            }
            log.info("********************");
        }
    }

    // Service 02 : toutes les 5 minutes
    @Override
    @Scheduled(cron = "${foyer.scheduler.pourcentage-chambre.cron:0 */5 * * * *}")
    public void pourcentageChambreParTypeChambre() {
        long total = chambreRepository.count();
        log.info("Nombre total des chambre: {}", total);
        for (TypeChambre type : TypeChambre.values()) {
            double pourcentage = total == 0 ? 0.0 : (chambreRepository.countByTypeC(type) * 100.0) / total;
            log.info("Le pourcentage des chambres pour le type {} est égale à {}", type, pourcentage);
        }
    }

    // Service 03 : toutes les 5 minutes
    @Override
    @Scheduled(cron = "${foyer.scheduler.places-disponibles.cron:0 */5 * * * *}")
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        LocalDate aujourdhui = LocalDate.now();
        Date debut = AnneeUniversitaireUtils.debut(aujourdhui);
        Date fin = AnneeUniversitaireUtils.fin(aujourdhui);
        chambreRepository.findAll().stream()
                .filter(c -> c.getTypeC() != null)
                .sorted(Comparator.comparing(Chambre::getNumeroChambre, Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(c -> {
                    long occupees = chambreRepository.countEtudiantsReservesParPeriode(c.getIdChambre(), debut, fin);
                    long disponibles = c.getTypeC().getCapacite() - occupees;
                    if (disponibles <= 0) {
                        log.info("La chambre {} {} est complete", c.getTypeC(), c.getNumeroChambre());
                    } else {
                        log.info("Le nombre de place disponible pour la chambre {} {} est {}",
                                c.getTypeC(), c.getNumeroChambre(), disponibles);
                    }
                });
    }

    // Partie 6 : chambres non reservees pendant cette annee pour toutes les universites
    @Override
    @Transactional(readOnly = true)
    @Scheduled(cron = "${foyer.scheduler.chambres-non-reservees.cron:0 */5 * * * *}")
    public void chambresNonReserveesToutesUniversites() {
        LocalDate aujourdhui = LocalDate.now();
        Date debut = AnneeUniversitaireUtils.debut(aujourdhui);
        Date fin = AnneeUniversitaireUtils.fin(aujourdhui);
        String annee = AnneeUniversitaireUtils.libelle(aujourdhui);
        for (Universite universite : universiteRepository.findAll()) {
            List<Chambre> chambres = chambreRepository.trouverChambresNonReservees(
                    universite.getNomUniversite(), null, debut, fin);
            log.info("Universite => {} : {} chambre(s) non reservee(s) pour l'annee {}",
                    universite.getNomUniversite(), chambres.size(), annee);
            chambres.forEach(c -> log.info("NumChambre: {} type: {} bloc: {}",
                    c.getNumeroChambre(), c.getTypeC(), c.getBloc() != null ? c.getBloc().getNomBloc() : null));
            log.info("********************");
        }
    }
}
