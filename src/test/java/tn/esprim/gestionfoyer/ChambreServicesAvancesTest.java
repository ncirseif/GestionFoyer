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
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.services.IChambreService;
import tn.esprim.gestionfoyer.services.IReservationService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Partie 5 (chambres par bloc et type, chambres non reservees) + schedulers (captures d'ecran) + Partie 6. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ExtendWith(OutputCaptureExtension.class)
class ChambreServicesAvancesTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    EntityManager em;
    @Autowired
    IChambreService chambreService;
    @Autowired
    IReservationService reservationService;

    TestData data;

    @BeforeEach
    void setUp() {
        data = TestData.create(em);
    }

    @Test
    void getChambresParBlocEtType_keywordsEtJpqlDonnentLeMemeResultat() throws Exception {
        long idA = data.blocs.get("A");
        for (TypeChambre type : TypeChambre.values()) {
            assertThat(chambreService.getChambresParBlocEtTypeJPQL(idA, type))
                    .extracting(Chambre::getIdChambre)
                    .containsExactlyInAnyOrderElementsOf(
                            chambreService.getChambresParBlocEtType(idA, type).stream().map(Chambre::getIdChambre).toList());
        }
        mockMvc.perform(get("/chambre/chambres-par-bloc-et-type/" + idA + "/DOUBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].numeroChambre", contains(2)));
        mockMvc.perform(get("/chambre/chambres-par-bloc-et-type-jpql/" + idA + "/DOUBLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].numeroChambre", contains(2)));
        mockMvc.perform(get("/chambre/chambres-par-bloc-et-type/" + idA + "/QUADRUPLE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getChambresNonReserveParNomUniversiteEtTypeChambre() throws Exception {
        mockMvc.perform(get("/chambre/chambres-non-reservees/ESPRIT/SIMPLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].numeroChambre", contains(1)));

        reservationService.ajouterReservation(data.blocs.get("A"), 1001L); // chambre 1 reservee
        em.flush();
        em.clear();

        mockMvc.perform(get("/chambre/chambres-non-reservees/ESPRIT/SIMPLE"))
                .andExpect(jsonPath("$", hasSize(0)));
        mockMvc.perform(get("/chambre/chambres-non-reservees/ESPRIT/DOUBLE"))
                .andExpect(jsonPath("$[*].numeroChambre", contains(2)));
        // une chambre d'une autre universite n'apparait pas
        mockMvc.perform(get("/chambre/chambres-non-reservees/UNIV2/SIMPLE"))
                .andExpect(jsonPath("$[*].numeroChambre", contains(10)));
        mockMvc.perform(get("/chambre/chambres-non-reservees/INCONNUE/SIMPLE"))
                .andExpect(status().isNotFound());
    }

    @Test
    void scheduler01_listeChambresParBloc(CapturedOutput output) {
        chambreService.listeChambresParBloc();
        assertThat(output.getOut())
                .contains("Bloc => A ayant une capacité 30")
                .contains("La liste des chambres pour ce bloc:")
                .contains("NumChambre: 1 type: SIMPLE")
                .contains("NumChambre: 2 type: DOUBLE")
                .contains("NumChambre: 3 type: TRIPLE")
                .contains("Bloc => B ayant une capacité 30")
                .contains("Pas de chambre disponible dans ce bloc")
                .contains("********************");
    }

    @Test
    void scheduler02_pourcentageChambreParTypeChambre(CapturedOutput output) {
        // 5 chambres : SIMPLE (1, 10), DOUBLE (2, 20), TRIPLE (3)
        chambreService.pourcentageChambreParTypeChambre();
        assertThat(output.getOut())
                .contains("Nombre total des chambre: 5")
                .contains("Le pourcentage des chambres pour le type SIMPLE est égale à 40.0")
                .contains("Le pourcentage des chambres pour le type DOUBLE est égale à 40.0")
                .contains("Le pourcentage des chambres pour le type TRIPLE est égale à 20.0");
    }

    @Test
    void scheduler03_nbPlacesDisponibleParChambreAnneeEnCours(CapturedOutput output) {
        reservationService.ajouterReservation(data.blocs.get("A"), 1001L); // chambre 1 SIMPLE complete
        reservationService.ajouterReservation(data.blocs.get("D"), 1002L); // chambre 20 DOUBLE : 1 place
        em.flush();
        em.clear();
        chambreService.nbPlacesDisponibleParChambreAnneeEnCours();
        assertThat(output.getOut())
                .contains("La chambre SIMPLE 1 est complete")
                .contains("Le nombre de place disponible pour la chambre DOUBLE 2 est 2")
                .contains("Le nombre de place disponible pour la chambre TRIPLE 3 est 3")
                .contains("Le nombre de place disponible pour la chambre SIMPLE 10 est 1")
                .contains("Le nombre de place disponible pour la chambre DOUBLE 20 est 1");
    }

    @Test
    void partie6_chambresNonReserveesToutesUniversites(CapturedOutput output) {
        reservationService.ajouterReservation(data.blocs.get("A"), 1001L);
        em.flush();
        em.clear();
        chambreService.chambresNonReserveesToutesUniversites();
        assertThat(output.getOut())
                .contains("Universite => ESPRIT : 2 chambre(s) non reservee(s)")
                .contains("Universite => UNIV2 : 2 chambre(s) non reservee(s)")
                .contains("NumChambre: 2 type: DOUBLE bloc: A")
                .contains("NumChambre: 20 type: DOUBLE bloc: D");
    }
}
