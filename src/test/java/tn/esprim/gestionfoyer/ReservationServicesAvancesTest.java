package tn.esprim.gestionfoyer;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.Reservation;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.ReservationRepository;
import tn.esprim.gestionfoyer.utils.AnneeUniversitaireUtils;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Partie 5 (ajouter / annuler / reservations par annee) + Workshop DTO scenario 2 + AOP. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class ReservationServicesAvancesTest {

    static final String ANNEE = AnneeUniversitaireUtils.libelle(LocalDate.now());

    @Autowired
    MockMvc mockMvc;
    @Autowired
    EntityManager em;
    @Autowired
    ReservationRepository reservationRepository;
    @Autowired
    ChambreRepository chambreRepository;

    TestData data;

    @BeforeEach
    void setUp() {
        data = TestData.create(em);
    }

    private ResultActions ajouter(String bloc, long cin) throws Exception {
        ResultActions r = mockMvc.perform(post("/reservation/ajouter-reservation/" + data.blocs.get(bloc) + "/" + cin));
        em.flush();
        em.clear();
        return r;
    }

    private ResultActions annuler(long cin) throws Exception {
        ResultActions r = mockMvc.perform(put("/reservation/annuler-reservation/" + cin));
        em.flush();
        em.clear();
        return r;
    }

    @Test
    void ajouterReservation_formatNumReservationEtEstValide(CapturedOutput output) throws Exception {
        ajouter("A", 1001)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idReservation").value("1-A-" + ANNEE))
                .andExpect(jsonPath("$.estValide").value(true))
                .andExpect(jsonPath("$.numeroChambre").value(1))
                .andExpect(jsonPath("$.typeChambre").value("SIMPLE"))
                .andExpect(jsonPath("$.nomBloc").value("A"))
                .andExpect(jsonPath("$.etudiants", contains("Nom1 Prenom1")));

        Reservation r = reservationRepository.findById("1-A-" + ANNEE).orElseThrow();
        assertThat(r.isEstValide()).isTrue();
        assertThat(r.getEtudiants()).extracting("cin").containsExactly(1001L);
        Chambre c = chambreRepository.findByReservationsIdReservation(r.getIdReservation()).orElseThrow();
        assertThat(c.getNumeroChambre()).isEqualTo(1L);

        // AOP : temps d'execution de ajouterReservation
        assertThat(output.getOut()).contains("Temps d'execution de la methode ajouterReservation :");
    }

    @Test
    void ajouterReservation_chambreSimplePleine_passeALaChambreSuivante() throws Exception {
        ajouter("A", 1001).andExpect(jsonPath("$.numeroChambre").value(1));
        ajouter("A", 1002).andExpect(jsonPath("$.idReservation").value("2-A-" + ANNEE));
    }

    @Test
    void ajouterReservation_chambreDoublePartageeEtTroisiemeRefuse() throws Exception {
        ajouter("D", 1001).andExpect(status().isCreated()).andExpect(jsonPath("$.idReservation").value("20-D-" + ANNEE));
        ajouter("D", 1002).andExpect(status().isCreated())
                .andExpect(jsonPath("$.idReservation").value("20-D-" + ANNEE))
                .andExpect(jsonPath("$.etudiants", contains("Nom1 Prenom1", "Nom2 Prenom2")));
        ajouter("D", 1003)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", startsWith("Capacite maximale atteinte")));
        assertThat(reservationRepository.findByEtudiantsCin(1003L)).isEmpty();
    }

    @Test
    void ajouterReservation_chambreSimpleCapaciteAtteinte() throws Exception {
        ajouter("C", 1001).andExpect(status().isCreated());
        ajouter("C", 1002).andExpect(status().isConflict());
    }

    @Test
    void ajouterReservation_etudiantDejaReserveCetteAnnee_refuse() throws Exception {
        ajouter("A", 1001).andExpect(status().isCreated());
        ajouter("C", 1001)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("deja une reservation valide")));
    }

    @Test
    void ajouterReservation_memeNomDeBlocDansUnAutreFoyer_409() throws Exception {
        // Bloc "A" / chambre 1 existe deja a ESPRIT : on cree le meme couple a UNIV2
        Bloc blocA2 = new Bloc();
        blocA2.setNomBloc("A");
        blocA2.setFoyer(em.find(Bloc.class, data.blocs.get("C")).getFoyer());
        em.persist(blocA2);
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(1L);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setBloc(blocA2);
        em.persist(chambre);
        data.blocs.put("A2", blocA2.getIdBloc());
        em.flush();
        em.clear();

        ajouter("A", 1001).andExpect(status().isCreated());
        ajouter("A2", 1002)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("deja utilise")));

        // la reservation d'origine n'est pas modifiee
        assertThat(reservationRepository.findById("1-A-" + ANNEE).orElseThrow().getEtudiants())
                .extracting("cin").containsExactly(1001L);
        assertThat(reservationRepository.findByEtudiantsCin(1002L)).isEmpty();
    }

    @Test
    void ajouterReservation_blocOuEtudiantInconnu_404() throws Exception {
        mockMvc.perform(post("/reservation/ajouter-reservation/999999/1001")).andExpect(status().isNotFound());
        ajouter("A", 999999).andExpect(status().isNotFound());
        ajouter("B", 1001).andExpect(status().isConflict()); // bloc sans chambre
    }

    @Test
    void annulerReservation_desaffecteEtudiantEtChambre_puisReReservation() throws Exception {
        ajouter("A", 1001).andExpect(status().isCreated());

        annuler(1001)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idReservation").value("1-A-" + ANNEE))
                .andExpect(jsonPath("$.estValide").value(false))
                .andExpect(jsonPath("$.etudiants", empty()))
                .andExpect(jsonPath("$.numeroChambre").value(nullValue()));

        Reservation r = reservationRepository.findById("1-A-" + ANNEE).orElseThrow();
        assertThat(r.isEstValide()).isFalse();
        assertThat(r.getEtudiants()).isEmpty();
        assertThat(chambreRepository.findByReservationsIdReservation(r.getIdReservation())).isEmpty();

        // la chambre 1 est de nouveau libre : meme numero de reservation, reutilise et revalide
        ajouter("A", 1002)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idReservation").value("1-A-" + ANNEE))
                .andExpect(jsonPath("$.estValide").value(true))
                .andExpect(jsonPath("$.etudiants", contains("Nom2 Prenom2")));
    }

    @Test
    void annulerReservation_chambrePartagee_libereUnePlace() throws Exception {
        ajouter("D", 1001);
        ajouter("D", 1002);
        annuler(1001)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estValide").value(true))
                .andExpect(jsonPath("$.etudiants", contains("Nom2 Prenom2")))
                .andExpect(jsonPath("$.numeroChambre").value(20));
        ajouter("D", 1003)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.etudiants", contains("Nom2 Prenom2", "Nom3 Prenom3")));
    }

    @Test
    void annulerReservation_sansReservationValide_404() throws Exception {
        annuler(1001).andExpect(status().isNotFound());
        annuler(999999).andExpect(status().isNotFound());
    }

    @Test
    void getReservationParAnneeUniversitaireEtNomUniversite() throws Exception {
        ajouter("A", 1001);
        ajouter("A", 1002);
        ajouter("C", 1003);
        String aujourdhui = LocalDate.now().toString();

        mockMvc.perform(get("/reservation/reservations-par-annee-et-universite")
                        .param("anneeUniversite", aujourdhui).param("nomUniversite", "ESPRIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].idReservation", containsInAnyOrder("1-A-" + ANNEE, "2-A-" + ANNEE)));

        mockMvc.perform(get("/reservation/reservations-par-annee-et-universite")
                        .param("anneeUniversite", aujourdhui).param("nomUniversite", "UNIV2"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idReservation").value("10-C-" + ANNEE));

        // annee universitaire precedente : aucune reservation
        mockMvc.perform(get("/reservation/reservations-par-annee-et-universite")
                        .param("anneeUniversite", LocalDate.now().minusYears(1).toString())
                        .param("nomUniversite", "ESPRIT"))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void consultationDto_toutesLesReservationsEtParCin_sansObjetsEtudiantNiChambre() throws Exception {
        ajouter("D", 1001);
        ajouter("D", 1002);
        ajouter("A", 1003);

        mockMvc.perform(get("/reservation/retrieve-all-reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].idReservation", containsInAnyOrder("20-D-" + ANNEE, "1-A-" + ANNEE)))
                // pas d'objets Etudiant / Chambre dans la reponse : seulement des champs simples
                .andExpect(jsonPath("$[0].chambre").doesNotExist())
                .andExpect(jsonPath("$[*].etudiants[*]", everyItem(instanceOf(String.class))))
                .andExpect(jsonPath("$[*].etudiants[*].cin").isEmpty());

        mockMvc.perform(get("/reservation/reservations/etudiant/1002"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idReservation").value("20-D-" + ANNEE))
                .andExpect(jsonPath("$[0].anneeUniversitaire").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$[0].estValide").value(true))
                .andExpect(jsonPath("$[0].numeroChambre").value(20))
                .andExpect(jsonPath("$[0].typeChambre").value("DOUBLE"))
                .andExpect(jsonPath("$[0].nomBloc").value("D"))
                .andExpect(jsonPath("$[0].etudiants", contains("Nom1 Prenom1", "Nom2 Prenom2")));

        mockMvc.perform(get("/reservation/reservations/etudiant/999999")).andExpect(status().isNotFound());
    }
}
