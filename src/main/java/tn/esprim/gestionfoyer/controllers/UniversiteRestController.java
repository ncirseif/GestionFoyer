package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Universite;
import tn.esprim.gestionfoyer.services.IUniversiteService;

import java.util.List;

@Tag(name = "Gestion Universite")
@RestController
@AllArgsConstructor
@RequestMapping("/universite")
public class UniversiteRestController {

    private IUniversiteService universiteService;

    // http://localhost:8089/tpfoyer/universite/retrieve-all-universites
    @Operation(description = "Récupérer tous les universites")
    @GetMapping("/retrieve-all-universites")
    public List<Universite> getUniversites() {
        return universiteService.retrieveAllUniversites();
    }

    // http://localhost:8089/tpfoyer/universite/retrieve-universite/1
    @Operation(description = "Récupérer un universite par son id")
    @GetMapping("/retrieve-universite/{universite-id}")
    public Universite retrieveUniversite(@PathVariable("universite-id") Long id) {
        return universiteService.retrieveUniversite(id);
    }

    // http://localhost:8089/tpfoyer/universite/add-universite
    @Operation(description = "Ajouter un universite")
    @PostMapping("/add-universite")
    public Universite addUniversite(@RequestBody Universite universite) {
        return universiteService.addUniversite(universite);
    }

    // http://localhost:8089/tpfoyer/universite/remove-universite/1
    @Operation(description = "Supprimer un universite")
    @DeleteMapping("/remove-universite/{universite-id}")
    public void removeUniversite(@PathVariable("universite-id") Long id) {
        universiteService.removeUniversite(id);
    }

    // http://localhost:8089/tpfoyer/universite/modify-universite
    @Operation(description = "Modifier un universite")
    @PutMapping("/modify-universite")
    public Universite modifyUniversite(@RequestBody Universite universite) {
        return universiteService.modifyUniversite(universite);
    }

    // http://localhost:8089/tpfoyer/universite/retrieve-universite-by-nom/{nomUniversite}
    @Operation(description = "Récupérer une universite par son nom")
    @GetMapping("/retrieve-universite-by-nom/{nomUniversite}")
    public Universite retrieveNomUniversite(@PathVariable("nomUniversite") String nomUniversite) {
        return universiteService.retrieveNomUniversite(nomUniversite);
    }

    // http://localhost:8089/tpfoyer/universite/affecterFoyerAUniversite/{foyerId}/{nomUniversite}
    @Operation(description = "Affecter un foyer a une universite")
    @PostMapping("/affecterFoyerAUniversite/{foyerId}/{nomUniversite}")
    public Universite affecterFoyerAUniversite(@PathVariable("foyerId") Long foyerId,
                                               @PathVariable("nomUniversite") String nomUniversite) {
        return universiteService.affecterFoyerAUniversite(foyerId, nomUniversite);
    }

    // http://localhost:8089/tpfoyer/universite/desaffecterFoyerAUniversite/{idUniversite}
    @Operation(description = "Desaffecter le foyer d'une universite")
    @PutMapping("/desaffecterFoyerAUniversite/{idUniversite}")
    public Universite desaffecterFoyerAUniversite(@PathVariable("idUniversite") long idUniversite) {
        return universiteService.desaffecterFoyerAUniversite(idUniversite);
    }
}
