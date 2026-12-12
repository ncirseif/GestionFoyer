package tn.esprim.gestionfoyer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.repositories.EtudiantRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Workshop DTO - Scenario 1 (+ Spring Validators) : tableau "Resultats attendus". */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EtudiantDtoValidationTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    EtudiantRepository etudiantRepository;

    private String ajouter(String body, int statusAttendu) throws Exception {
        return mockMvc.perform(post("/etudiant/add-etudiant")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(statusAttendu))
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void ajoutComplet_retourne201SansCinNiDateNaissance() throws Exception {
        mockMvc.perform(post("/etudiant/add-etudiant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomEt\":\"BenAli\",\"prenomEt\":\"Sami\",\"cin\":12345678,\"ecole\":\"ESPRIM\",\"dateNaissance\":\"2003-05-14\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idEtudiant").isNumber())
                .andExpect(jsonPath("$.nomEt").value("BenAli"))
                .andExpect(jsonPath("$.prenomEt").value("Sami"))
                .andExpect(jsonPath("$.ecole").value("ESPRIM"))
                .andExpect(jsonPath("$.cin").doesNotExist())
                .andExpect(jsonPath("$.dateNaissance").doesNotExist());
        // la date est bien enregistree en base meme si elle ne sort pas de l'API
        assertThat(etudiantRepository.findByCin(12345678L).getDateNaissance()).isNotNull();
    }

    @Test
    void sansEcoleNiDate_retourne201EcoleNull() throws Exception {
        mockMvc.perform(post("/etudiant/add-etudiant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomEt\":\"Trabelsi\",\"prenomEt\":\"Ines\",\"cin\":87654321}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ecole").value(nullValue()));
    }

    @Test
    void sansNom_retourne400EtAucunEtudiantCree() throws Exception {
        long avant = etudiantRepository.count();
        mockMvc.perform(post("/etudiant/add-etudiant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"prenomEt\":\"Ines\",\"cin\":87654321}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nomEt").value("Le nom est obligatoire"));
        assertThat(etudiantRepository.count()).isEqualTo(avant);
    }

    @Test
    void cinNegatifEtDateFuture_retourne400AvecMessages() throws Exception {
        mockMvc.perform(post("/etudiant/add-etudiant").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomEt\":\"A\",\"prenomEt\":\"B\",\"cin\":-5,\"dateNaissance\":\"2999-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.cin").value("Le CIN doit être un nombre positif"))
                .andExpect(jsonPath("$.dateNaissance").value("La date de naissance doit être dans le passé"));
    }

    @Test
    void consultation_retourne200SansCinNiDateNaissance() throws Exception {
        String json = ajouter("{\"nomEt\":\"BenAli\",\"prenomEt\":\"Sami\",\"cin\":12345678,\"ecole\":\"ESPRIM\",\"dateNaissance\":\"2003-05-14\"}", 201);
        Long id = etudiantRepository.findByCin(12345678L).getIdEtudiant();
        assertThat(json).contains("\"idEtudiant\":" + id);
        mockMvc.perform(get("/etudiant/retrieve-etudiant/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomEt").value("BenAli"))
                .andExpect(jsonPath("$.cin").doesNotExist())
                .andExpect(jsonPath("$.dateNaissance").doesNotExist());
    }

    @Test
    void addEtudiants_ajouteUneListe() throws Exception {
        long avant = etudiantRepository.count();
        mockMvc.perform(post("/etudiant/add-etudiants").contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"nomEt\":\"A\",\"prenomEt\":\"B\",\"cin\":111},{\"nomEt\":\"C\",\"prenomEt\":\"D\",\"cin\":222}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idEtudiant").isNumber())
                .andExpect(jsonPath("$[1].nomEt").value("C"));
        assertThat(etudiantRepository.count()).isEqualTo(avant + 2);
    }

    @Test
    void consultationIdInconnu_retourne404() throws Exception {
        mockMvc.perform(get("/etudiant/retrieve-etudiant/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Etudiant introuvable : 999999"));
    }
}
