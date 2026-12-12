package tn.esprim.gestionfoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.services.IBlocService;

import java.util.List;

@Tag(name = "Gestion Bloc")
@RestController
@AllArgsConstructor
@RequestMapping("/bloc")
public class BlocRestController {

    private IBlocService blocService;

    // http://localhost:8089/tpfoyer/bloc/retrieve-all-blocs
    @Operation(description = "Récupérer tous les blocs")
    @GetMapping("/retrieve-all-blocs")
    public List<Bloc> getBlocs() {
        return blocService.retrieveAllBlocs();
    }

    // http://localhost:8089/tpfoyer/bloc/retrieve-bloc/1
    @Operation(description = "Récupérer un bloc par son id")
    @GetMapping("/retrieve-bloc/{bloc-id}")
    public Bloc retrieveBloc(@PathVariable("bloc-id") Long id) {
        return blocService.retrieveBloc(id);
    }

    // http://localhost:8089/tpfoyer/bloc/add-bloc
    @Operation(description = "Ajouter un bloc")
    @PostMapping("/add-bloc")
    public Bloc addBloc(@RequestBody Bloc bloc) {
        return blocService.addBloc(bloc);
    }

    // http://localhost:8089/tpfoyer/bloc/remove-bloc/1
    @Operation(description = "Supprimer un bloc")
    @DeleteMapping("/remove-bloc/{bloc-id}")
    public void removeBloc(@PathVariable("bloc-id") Long id) {
        blocService.removeBloc(id);
    }

    // http://localhost:8089/tpfoyer/bloc/modify-bloc
    @Operation(description = "Modifier un bloc")
    @PutMapping("/modify-bloc")
    public Bloc modifyBloc(@RequestBody Bloc bloc) {
        return blocService.modifyBloc(bloc);
    }

    // http://localhost:8089/tpfoyer/bloc/affecter-chambres-a-bloc/1   body : [101, 102]
    @Operation(description = "Affecter des chambres (par numero de chambre) a un bloc")
    @PutMapping("/affecter-chambres-a-bloc/{bloc-id}")
    public Bloc affecterChambresABloc(@RequestBody List<Long> numChambre,
                                      @PathVariable("bloc-id") long idBloc) {
        return blocService.affecterChambresABloc(numChambre, idBloc);
    }
}
