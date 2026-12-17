package tn.isamm.gestionpfenour.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.isamm.gestionpfenour.model.Soutenance;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.service.SoutenanceService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

@Controller
public class ResultatController {

    private final SoutenanceService soutenanceService;
    private final UtilisateurService utilisateurService;

    public ResultatController(SoutenanceService soutenanceService, UtilisateurService utilisateurService) {
        this.soutenanceService = soutenanceService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/soutenances/{id}/resultat")
    public String resultat(@PathVariable Long id, Authentication auth, Model model) {
        Utilisateur user = utilisateurService.getParEmail(auth.getName());
        Soutenance s = soutenanceService.getPourConsultation(id, user);
        model.addAttribute("soutenance", s);
        return "resultat";
    }
}
