package tn.esprim.gestionfoyer;

import jakarta.persistence.EntityManager;
import tn.esprim.gestionfoyer.entities.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Jeu de donnees commun :
 *  ESPRIT : foyer "Foyer ESPRIT" -> bloc A (capacite 30) : chambres 1 SIMPLE, 2 DOUBLE, 3 TRIPLE
 *                                -> bloc B (capacite 30) : aucune chambre
 *  UNIV2  : foyer "Foyer UNIV2"  -> bloc C (capacite 100) : chambre 10 SIMPLE
 *                                -> bloc D (capacite 10)  : chambre 20 DOUBLE
 *  Etudiants : cin 1001..1006 (Nom1 Prenom1 ... Nom6 Prenom6)
 */
public class TestData {

    public final Map<String, Long> blocs = new HashMap<>();

    public static TestData create(EntityManager em) {
        TestData data = new TestData();
        Foyer f1 = foyer(em, "Foyer ESPRIT");
        universite(em, "ESPRIT", f1);
        data.blocs.put("A", bloc(em, "A", 30L, f1, new Object[][]{{1L, TypeChambre.SIMPLE}, {2L, TypeChambre.DOUBLE}, {3L, TypeChambre.TRIPLE}}));
        data.blocs.put("B", bloc(em, "B", 30L, f1, new Object[][]{}));

        Foyer f2 = foyer(em, "Foyer UNIV2");
        universite(em, "UNIV2", f2);
        data.blocs.put("C", bloc(em, "C", 100L, f2, new Object[][]{{10L, TypeChambre.SIMPLE}}));
        data.blocs.put("D", bloc(em, "D", 10L, f2, new Object[][]{{20L, TypeChambre.DOUBLE}}));

        for (int i = 1; i <= 6; i++) {
            Etudiant e = new Etudiant();
            e.setNomEt("Nom" + i);
            e.setPrenomEt("Prenom" + i);
            e.setCin(1000L + i);
            e.setEcole("ESPRIT");
            em.persist(e);
        }
        em.flush();
        em.clear();
        return data;
    }

    private static Foyer foyer(EntityManager em, String nom) {
        Foyer f = new Foyer();
        f.setNomFoyer(nom);
        f.setCapaciteFoyer(200L);
        em.persist(f);
        return f;
    }

    private static void universite(EntityManager em, String nom, Foyer foyer) {
        Universite u = new Universite();
        u.setNomUniversite(nom);
        u.setAdresse("Tunis");
        u.setFoyer(foyer);
        em.persist(u);
    }

    private static Long bloc(EntityManager em, String nom, Long capacite, Foyer foyer, Object[][] chambres) {
        Bloc b = new Bloc();
        b.setNomBloc(nom);
        b.setCapaciteBloc(capacite);
        b.setFoyer(foyer);
        em.persist(b);
        for (Object[] ch : chambres) {
            Chambre c = new Chambre();
            c.setNumeroChambre((Long) ch[0]);
            c.setTypeC((TypeChambre) ch[1]);
            c.setBloc(b);
            em.persist(c);
        }
        return b.getIdBloc();
    }
}
