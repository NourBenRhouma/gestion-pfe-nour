package tn.isamm.gestionpfenour.model;

public enum Niveau {
    INGENIEUR("Classe terminale ingénieur (monôme)"),
    LICENCE("Classe terminale licence (binôme)");

    private final String label;

    Niveau(String label) { this.label = label; }

    public String getLabel() { return label; }
}
