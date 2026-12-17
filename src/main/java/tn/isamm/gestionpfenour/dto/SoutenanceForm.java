package tn.isamm.gestionpfenour.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class SoutenanceForm {

    @NotNull(message = "Choisissez un sujet")
    private Long sujetId;

    @NotNull(message = "La date est obligatoire")
    @FutureOrPresent(message = "La date ne peut pas être dans le passé")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date;

    @NotNull(message = "L'heure est obligatoire")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime heure;

    @NotBlank(message = "La salle est obligatoire")
    private String salle;

    @NotNull(message = "Choisissez un président")
    private Long presidentId;

    @NotNull(message = "Choisissez un rapporteur")
    private Long rapporteurId;

    private Long autreMembreId;

    public Long getSujetId() { return sujetId; }
    public void setSujetId(Long sujetId) { this.sujetId = sujetId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getHeure() { return heure; }
    public void setHeure(LocalTime heure) { this.heure = heure; }
    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }
    public Long getPresidentId() { return presidentId; }
    public void setPresidentId(Long presidentId) { this.presidentId = presidentId; }
    public Long getRapporteurId() { return rapporteurId; }
    public void setRapporteurId(Long rapporteurId) { this.rapporteurId = rapporteurId; }
    public Long getAutreMembreId() { return autreMembreId; }
    public void setAutreMembreId(Long autreMembreId) { this.autreMembreId = autreMembreId; }
}
