package tn.isamm.gestionpfenour.model;

import jakarta.persistence.*;

@Entity
public class SujetPFE {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Column(length = 2000)
    private String description;

    private String technologies;
    private String entreprise;
    private String encadrantProfessionnel;

    @Enumerated(EnumType.STRING)
    private StatutPfe statut;

    private String anneeUniversitaire;
    private boolean binomeConfirme;

    /** Verrou optimiste : évite que deux enseignants choisissent le même sujet en même temps. */
    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name = "etudiant_id")
    private Utilisateur etudiant;

    @ManyToOne
    @JoinColumn(name = "etudiant2_id")
    private Utilisateur etudiant2;

    @ManyToOne
    @JoinColumn(name = "encadrant_id")
    private Utilisateur encadrant;

    public SujetPFE() {}

    public String getEtudiantsNoms() {
        return etudiant2 == null ? etudiant.getNom() : etudiant.getNom() + " & " + etudiant2.getNom();
    }

    public boolean impliqueEtudiant(Utilisateur u) {
        if (u == null || u.getId() == null) return false;
        return (etudiant != null && u.getId().equals(etudiant.getId()))
                || (etudiant2 != null && u.getId().equals(etudiant2.getId()));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }
    public String getEntreprise() { return entreprise; }
    public void setEntreprise(String entreprise) { this.entreprise = entreprise; }
    public String getEncadrantProfessionnel() { return encadrantProfessionnel; }
    public void setEncadrantProfessionnel(String v) { this.encadrantProfessionnel = v; }
    public StatutPfe getStatut() { return statut; }
    public void setStatut(StatutPfe statut) { this.statut = statut; }
    public String getAnneeUniversitaire() { return anneeUniversitaire; }
    public void setAnneeUniversitaire(String a) { this.anneeUniversitaire = a; }
    public boolean isBinomeConfirme() { return binomeConfirme; }
    public void setBinomeConfirme(boolean b) { this.binomeConfirme = b; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public Utilisateur getEtudiant() { return etudiant; }
    public void setEtudiant(Utilisateur etudiant) { this.etudiant = etudiant; }
    public Utilisateur getEtudiant2() { return etudiant2; }
    public void setEtudiant2(Utilisateur etudiant2) { this.etudiant2 = etudiant2; }
    public Utilisateur getEncadrant() { return encadrant; }
    public void setEncadrant(Utilisateur encadrant) { this.encadrant = encadrant; }
}
