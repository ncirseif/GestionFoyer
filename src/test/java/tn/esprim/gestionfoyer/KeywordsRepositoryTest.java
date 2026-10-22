package tn.esprim.gestionfoyer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;
import tn.esprim.gestionfoyer.repositories.EtudiantRepository;

import java.sql.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional // every test is rolled back: nothing stays in the database
class KeywordsRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ChambreRepository chambreRepository;

    @BeforeEach
    void setUp() {
        etudiantRepository.save(etudiant("Ben Ali", 11111111L, "ESPRIT", Date.valueOf("2000-03-15")));
        etudiantRepository.save(etudiant("Trabelsi", 22222222L, "ESPRIT", Date.valueOf("2003-07-01")));
        etudiantRepository.save(etudiant("Jlassi", 33333333L, "INSAT", Date.valueOf("2005-11-20")));
    }

    @Test
    void findByDateNaissanceBetween() {
        List<Etudiant> result = etudiantRepository.findByDateNaissanceBetween(
                Date.valueOf("2001-01-01"), Date.valueOf("2004-12-31"));

        assertTrue(result.stream().anyMatch(e -> e.getCin().equals(22222222L)));
        assertTrue(result.stream().noneMatch(e -> e.getCin().equals(11111111L) || e.getCin().equals(33333333L)));
    }

    @Test
    void findByDateNaissanceGreaterThanAndLessThan() {
        List<Etudiant> after = etudiantRepository.findByDateNaissanceGreaterThan(Date.valueOf("2004-01-01"));
        List<Etudiant> before = etudiantRepository.findByDateNaissanceLessThan(Date.valueOf("2001-01-01"));

        assertTrue(after.stream().anyMatch(e -> e.getCin().equals(33333333L)));
        assertTrue(before.stream().anyMatch(e -> e.getCin().equals(11111111L)));
    }

    @Test
    void findByEcoleAndDateNaissanceGreaterThan() {
        List<Etudiant> result = etudiantRepository.findByEcoleAndDateNaissanceGreaterThan(
                "ESPRIT", Date.valueOf("2002-01-01"));

        assertTrue(result.stream().anyMatch(e -> e.getCin().equals(22222222L)));
        assertTrue(result.stream().noneMatch(e -> e.getCin().equals(33333333L)), "INSAT must be filtered out");
    }

    @Test
    void findByCinAndLike() {
        assertEquals("Jlassi", etudiantRepository.findByCin(33333333L).getNomEt());
        assertTrue(etudiantRepository.findByNomEtLike("%Ali%").stream()
                .anyMatch(e -> e.getCin().equals(11111111L)));
        assertTrue(etudiantRepository.findByEcoleContaining("SPR").stream()
                .anyMatch(e -> e.getCin().equals(22222222L)));
    }

    @Test
    void chambreRepositoryQueriesAreValid() {
        // Spring checks the method names at startup; here we just make sure they run
        assertNotNull(chambreRepository.findByBlocFoyerNomFoyer("Foyer inexistant"));
    }

    private Etudiant etudiant(String nom, Long cin, String ecole, Date dateNaissance) {
        Etudiant e = new Etudiant();
        e.setNomEt(nom);
        e.setCin(cin);
        e.setEcole(ecole);
        e.setDateNaissance(dateNaissance);
        return e;
    }
}
