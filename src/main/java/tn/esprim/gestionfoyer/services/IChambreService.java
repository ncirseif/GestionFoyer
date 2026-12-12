package tn.esprim.gestionfoyer.services;

import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {
    List<Chambre> retrieveAllChambres();
    Chambre retrieveChambre(Long chambreId);
    Chambre addChambre(Chambre c);
    void removeChambre(Long chambreId);
    Chambre modifyChambre(Chambre chambre);

    // Partie 5 : services avances
    List<Chambre> getChambresParNomUniversite(String nomUniversite);
    List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC);       // solution Keywords
    List<Chambre> getChambresParBlocEtTypeJPQL(long idBloc, TypeChambre typeC);   // solution JPQL
    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(String nomUniversite, TypeChambre type);

    // Schedulers
    void listeChambresParBloc();                      // Service 01 : toutes les minutes
    void pourcentageChambreParTypeChambre();          // Service 02 : toutes les 5 minutes
    void nbPlacesDisponibleParChambreAnneeEnCours();  // Service 03 : toutes les 5 minutes
    void chambresNonReserveesToutesUniversites();     // Partie 6 : chambres non reservees cette annee, toutes universites
}
