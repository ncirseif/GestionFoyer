package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprim.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprim.gestionfoyer.entities.Etudiant;
import tn.esprim.gestionfoyer.services.IEtudiantService;

import java.util.List;

@Tag(name = "Gestion Etudiant")
@RestController
@AllArgsConstructor
@RequestMapping("/etudiant")
public class EtudiantRestController {

    private IEtudiantService etudiantService;

    // http://localhost:8089/tpfoyer/etudiant/retrieve-all-etudiants
    @Operation(description = "Récupérer tous les etudiants")
    @GetMapping("/retrieve-all-etudiants")
    public List<Etudiant> getEtudiants() {
        return etudiantService.retrieveAllEtudiants();
    }

    // http://localhost:8089/tpfoyer/etudiant/retrieve-etudiant/1
    @Operation(description = "Récupérer un etudiant par son id (DTO : sans cin ni date de naissance)")
    @GetMapping("/retrieve-etudiant/{etudiant-id}")
    public EtudiantResponseDto retrieveEtudiant(@PathVariable("etudiant-id") Long id) {
        return etudiantService.retrieveEtudiant(id);
    }

    // http://localhost:8089/tpfoyer/etudiant/add-etudiant
    // body : {"nomEt":"BenAli","prenomEt":"Sami","cin":12345678,"ecole":"ESPRIM","dateNaissance":"2003-05-14"}
    @Operation(description = "Ajouter un etudiant (DTO valide avec @Valid)")
    @PostMapping("/add-etudiant")
    @ResponseStatus(HttpStatus.CREATED)
    public EtudiantResponseDto addEtudiant(@Valid @RequestBody EtudiantRequestDto dto) {
        return etudiantService.addEtudiant(dto);
    }

    // http://localhost:8089/tpfoyer/etudiant/add-etudiants   body : [ {...}, {...} ]
    @Operation(description = "Ajouter une liste d'etudiants")
    @PostMapping("/add-etudiants")
    public List<Etudiant> addEtudiants(@RequestBody List<Etudiant> etudiants) {
        return etudiantService.addEtudiants(etudiants);
    }

    // http://localhost:8089/tpfoyer/etudiant/remove-etudiant/1
    @Operation(description = "Supprimer un etudiant")
    @DeleteMapping("/remove-etudiant/{etudiant-id}")
    public void removeEtudiant(@PathVariable("etudiant-id") Long id) {
        etudiantService.removeEtudiant(id);
    }

    // http://localhost:8089/tpfoyer/etudiant/modify-etudiant
    @Operation(description = "Modifier un etudiant")
    @PutMapping("/modify-etudiant")
    public Etudiant modifyEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.modifyEtudiant(etudiant);
    }
}
