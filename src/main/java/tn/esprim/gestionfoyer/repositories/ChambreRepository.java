package tn.esprim.gestionfoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {

    List<Chambre> findByTypeC(TypeChambre typeC);

    long countByTypeC(TypeChambre typeC);

    List<Chambre> findByBlocIdBloc(Long idBloc);

    List<Chambre> findByBlocIdBlocOrderByNumeroChambreAsc(Long idBloc);

    List<Chambre> findByBlocFoyerNomFoyer(String nomFoyer);

    // getChambresParBlocEtType - solution 1 : Keywords
    List<Chambre> findByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC);

    // getChambresParBlocEtType - solution 2 : JPQL
    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> trouverChambresParBlocEtTypeJPQL(@Param("idBloc") Long idBloc,
                                                   @Param("typeC") TypeChambre typeC);

    List<Chambre> findByNumeroChambreIn(List<Long> numerosChambre);

    long countByBlocIdBloc(Long idBloc);

    // La chambre qui porte une reservation donnee
    Optional<Chambre> findByReservationsIdReservation(String idReservation);

    @Query("SELECT c " +
           "FROM Chambre c " +
           "WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    List<Chambre> trouverChambreParNomUniversite(
            @Param("nom") String nomUniversite);

    // Nombre d'etudiants ayant une reservation valide dans une chambre sur une annee universitaire
    @Query("SELECT COUNT(e) FROM Chambre c JOIN c.reservations r JOIN r.etudiants e " +
           "WHERE c.idChambre = :idChambre AND r.estValide = true " +
           "AND r.anneeUniversitaire >= :debut AND r.anneeUniversitaire < :fin")
    long countEtudiantsReservesParPeriode(@Param("idChambre") Long idChambre,
                                          @Param("debut") Date debut,
                                          @Param("fin") Date fin);

    // Chambres d'une universite (type optionnel) sans aucune reservation valide sur l'annee universitaire
    @Query("SELECT c FROM Chambre c " +
           "WHERE c.bloc.foyer.universite.nomUniversite = :nom " +
           "AND (:typeC IS NULL OR c.typeC = :typeC) " +
           "AND NOT EXISTS (SELECT r FROM Chambre c2 JOIN c2.reservations r " +
           "                WHERE c2 = c AND r.estValide = true " +
           "                AND r.anneeUniversitaire >= :debut AND r.anneeUniversitaire < :fin)")
    List<Chambre> trouverChambresNonReservees(@Param("nom") String nomUniversite,
                                              @Param("typeC") TypeChambre typeC,
                                              @Param("debut") Date debut,
                                              @Param("fin") Date fin);
}
