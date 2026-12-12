package tn.esprim.gestionfoyer.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Reservation implements Serializable {
    // Identifiant fonctionnel : numChambre-nomBloc-anneeUniversitaire (ex : 1-A-2026-2027).
    // Il est donc affecte par le service (pas de @GeneratedValue) ; le CRUD genere un UUID s'il est absent.
    @Id
    private String idReservation;
    private Date anneeUniversitaire;
    private boolean estValide;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @ToString.Exclude
    private Set<Etudiant> etudiants;
}
