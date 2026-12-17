package tn.isamm.gestionpfenour.model;


public enum StatutPfe {
    DEPOSE("Déposé"),
    VALIDE("Validé"),
    ENCADRE("Encadré"),
    SOUTENANCE_PLANIFIEE("Soutenance planifiée"),
    SOUTENU("Soutenu");

    private final String label;

    StatutPfe(String label) { this.label = label; }

    public String getLabel() { return label; }

    public boolean peutPasserA(StatutPfe cible) {
        return switch (this) {
            case DEPOSE -> cible == VALIDE;
            case VALIDE -> cible == ENCADRE;
            case ENCADRE -> cible == SOUTENANCE_PLANIFIEE || cible == VALIDE;
            case SOUTENANCE_PLANIFIEE -> cible == SOUTENU;
            case SOUTENU -> false;
        };
    }
}
