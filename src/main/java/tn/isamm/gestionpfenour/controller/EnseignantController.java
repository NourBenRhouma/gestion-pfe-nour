package tn.isamm.gestionpfenour.controller;

import org.springframework.data.domain.Page;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.isamm.gestionpfenour.model.StatutPfe;
import tn.isamm.gestionpfenour.model.SujetPFE;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.service.BusinessException;
import tn.isamm.gestionpfenour.service.PfeService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

@Controller
@RequestMapping("/enseignant")
public class EnseignantController {

    private final PfeService pfeService;
    private final UtilisateurService utilisateurService;

    public EnseignantController(PfeService pfeService, UtilisateurService utilisateurService) {
        this.pfeService = pfeService;
        this.utilisateurService = utilisateurService;
    }


    @GetMapping("/sujets")
    public String sujetsDisponibles(@RequestParam(required = false) String filiere,
                                    @RequestParam(required = false) String entreprise,
                                    @RequestParam(required = false) String annee,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(defaultValue = "id") String sort,
                                    @RequestParam(defaultValue = "asc") String dir,
                                    Authentication auth, Model model) {
        Utilisateur ens = utilisateurService.getParEmail(auth.getName());
        Page<SujetPFE> resultats = pfeService.rechercher(null, filiere, entreprise, null, annee, true, page, size, sort, dir);
        model.addAttribute("page", resultats);
        model.addAttribute("filiere", filiere);
        model.addAttribute("entreprise", entreprise);
        model.addAttribute("annee", annee);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("size", size);
        model.addAttribute("qs", Web.qs("filiere", filiere, "entreprise", entreprise, "annee", annee,
                "sort", sort, "dir", dir, "size", String.valueOf(size)));
        model.addAttribute("placesRestantes", pfeService.placesRestantes(ens));
        model.addAttribute("quotaMax", ens.getQuotaMax());
        return "enseignant/liste-sujets";
    }

    @PostMapping("/choisir/{id}")
    public String choisir(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            pfeService.choisir(id, utilisateurService.getParEmail(auth.getName()));
            ra.addFlashAttribute("succes", "Vous encadrez maintenant ce sujet.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            ra.addFlashAttribute("erreur", "Ce sujet vient d'être modifié par quelqu'un d'autre. Réessayez.");
        }
        return "redirect:/enseignant/sujets";
    }

    @PostMapping("/desister/{id}")
    public String desister(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            pfeService.desister(id, utilisateurService.getParEmail(auth.getName()));
            ra.addFlashAttribute("succes", "Vous vous êtes désisté de ce sujet.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            ra.addFlashAttribute("erreur", "Ce sujet vient d'être modifié. Réessayez.");
        }
        return "redirect:/dashboard";
    }
}
