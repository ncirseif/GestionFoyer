package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Foyer;
import tn.esprim.gestionfoyer.services.IFoyerService;

import java.util.List;

@Tag(name = "Gestion Foyer")
@RestController
@AllArgsConstructor
@RequestMapping("/foyer")
public class FoyerRestController {

    private IFoyerService foyerService;

    // http://localhost:8089/tpfoyer/foyer/retrieve-all-foyers
    @Operation(description = "Récupérer tous les foyers")
    @GetMapping("/retrieve-all-foyers")
    public List<Foyer> getFoyers() {
        return foyerService.retrieveAllFoyers();
    }

    // http://localhost:8089/tpfoyer/foyer/retrieve-foyer/1
    @Operation(description = "Récupérer un foyer par son id")
    @GetMapping("/retrieve-foyer/{foyer-id}")
    public Foyer retrieveFoyer(@PathVariable("foyer-id") Long id) {
        return foyerService.retrieveFoyer(id);
    }

    // http://localhost:8089/tpfoyer/foyer/add-foyer
    @Operation(description = "Ajouter un foyer")
    @PostMapping("/add-foyer")
    public Foyer addFoyer(@RequestBody Foyer foyer) {
        return foyerService.addFoyer(foyer);
    }

    // http://localhost:8089/tpfoyer/foyer/remove-foyer/1
    @Operation(description = "Supprimer un foyer")
    @DeleteMapping("/remove-foyer/{foyer-id}")
    public void removeFoyer(@PathVariable("foyer-id") Long id) {
        foyerService.removeFoyer(id);
    }

    // http://localhost:8089/tpfoyer/foyer/modify-foyer
    @Operation(description = "Modifier un foyer")
    @PutMapping("/modify-foyer")
    public Foyer modifyFoyer(@RequestBody Foyer foyer) {
        return foyerService.modifyFoyer(foyer);
    }

    // http://localhost:8089/tpfoyer/foyer/ajouter-foyer-et-affecter-a-universite/1
    // body : { "nomFoyer": "Foyer A", "capaciteFoyer": 200, "blocs": [ { "nomBloc": "B1", "capaciteBloc": 50 } ] }
    @Operation(description = "Ajouter un foyer avec ses blocs et l'affecter a une universite")
    @PostMapping("/ajouter-foyer-et-affecter-a-universite/{idUniversite}")
    public Foyer ajouterFoyerEtAffecterAUniversite(@RequestBody Foyer foyer,
                                                   @PathVariable("idUniversite") Long idUniversite) {
        return foyerService.ajouterFoyerEtAffecterAUniversite(foyer, idUniversite);
    }
}
