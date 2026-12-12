package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.entities.TypeChambre;
import tn.esprim.gestionfoyer.services.IChambreService;

import java.util.List;

@Tag(name = "Gestion Chambre")
@RestController
@AllArgsConstructor
@RequestMapping("/chambre")
public class ChambreRestController {

    private IChambreService chambreService;

    // http://localhost:8089/tpfoyer/chambre/retrieve-all-chambres
    @Operation(description = "Récupérer toutes les chambres")
    @GetMapping("/retrieve-all-chambres")
    public List<Chambre> getChambres() {
        List<Chambre> listChambres = chambreService.retrieveAllChambres();
        return listChambres;
    }

    // http://localhost:8089/tpfoyer/chambre/retrieve-chambre/8
    @Operation(description = "Récupérer une chambre par son id")
    @GetMapping("/retrieve-chambre/{chambre-id}")
    public Chambre retrieveChambre(@PathVariable("chambre-id") Long chId) {
        Chambre chambre = chambreService.retrieveChambre(chId);
        return chambre;
    }

    // http://localhost:8089/tpfoyer/chambre/add-chambre
    @Operation(description = "Ajouter une chambre")
    @PostMapping("/add-chambre")
    public Chambre addChambre(@RequestBody Chambre c) {
        Chambre chambre = chambreService.addChambre(c);
        return chambre;
    }

    // http://localhost:8089/tpfoyer/chambre/remove-chambre/{chambre-id}
    @Operation(description = "Supprimer une chambre")
    @DeleteMapping("/remove-chambre/{chambre-id}")
    public void removeChambre(@PathVariable("chambre-id") Long chId) {
        chambreService.removeChambre(chId);
    }

    // http://localhost:8089/tpfoyer/chambre/modify-chambre
    @Operation(description = "Modifier une chambre")
    @PutMapping("/modify-chambre")
    public Chambre modifyChambre(@RequestBody Chambre c) {
        Chambre chambre = chambreService.modifyChambre(c);
        return chambre;
    }

    // http://localhost:8089/tpfoyer/chambre/chambres-par-nom-universite/ESPRIT
    @Operation(description = "Récupérer les chambres d'une université par son nom")
    @GetMapping("/chambres-par-nom-universite/{nomUniversite}")
    public List<Chambre> getChambresParNomUniversite(@PathVariable("nomUniversite") String nomUniversite) {
        return chambreService.getChambresParNomUniversite(nomUniversite);
    }

    // http://localhost:8089/tpfoyer/chambre/chambres-par-bloc-et-type/1/SIMPLE
    @Operation(description = "Chambres d'un bloc selon leur type (solution Keywords)")
    @GetMapping("/chambres-par-bloc-et-type/{idBloc}/{typeC}")
    public List<Chambre> getChambresParBlocEtType(@PathVariable("idBloc") long idBloc,
                                                  @PathVariable("typeC") TypeChambre typeC) {
        return chambreService.getChambresParBlocEtType(idBloc, typeC);
    }

    // http://localhost:8089/tpfoyer/chambre/chambres-par-bloc-et-type-jpql/1/SIMPLE
    @Operation(description = "Chambres d'un bloc selon leur type (solution JPQL)")
    @GetMapping("/chambres-par-bloc-et-type-jpql/{idBloc}/{typeC}")
    public List<Chambre> getChambresParBlocEtTypeJPQL(@PathVariable("idBloc") long idBloc,
                                                      @PathVariable("typeC") TypeChambre typeC) {
        return chambreService.getChambresParBlocEtTypeJPQL(idBloc, typeC);
    }

    // http://localhost:8089/tpfoyer/chambre/chambres-non-reservees/ESPRIT/SIMPLE
    @Operation(description = "Chambres non reservees (annee universitaire en cours) d'une universite par type")
    @GetMapping("/chambres-non-reservees/{nomUniversite}/{typeC}")
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            @PathVariable("nomUniversite") String nomUniversite,
            @PathVariable("typeC") TypeChambre type) {
        return chambreService.getChambresNonReserveParNomUniversiteEtTypeChambre(nomUniversite, type);
    }
}
