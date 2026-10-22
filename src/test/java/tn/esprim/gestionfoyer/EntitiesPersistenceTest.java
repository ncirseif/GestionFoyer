package tn.esprim.gestionfoyer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.metamodel.EntityType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.gestionfoyer.entities.*;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional // every test is rolled back: nothing stays in the database
class EntitiesPersistenceTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void allEntitiesAreMapped() {
        Set<String> entities = em.getMetamodel().getEntities().stream()
                .map(EntityType::getName)
                .collect(Collectors.toSet());

        assertTrue(entities.containsAll(Set.of(
                "Chambre", "Foyer", "Bloc", "Universite", "Etudiant", "Reservation")),
                "Entities found: " + entities);
    }

    @Test
    void allTablesExistInDatabase() {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT LOWER(table_name) FROM information_schema.tables WHERE table_schema = DATABASE()",
                String.class);

        // 6 entity tables + 2 join tables (Chambre->Reservation unidirectional, Reservation<->Etudiant)
        assertTrue(tables.containsAll(List.of(
                "chambre", "foyer", "bloc", "universite", "etudiant", "reservation",
                "chambre_reservations", "reservation_etudiants")),
                "Tables found: " + tables);
    }

    @Test
    void foyerIsSavedAndReloaded() {
        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer Ghazela");
        foyer.setCapaciteFoyer(500L);
        em.persist(foyer);
        em.flush();
        em.clear();

        assertNotNull(foyer.getIdFoyer(), "IDENTITY should generate the id");
        Foyer found = em.find(Foyer.class, foyer.getIdFoyer());
        assertEquals("Foyer Ghazela", found.getNomFoyer());
        assertEquals(500L, found.getCapaciteFoyer());
    }

    @Test
    void etudiantIsSavedAndReloaded() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNomEt("Ben Ali");
        etudiant.setPrenomEt("Sami");
        etudiant.setCin(12345678L);
        etudiant.setEcole("ESPRIT");
        etudiant.setDateNaissance(new Date());
        em.persist(etudiant);
        em.flush();
        em.clear();

        Etudiant found = em.find(Etudiant.class, etudiant.getIdEtudiant());
        assertEquals("Ben Ali", found.getNomEt());
        assertEquals(12345678L, found.getCin());
        assertNotNull(found.getDateNaissance());
    }

    @Test
    void reservationIsSavedWithManualStringId() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation("RES-TEST-001");
        reservation.setAnneeUniversitaire(new Date());
        reservation.setEstValide(true);
        em.persist(reservation);
        em.flush();
        em.clear();

        Reservation found = em.find(Reservation.class, "RES-TEST-001");
        assertNotNull(found);
        assertTrue(found.isEstValide());
    }

    @Test
    void universiteFoyerBlocChambreChainIsLinked() {
        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer A");
        em.persist(foyer);

        Universite universite = new Universite();
        universite.setNomUniversite("ESPRIT");
        universite.setFoyer(foyer);
        em.persist(universite);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("Bloc A");
        bloc.setFoyer(foyer);
        em.persist(bloc);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(101L);
        chambre.setTypeC(TypeChambre.DOUBLE);
        chambre.setBloc(bloc);
        em.persist(chambre);

        em.flush();
        em.clear();

        // Owning sides (foreign keys) were written...
        Chambre c = em.find(Chambre.class, chambre.getIdChambre());
        assertEquals("Bloc A", c.getBloc().getNomBloc());
        assertEquals("Foyer A", c.getBloc().getFoyer().getNomFoyer());

        // ...and the mappedBy sides read them back
        Foyer f = em.find(Foyer.class, foyer.getIdFoyer());
        assertEquals("ESPRIT", f.getUniversite().getNomUniversite());
        assertEquals(1, f.getBlocs().size());
        assertEquals(1, f.getBlocs().iterator().next().getChambres().size());
    }

    @Test
    void chambreReservationEtudiantAreLinked() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNomEt("Trabelsi");
        em.persist(etudiant);

        Reservation reservation = new Reservation();
        reservation.setIdReservation("RES-TEST-002");
        reservation.setEstValide(true);
        reservation.setEtudiants(new HashSet<>(Set.of(etudiant)));
        em.persist(reservation);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(202L);
        chambre.setReservations(new HashSet<>(Set.of(reservation)));
        em.persist(chambre);

        em.flush();
        em.clear();

        Chambre c = em.find(Chambre.class, chambre.getIdChambre());
        assertEquals(1, c.getReservations().size());

        Etudiant e = em.find(Etudiant.class, etudiant.getIdEtudiant());
        assertEquals("RES-TEST-002", e.getReservations().iterator().next().getIdReservation());
    }

    @Test
    void persistingUniversiteCascadesToFoyer() {
        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer Cascade");

        Universite universite = new Universite();
        universite.setNomUniversite("ESPRIT");
        universite.setFoyer(foyer);
        em.persist(universite); // foyer is NOT persisted explicitly
        em.flush();
        em.clear();

        assertNotNull(foyer.getIdFoyer(), "CascadeType.ALL should persist the foyer");
        Universite u = em.find(Universite.class, universite.getIdUniversite());
        assertEquals("Foyer Cascade", u.getFoyer().getNomFoyer());
    }

    @Test
    void persistingFoyerCascadesToBlocsAndChambres() {
        Foyer foyer = new Foyer();
        foyer.setNomFoyer("Foyer B");

        Bloc bloc = new Bloc();
        bloc.setNomBloc("Bloc B");
        bloc.setFoyer(foyer);
        foyer.setBlocs(new HashSet<>(Set.of(bloc)));

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(303L);
        chambre.setBloc(bloc);
        bloc.setChambres(new HashSet<>(Set.of(chambre)));

        em.persist(foyer); // bloc and chambre are NOT persisted explicitly
        em.flush();
        em.clear();

        assertNotNull(bloc.getIdBloc(), "PERSIST should cascade Foyer -> Bloc");
        assertNotNull(chambre.getIdChambre(), "PERSIST should cascade Bloc -> Chambre");
        Chambre c = em.find(Chambre.class, chambre.getIdChambre());
        assertEquals("Foyer B", c.getBloc().getFoyer().getNomFoyer());
    }

    @Test
    void reservationCascadesToNewEtudiants() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNomEt("Nouveau");

        Reservation reservation = new Reservation();
        reservation.setIdReservation("RES-TEST-003");
        reservation.setEtudiants(new HashSet<>(Set.of(etudiant)));
        em.persist(reservation); // etudiant is NOT persisted explicitly
        em.flush();

        assertNotNull(etudiant.getIdEtudiant(), "PERSIST should cascade Reservation -> Etudiant");
    }

    @Test
    void removingReservationDoesNotDeleteEtudiant() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNomEt("Partage");
        em.persist(etudiant);

        Reservation reservation = new Reservation();
        reservation.setIdReservation("RES-TEST-004");
        reservation.setEtudiants(new HashSet<>(Set.of(etudiant)));
        em.persist(reservation);
        em.flush();

        em.remove(reservation);
        em.flush();
        em.clear();

        assertNull(em.find(Reservation.class, "RES-TEST-004"));
        assertNotNull(em.find(Etudiant.class, etudiant.getIdEtudiant()),
                "No REMOVE cascade on ManyToMany: the student must survive");
    }

    @Test
    void chambreRemovesOrphanReservations() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation("RES-TEST-005");

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(404L);
        chambre.setReservations(new HashSet<>(Set.of(reservation)));
        em.persist(chambre); // reservation persisted by CascadeType.ALL
        em.flush();

        assertNotNull(em.find(Reservation.class, "RES-TEST-005"));

        chambre.getReservations().clear(); // orphanRemoval deletes it
        em.flush();
        em.clear();

        assertNull(em.find(Reservation.class, "RES-TEST-005"));
    }
}
