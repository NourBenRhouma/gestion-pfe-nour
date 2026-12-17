package tn.isamm.gestionpfenour.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

@ControllerAdvice


public class GlobalModelAdvice {

    private final UtilisateurRepository utilisateurRepository;

    public GlobalModelAdvice(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @ModelAttribute
    public void ajouterUtilisateur(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Utilisateur u = utilisateurRepository.findByEmail(auth.getName());
            if (u != null) {
                model.addAttribute("nomUtilisateur", u.getNom());
                model.addAttribute("role", u.getRole().name());
            }
        }
    }
}
