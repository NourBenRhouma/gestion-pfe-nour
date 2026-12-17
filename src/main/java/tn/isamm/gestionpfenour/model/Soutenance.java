package tn.isamm.gestionpfenour.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Soutenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_soutenance")
    private LocalDate date;

    @Column(name = "heure_soutenance")
    private LocalTime heure;

    private String salle;

    private Double note;
    private String mention;

    @Column(length = 1000)
    private String remarques;

    @OneToOne
    @JoinColumn(name = "sujet_id", unique = true)
    private SujetPFE sujet;

    @ManyToOne
    @JoinColumn(name = "encadrant_id")
    private Utilisateur encadrant;

    @ManyToOne
    @JoinColumn(name = "president_id")
    private Utilisateur president;

    @ManyToOne
    @JoinColumn(name = "rapporteur_id")
    private Utilisateur rapporteur;

    @ManyToOne
    @JoinColumn(name = "autre_membre_id")
    private Utilisateur autreMembre;

    public Soutenance() {}

    public List<Utilisateur> getMembres() {
        List<Utilisateur> membres = new ArrayList<>();
        if (encadrant != null) membres.add(encadrant);
        if (president != null) membres.add(president);
        if (rapporteur != null) membres.add(rapporteur);
        if (autreMembre != null) membres.add(autreMembre);
        return membres;
    }

    public boolean estMembre(Utilisateur u) {
        if (u == null || u.getId() == null) return false;
        return getMembres().stream().anyMatch(m -> u.getId().equals(m.getId()));
    }

    public String roleDe(Utilisateur u) {
        if (u == null || u.getId() == null) return "-";
        if (encadrant != null && u.getId().equals(encadrant.getId())) return "Encadrant";
        if (president != null && u.getId().equals(president.getId())) return "Président";
        if (rapporteur != null && u.getId().equals(rapporteur.getId())) return "Rapporteur";
        if (autreMembre != null && u.getId().equals(autreMembre.getId())) return "Membre";
        return "-";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getHeure() { return heure; }
    public void setHeure(LocalTime heure) { this.heure = heure; }
    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }
    public Double getNote() { return note; }
    public void setNote(Double note) { this.note = note; }
    public String getMention() { return mention; }
    public void setMention(String mention) { this.mention = mention; }
    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
    public SujetPFE getSujet() { return sujet; }
    public void setSujet(SujetPFE sujet) { this.sujet = sujet; }
    public Utilisateur getEncadrant() { return encadrant; }
    public void setEncadrant(Utilisateur encadrant) { this.encadrant = encadrant; }
    public Utilisateur getPresident() { return president; }
    public void setPresident(Utilisateur president) { this.president = president; }
    public Utilisateur getRapporteur() { return rapporteur; }
    public void setRapporteur(Utilisateur rapporteur) { this.rapporteur = rapporteur; }
    public Utilisateur getAutreMembre() { return autreMembre; }
    public void setAutreMembre(Utilisateur autreMembre) { this.autreMembre = autreMembre; }
}
