package tn.isamm.gestionpfenour.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import tn.isamm.gestionpfenour.dto.InscriptionForm;
import tn.isamm.gestionpfenour.model.Niveau;
import tn.isamm.gestionpfenour.service.BusinessException;
import tn.isamm.gestionpfenour.service.UtilisateurService;

@Controller
public class AuthController {

    private final UtilisateurService utilisateurService;

    public AuthController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    @GetMapping("/")
    public String racine() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inscription")
    public String formulaireInscription(Model model) {
        model.addAttribute("inscriptionForm", new InscriptionForm());
        model.addAttribute("niveaux", Niveau.values());
        return "inscription";
    }

    @PostMapping("/inscription")
    public String inscrire(@Valid @ModelAttribute("inscriptionForm") InscriptionForm form,
                           BindingResult result, Model model) {
        model.addAttribute("niveaux", Niveau.values());
        if (result.hasErrors()) {
            return "inscription";
        }
        try {
            utilisateurService.inscrireEtudiant(form);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "inscription";
        }
        return "redirect:/login?inscrit";
    }


    @RequestMapping("/403")
    public String accesRefuse() {
        return "error/403";
    }
}
