package tn.isamm.gestionpfenour.dto;

import jakarta.validation.constraints.*;
import tn.isamm.gestionpfenour.model.Niveau;

public class InscriptionForm {

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Au moins 6 caractères")
    private String motDePasse;

    @NotBlank(message = "Veuillez confirmer le mot de passe")
    private String confirmation;

    @NotBlank(message = "La filière est obligatoire")
    private String filiere;

    @NotNull(message = "Le niveau est obligatoire")
    private Niveau niveau;

    @NotBlank(message = "Le matricule est obligatoire")
    @Size(max = 30)
    private String matricule;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getConfirmation() { return confirmation; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String filiere) { this.filiere = filiere; }
    public Niveau getNiveau() { return niveau; }
    public void setNiveau(Niveau niveau) { this.niveau = niveau; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }
}
