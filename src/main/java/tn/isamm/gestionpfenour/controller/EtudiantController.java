package tn.isamm.gestionpfenour.controller;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.isamm.gestionpfenour.dto.SujetForm;
import tn.isamm.gestionpfenour.model.Niveau;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.service.BusinessException;
import tn.isamm.gestionpfenour.service.PfeService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

@Controller
@RequestMapping("/etudiant")
public class EtudiantController {

    private final PfeService pfeService;
    private final UtilisateurService utilisateurService;

    public EtudiantController(PfeService pfeService, UtilisateurService utilisateurService) {
        this.pfeService = pfeService;
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/deposer")
    public String formulaireDepot(Authentication auth, Model model) {
        Utilisateur etudiant = utilisateurService.getParEmail(auth.getName());
        model.addAttribute("sujetForm", new SujetForm());
        model.addAttribute("licence", etudiant.getNiveau() == Niveau.LICENCE);
        return "etudiant/deposer-sujet";
    }

    @PostMapping("/deposer")
    public String deposer(@Valid @ModelAttribute("sujetForm") SujetForm form, BindingResult result,
                          Authentication auth, Model model, RedirectAttributes ra) {
        Utilisateur etudiant = utilisateurService.getParEmail(auth.getName());
        model.addAttribute("licence", etudiant.getNiveau() == Niveau.LICENCE);
        if (result.hasErrors()) {
            return "etudiant/deposer-sujet";
        }
        try {
            pfeService.deposer(form, etudiant);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "etudiant/deposer-sujet";
        }
        ra.addFlashAttribute("succes", "Votre sujet a été déposé.");
        return "redirect:/dashboard";
    }

    @PostMapping("/binome/{id}/confirmer")
    public String confirmer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            pfeService.confirmerBinome(id, utilisateurService.getParEmail(auth.getName()));
            ra.addFlashAttribute("succes", "Vous avez confirmé votre participation au PFE.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/binome/{id}/refuser")
    public String refuser(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            pfeService.refuserBinome(id, utilisateurService.getParEmail(auth.getName()));
            ra.addFlashAttribute("succes", "Invitation refusée : le sujet a été supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/dashboard";
    }
}
