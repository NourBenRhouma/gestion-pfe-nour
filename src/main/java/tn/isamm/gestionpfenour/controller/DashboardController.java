package tn.isamm.gestionpfenour.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import tn.isamm.gestionpfenour.model.Soutenance;
import tn.isamm.gestionpfenour.model.SujetPFE;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.service.PfeService;
import tn.isamm.gestionpfenour.service.SoutenanceService;
import tn.isamm.gestionpfenour.service.StatsService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

import java.util.List;

@Controller
public class DashboardController {

    private final UtilisateurService utilisateurService;
    private final PfeService pfeService;
    private final SoutenanceService soutenanceService;
    private final StatsService statsService;

    public DashboardController(UtilisateurService utilisateurService, PfeService pfeService,
                               SoutenanceService soutenanceService, StatsService statsService) {
        this.utilisateurService = utilisateurService;
        this.pfeService = pfeService;
        this.soutenanceService = soutenanceService;
        this.statsService = statsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Utilisateur user = utilisateurService.getParEmail(authentication.getName());
        switch (user.getRole()) {
            case ADMINISTRATEUR -> {
                model.addAllAttributes(statsService.statsAdmin());
                return "admin/dashboard";
            }
            case ENSEIGNANT -> {
                model.addAttribute("moi", user);
                model.addAttribute("encadres", pfeService.sujetsEncadres(user));
                model.addAttribute("jurys", soutenanceService.pourMembre(user));
                model.addAttribute("placesRestantes", pfeService.placesRestantes(user));
                model.addAttribute("desistementOuvert", pfeService.desistementOuvert());
                model.addAttribute("dateLimite", pfeService.getDateLimiteDesistement());
                return "enseignant/dashboard";
            }
            case ETUDIANT -> {
                List<SujetPFE> sujets = pfeService.sujetsDe(user);
                SujetPFE pfe = sujets.isEmpty() ? null : sujets.get(0);
                model.addAttribute("pfe", pfe);
                model.addAttribute("invitations", pfeService.invitationsEnAttente(user));
                if (pfe != null) {
                    Soutenance s = soutenanceService.pourSujet(pfe);
                    model.addAttribute("soutenance", s);
                    // le résultat n'est transmis à la vue que si l'accès est autorisé côté serveur
                    if (s != null && s.getNote() != null && soutenanceService.peutVoirResultat(s, user)) {
                        model.addAttribute("resultat", s);
                    }
                }
                return "etudiant/dashboard";
            }
            default -> {
                return "redirect:/login?error";
            }
        }
    }
}
