package tn.esprim.gestionfoyer.services;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprim.gestionfoyer.entities.Bloc;
import tn.esprim.gestionfoyer.entities.Chambre;
import tn.esprim.gestionfoyer.repositories.BlocRepository;
import tn.esprim.gestionfoyer.repositories.ChambreRepository;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BlocServiceImpl implements IBlocService {

    private BlocRepository blocRepository;
    private ChambreRepository chambreRepository;

    @Override
    public List<Bloc> retrieveAllBlocs() {
        return blocRepository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return blocRepository.findById(blocId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bloc not found with id: " + blocId));
    }

    @Override
    public Bloc addBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }

    @Override
    public void removeBloc(Long blocId) {
        blocRepository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return blocRepository.save(bloc);
    }

    @Transactional
    @Override
    public Bloc affecterChambresABloc(List<Long> numChambre, long idBloc) {
        if (numChambre == null || numChambre.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "La liste des numeros de chambres est vide");
        }
        Set<Long> vus = new HashSet<>();
        Set<Long> doublons = numChambre.stream()
                .filter(num -> !vus.add(num))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (!doublons.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Numeros de chambres en double dans la liste : " + doublons);
        }

        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bloc introuvable avec l'id : " + idBloc));
        List<Chambre> chambres = chambreRepository.findByNumeroChambreIn(numChambre);

        Set<Long> numerosTrouves = chambres.stream()
                .map(Chambre::getNumeroChambre)
                .collect(Collectors.toSet());
        List<Long> numerosIntrouvables = numChambre.stream()
                .filter(num -> !numerosTrouves.contains(num))
                .toList();
        if (!numerosIntrouvables.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Chambres introuvables avec les numeros : " + numerosIntrouvables);
        }
        List<String> dejaAffectees = chambres.stream()
                .filter(c -> c.getBloc() != null && !c.getBloc().getIdBloc().equals(bloc.getIdBloc()))
                .map(c -> c.getNumeroChambre() + " (bloc " + c.getBloc().getIdBloc() + ")")
                .toList();
        if (!dejaAffectees.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Chambres deja affectees a un autre bloc : " + dejaAffectees);
        }
        List<Chambre> nouvelles = chambres.stream()
                .filter(c -> c.getBloc() == null)
                .toList();
        if (bloc.getCapaciteBloc() != null) {
            long actuelles = chambreRepository.countByBlocIdBloc(bloc.getIdBloc());
            long placesRestantes = bloc.getCapaciteBloc() - actuelles;
            if (nouvelles.size() > placesRestantes) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Capacite du bloc depassee : capacite = " + bloc.getCapaciteBloc()
                        + ", chambres actuelles = " + actuelles
                        + ", places restantes = " + Math.max(placesRestantes, 0)
                        + ", chambres a ajouter = " + nouvelles.size());
            }
        }

        nouvelles.forEach(chambre -> chambre.setBloc(bloc));
        return bloc;
    }
}
