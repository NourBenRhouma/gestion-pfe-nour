package tn.isamm.gestionpfenour.dto;

import jakarta.validation.constraints.*;
import tn.isamm.gestionpfenour.model.Role;


public class UtilisateurAdminForm {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Au moins 6 caractères")
    private String motDePasse;

    @NotNull(message = "Le rôle est obligatoire")
    private Role role = Role.ENSEIGNANT;

    @Min(value = 0, message = "Le quota ne peut pas être négatif")
    private Integer quotaMax;

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public Integer getQuotaMax() { return quotaMax; }
    public void setQuotaMax(Integer quotaMax) { this.quotaMax = quotaMax; }
}
