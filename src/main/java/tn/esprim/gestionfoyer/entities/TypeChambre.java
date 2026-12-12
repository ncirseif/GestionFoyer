package tn.esprim.gestionfoyer.entities;

public enum TypeChambre {
    SIMPLE(1), DOUBLE(2), TRIPLE(3);

    // Nombre maximal d'etudiants dans une chambre de ce type
    private final int capacite;

    TypeChambre(int capacite) {
        this.capacite = capacite;
    }

    public int getCapacite() {
        return capacite;
    }
}
