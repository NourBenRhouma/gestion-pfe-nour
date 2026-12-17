package tn.isamm.gestionpfenour.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SujetForm {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200)
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 2000)
    private String description;

    @NotBlank(message = "Les technologies sont obligatoires")
    private String technologies;

    @NotBlank(message = "L'entreprise d'accueil est obligatoire")
    private String entreprise;

    private String encadrantProfessionnel;


    private String matriculeBinome;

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
    public String getMatriculeBinome() { return matriculeBinome; }
    public void setMatriculeBinome(String matriculeBinome) { this.matriculeBinome = matriculeBinome; }
}
