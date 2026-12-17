package tn.isamm.gestionpfenour.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.isamm.gestionpfenour.dto.ResultatForm;
import tn.isamm.gestionpfenour.dto.SoutenanceForm;
import tn.isamm.gestionpfenour.model.Soutenance;
import tn.isamm.gestionpfenour.model.StatutPfe;
import tn.isamm.gestionpfenour.repository.SujetRepository;
import tn.isamm.gestionpfenour.service.BusinessException;
import tn.isamm.gestionpfenour.service.SoutenanceService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

@Controller
@RequestMapping("/admin/soutenances")
public class AdminSoutenanceController {

    private final SoutenanceService soutenanceService;
    private final UtilisateurService utilisateurService;
    private final SujetRepository sujetRepository;

    public AdminSoutenanceController(SoutenanceService soutenanceService, UtilisateurService utilisateurService,
                                     SujetRepository sujetRepository) {
        this.soutenanceService = soutenanceService;
        this.utilisateurService = utilisateurService;
        this.sujetRepository = sujetRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("soutenances", soutenanceService.toutes());
        return "admin/liste-soutenances";
    }

    @GetMapping("/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("soutenanceForm", new SoutenanceForm());
        preparerFormulaire(model);
        return "admin/form-soutenance";
    }

    @PostMapping("/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("soutenanceForm") SoutenanceForm form, BindingResult result,
                              Model model, RedirectAttributes ra) {
        preparerFormulaire(model);
        if (result.hasErrors()) {
            return "admin/form-soutenance";
        }
        try {
            soutenanceService.planifier(form);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "admin/form-soutenance";
        }
        ra.addFlashAttribute("succes", "Soutenance planifiée.");
        return "redirect:/admin/soutenances";
    }

    private void preparerFormulaire(Model model) {
        model.addAttribute("sujets", sujetRepository.findByStatut(StatutPfe.ENCADRE).stream()
                .filter(s -> soutenanceService.pourSujet(s) == null).toList());
        model.addAttribute("enseignants", utilisateurService.enseignants());
    }

    @GetMapping("/{id}/saisir")
    public String formulaireResultat(@PathVariable Long id, Model model) {
        Soutenance s = soutenanceService.getPourSaisie(id);
        ResultatForm form = new ResultatForm();
        form.setSoutenanceId(id);
        model.addAttribute("resultatForm", form);
        model.addAttribute("soutenance", s);
        return "admin/saisir-resultat";
    }

    @PostMapping("/saisir")
    public String saisir(@Valid @ModelAttribute("resultatForm") ResultatForm form, BindingResult result,
                         Model model, RedirectAttributes ra) {
        model.addAttribute("soutenance", soutenanceService.getPourSaisie(form.getSoutenanceId()));
        if (result.hasErrors()) {
            return "admin/saisir-resultat";
        }
        try {
            soutenanceService.saisirResultat(form);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "admin/saisir-resultat";
        }
        ra.addFlashAttribute("succes", "Résultat enregistré : le PFE est passé à l'état « Soutenu ».");
        return "redirect:/admin/soutenances";
    }
}
