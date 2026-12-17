package tn.isamm.gestionpfenour.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.isamm.gestionpfenour.dto.UtilisateurAdminForm;
import tn.isamm.gestionpfenour.model.Role;
import tn.isamm.gestionpfenour.model.Soutenance;
import tn.isamm.gestionpfenour.model.StatutPfe;
import tn.isamm.gestionpfenour.model.SujetPFE;
import tn.isamm.gestionpfenour.service.BusinessException;
import tn.isamm.gestionpfenour.service.PfeService;
import tn.isamm.gestionpfenour.service.SoutenanceService;
import tn.isamm.gestionpfenour.service.UtilisateurService;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UtilisateurService utilisateurService;
    private final PfeService pfeService;
    private final SoutenanceService soutenanceService;

    public AdminController(UtilisateurService utilisateurService, PfeService pfeService,
                           SoutenanceService soutenanceService) {
        this.utilisateurService = utilisateurService;
        this.pfeService = pfeService;
        this.soutenanceService = soutenanceService;
    }


    @GetMapping("/utilisateurs")
    public String listeUtilisateurs(Model model) {
        model.addAttribute("utilisateurs", utilisateurService.lister());
        return "admin/liste-utilisateurs";
    }

    @GetMapping("/utilisateurs/nouveau")
    public String formulaireAjout(Model model) {
        model.addAttribute("utilisateurAdminForm", new UtilisateurAdminForm());
        model.addAttribute("roles", new Role[]{Role.ENSEIGNANT, Role.ADMINISTRATEUR});
        return "admin/form-utilisateur";
    }

    @PostMapping("/utilisateurs/sauvegarder")
    public String sauvegarder(@Valid @ModelAttribute("utilisateurAdminForm") UtilisateurAdminForm form,
                              BindingResult result, Model model, RedirectAttributes ra) {
        model.addAttribute("roles", new Role[]{Role.ENSEIGNANT, Role.ADMINISTRATEUR});
        if (result.hasErrors()) {
            return "admin/form-utilisateur";
        }
        try {
            utilisateurService.creerParAdmin(form);
        } catch (BusinessException e) {
            model.addAttribute("erreur", e.getMessage());
            return "admin/form-utilisateur";
        }
        ra.addFlashAttribute("succes", "Utilisateur créé.");
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/quota")
    public String modifierQuota(@PathVariable Long id, @RequestParam int quota, RedirectAttributes ra) {
        try {
            utilisateurService.modifierQuota(id, quota);
            ra.addFlashAttribute("succes", "Quota mis à jour.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }

    @PostMapping("/utilisateurs/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            utilisateurService.supprimer(id, auth.getName());
            ra.addFlashAttribute("succes", "Utilisateur supprimé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/utilisateurs";
    }


    @GetMapping("/sujets")
    public String listeSujets(@RequestParam(required = false) StatutPfe statut,
                              @RequestParam(required = false) String filiere,
                              @RequestParam(required = false) String entreprise,
                              @RequestParam(required = false) String encadrant,
                              @RequestParam(required = false) String annee,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              @RequestParam(defaultValue = "id") String sort,
                              @RequestParam(defaultValue = "asc") String dir,
                              Model model) {
        Page<SujetPFE> resultats = pfeService.rechercher(statut, filiere, entreprise, encadrant, annee, false, page, size, sort, dir);
        model.addAttribute("page", resultats);
        model.addAttribute("statuts", StatutPfe.values());
        model.addAttribute("statut", statut);
        model.addAttribute("filiere", filiere);
        model.addAttribute("entreprise", entreprise);
        model.addAttribute("encadrant", encadrant);
        model.addAttribute("annee", annee);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("size", size);
        model.addAttribute("qs", Web.qs("statut", statut == null ? null : statut.name(), "filiere", filiere,
                "entreprise", entreprise, "encadrant", encadrant, "annee", annee,
                "sort", sort, "dir", dir, "size", String.valueOf(size)));
        return "admin/liste-sujets";
    }

    @PostMapping("/sujets/{id}/valider")
    public String valider(@PathVariable Long id, RedirectAttributes ra) {
        try {
            pfeService.valider(id);
            ra.addFlashAttribute("succes", "Sujet validé.");
        } catch (BusinessException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/sujets";
    }





    @GetMapping("/export/affectations.csv")
    public ResponseEntity<byte[]> exportAffectations() {
        StringBuilder sb = new StringBuilder(ligne("Titre", "Etudiant(s)", "Entreprise", "Encadrant", "Statut", "Annee"));
        for (SujetPFE s : pfeService.tous()) {
            sb.append(ligne(s.getTitre(), s.getEtudiantsNoms(), s.getEntreprise(),
                    s.getEncadrant() == null ? "" : s.getEncadrant().getNom(),
                    s.getStatut().getLabel(), s.getAnneeUniversitaire()));
        }
        return csv("affectations.csv", sb.toString());
    }

    @GetMapping("/export/resultats.csv")
    public ResponseEntity<byte[]> exportResultats() {
        StringBuilder sb = new StringBuilder(ligne("Sujet", "Etudiant(s)", "Encadrant", "Date", "Note", "Mention"));
        for (Soutenance s : soutenanceService.toutes()) {
            if (s.getNote() == null) continue;
            sb.append(ligne(s.getSujet().getTitre(), s.getSujet().getEtudiantsNoms(), s.getEncadrant().getNom(),
                    String.valueOf(s.getDate()), String.valueOf(s.getNote()), s.getMention()));
        }
        return csv("resultats.csv", sb.toString());
    }

    private static String ligne(String... cols) {
        return Arrays.stream(cols)
                .map(c -> "\"" + (c == null ? "" : c.replace("\"", "\"\"")) + "\"")
                .collect(Collectors.joining(";")) + "\n";
    }


    private static ResponseEntity<byte[]> csv(String nom, String contenu) {
        byte[] data = ("\uFEFF" + contenu).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nom)
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(data);
    }
}
