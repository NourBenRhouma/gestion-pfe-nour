package tn.isamm.gestionpfenour.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ResultatForm {

    @NotNull
    private Long soutenanceId;

    @NotNull(message = "La note est obligatoire")
    @DecimalMin(value = "0.0", message = "La note doit être comprise entre 0 et 20")
    @DecimalMax(value = "20.0", message = "La note doit être comprise entre 0 et 20")
    private Double note;

    @Size(max = 1000, message = "1000 caractères maximum")
    private String remarques;

    public Long getSoutenanceId() { return soutenanceId; }
    public void setSoutenanceId(Long soutenanceId) { this.soutenanceId = soutenanceId; }
    public Double getNote() { return note; }
    public void setNote(Double note) { this.note = note; }
    public String getRemarques() { return remarques; }
    public void setRemarques(String remarques) { this.remarques = remarques; }
}
