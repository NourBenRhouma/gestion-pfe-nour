package tn.isamm.gestionpfenour.service;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isamm.gestionpfenour.dto.SujetForm;
import tn.isamm.gestionpfenour.model.*;
import tn.isamm.gestionpfenour.repository.SujetRepository;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Service
public class PfeService {

    private static final Set<String> TRIS_AUTORISES = Set.of("id", "titre", "entreprise", "statut", "anneeUniversitaire");

    private final SujetRepository sujetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final LocalDate dateLimiteDesistement;

    public PfeService(SujetRepository sujetRepository, UtilisateurRepository utilisateurRepository,
                      @Value("${pfe.date-limite-desistement}") String dateLimiteDesistement) {
        this.sujetRepository = sujetRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.dateLimiteDesistement = LocalDate.parse(dateLimiteDesistement.trim());
    }

    public static String anneeUniversitaireCourante() {
        LocalDate now = LocalDate.now();
        int debut = now.getMonthValue() >= 9 ? now.getYear() : now.getYear() - 1;
        return debut + "/" + (debut + 1);
    }

    public LocalDate getDateLimiteDesistement() { return dateLimiteDesistement; }

    public boolean desistementOuvert() { return !LocalDate.now().isAfter(dateLimiteDesistement); }



    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional
    public SujetPFE deposer(SujetForm f, Utilisateur etudiant) {
        if (!sujetRepository.findByEtudiantOrEtudiant2(etudiant, etudiant).isEmpty()) {
            throw new BusinessException("Vous appartenez déjà à un PFE (ou une invitation de binôme est en attente).");
        }
        SujetPFE s = new SujetPFE();
        s.setTitre(f.getTitre().trim());
        s.setDescription(f.getDescription().trim());
        s.setTechnologies(f.getTechnologies().trim());
        s.setEntreprise(f.getEntreprise().trim());
        s.setEncadrantProfessionnel(f.getEncadrantProfessionnel());
        s.setEtudiant(etudiant);
        s.setStatut(StatutPfe.DEPOSE);
        s.setAnneeUniversitaire(anneeUniversitaireCourante());

        String mat = f.getMatriculeBinome() == null ? "" : f.getMatriculeBinome().trim();
        if (etudiant.getNiveau() == Niveau.INGENIEUR) {
            if (!mat.isEmpty()) throw new BusinessException("Un étudiant ingénieur dépose son PFE seul (monôme).");
            s.setBinomeConfirme(true);
        } else {
            if (mat.isEmpty()) throw new BusinessException("Un étudiant de licence doit déclarer son binôme.");
            Utilisateur binome = utilisateurRepository.findByMatricule(mat);
            if (binome == null || binome.getRole() != Role.ETUDIANT) {
                throw new BusinessException("Aucun étudiant ne correspond à ce matricule.");
            }
            if (binome.getId().equals(etudiant.getId())) {
                throw new BusinessException("Vous ne pouvez pas être votre propre binôme.");
            }
            if (binome.getNiveau() != Niveau.LICENCE) {
                throw new BusinessException("Le binôme doit être un étudiant de licence.");
            }
            if (!sujetRepository.findByEtudiantOrEtudiant2(binome, binome).isEmpty()) {
                throw new BusinessException("Ce binôme appartient déjà à un autre PFE.");
            }
            s.setEtudiant2(binome);
            s.setBinomeConfirme(false);
        }
        return sujetRepository.save(s);
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional
    public void confirmerBinome(Long sujetId, Utilisateur etudiant) {
        SujetPFE s = invitationPour(sujetId, etudiant);
        s.setBinomeConfirme(true);
        sujetRepository.save(s);
    }

    @PreAuthorize("hasRole('ETUDIANT')")
    @Transactional
    public void refuserBinome(Long sujetId, Utilisateur etudiant) {
        SujetPFE s = invitationPour(sujetId, etudiant);
        sujetRepository.delete(s);
    }

    private SujetPFE invitationPour(Long sujetId, Utilisateur etudiant) {
        SujetPFE s = sujetRepository.findById(sujetId).orElseThrow(() -> new BusinessException("Sujet introuvable."));
        if (s.getEtudiant2() == null || !s.getEtudiant2().getId().equals(etudiant.getId())) {
            throw new BusinessException("Cette invitation ne vous concerne pas.");
        }
        if (s.isBinomeConfirme() || s.getStatut() != StatutPfe.DEPOSE) {
            throw new BusinessException("Cette invitation n'est plus en attente.");
        }
        return s;
    }

    public List<SujetPFE> sujetsDe(Utilisateur etudiant) {
        return sujetRepository.findByEtudiantOrEtudiant2(etudiant, etudiant);
    }

    public List<SujetPFE> invitationsEnAttente(Utilisateur etudiant) {
        return sujetRepository.findByEtudiant2AndBinomeConfirmeFalse(etudiant);
    }


    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public void valider(Long sujetId) {
        SujetPFE s = sujetRepository.findById(sujetId).orElseThrow(() -> new BusinessException("Sujet introuvable."));
        if (!s.isBinomeConfirme()) {
            throw new BusinessException("Le binôme n'a pas encore confirmé : le sujet ne peut pas être validé.");
        }
        changerStatut(s, StatutPfe.VALIDE);
        sujetRepository.save(s);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public List<SujetPFE> tous() {
        return sujetRepository.findAll();
    }


    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Transactional
    public void choisir(Long sujetId, Utilisateur enseignant) {
        SujetPFE s = sujetRepository.findById(sujetId).orElseThrow(() -> new BusinessException("Sujet introuvable."));
        if (s.getStatut() != StatutPfe.VALIDE) {
            throw new BusinessException("Seuls les sujets validés par l'administration peuvent être encadrés.");
        }
        if (s.getEncadrant() != null) {
            throw new BusinessException("Ce sujet a déjà un encadrant.");
        }
        if (sujetRepository.countByEncadrant(enseignant) >= enseignant.getQuotaMax()) {
            throw new BusinessException("Vous avez atteint votre quota maximum de PFE (" + enseignant.getQuotaMax() + ").");
        }
        s.setEncadrant(enseignant);
        changerStatut(s, StatutPfe.ENCADRE);
        sujetRepository.save(s);
    }

    @PreAuthorize("hasRole('ENSEIGNANT')")
    @Transactional
    public void desister(Long sujetId, Utilisateur enseignant) {
        SujetPFE s = sujetRepository.findById(sujetId).orElseThrow(() -> new BusinessException("Sujet introuvable."));
        if (s.getEncadrant() == null || !s.getEncadrant().getId().equals(enseignant.getId())) {
            throw new BusinessException("Vous n'encadrez pas ce sujet.");
        }
        if (!desistementOuvert()) {
            throw new BusinessException("La date limite de désistement (" + dateLimiteDesistement + ") est dépassée.");
        }
        if (s.getStatut() != StatutPfe.ENCADRE) {
            throw new BusinessException("Désistement impossible : une soutenance est déjà planifiée ou le PFE est soutenu.");
        }
        s.setEncadrant(null);
        changerStatut(s, StatutPfe.VALIDE);
        sujetRepository.save(s);
    }

    public List<SujetPFE> sujetsEncadres(Utilisateur enseignant) {
        return sujetRepository.findByEncadrant(enseignant);
    }

    public long placesRestantes(Utilisateur enseignant) {
        return Math.max(0, enseignant.getQuotaMax() - sujetRepository.countByEncadrant(enseignant));
    }


    public static void changerStatut(SujetPFE s, StatutPfe cible) {
        if (!s.getStatut().peutPasserA(cible)) {
            throw new BusinessException("Transition interdite : " + s.getStatut().getLabel() + " → " + cible.getLabel());
        }
        s.setStatut(cible);
    }


    @PreAuthorize("hasAnyRole('ADMINISTRATEUR','ENSEIGNANT')")
    public Page<SujetPFE> rechercher(StatutPfe statut,
                                     String filiere,
                                     String entreprise,
                                     String encadrant,
                                     String annee,
                                     boolean disponiblesSeulement,
                                     int page, int size, String sort, String dir)
    {
        Specification<SujetPFE> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (statut != null) p.add(cb.equal(root.get("statut"), statut));
            if (estRenseigne(entreprise)) {
                p.add(cb.like(cb.lower(root.<String>get("entreprise")), "%" + entreprise.trim().toLowerCase() + "%"));
            }
            if (estRenseigne(annee)) p.add(cb.equal(root.get("anneeUniversitaire"), annee.trim()));
            if (estRenseigne(filiere)) {
                var e = root.join("etudiant", JoinType.LEFT);
                p.add(cb.like(cb.lower(e.<String>get("filiere")), "%" + filiere.trim().toLowerCase() + "%"));
            }
            if (estRenseigne(encadrant)) {
                var enc = root.join("encadrant", JoinType.LEFT);
                p.add(cb.like(cb.lower(enc.<String>get("nom")), "%" + encadrant.trim().toLowerCase() + "%"));
            }
            if (disponiblesSeulement) {
                p.add(cb.equal(root.get("statut"), StatutPfe.VALIDE));
                p.add(cb.isNull(root.get("encadrant")));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        String champ = TRIS_AUTORISES.contains(sort) ? sort : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        int taille = Math.min(Math.max(size, 1), 50);
        return sujetRepository.findAll(spec, PageRequest.of(Math.max(page, 0), taille, Sort.by(direction, champ)));
    }

    private static boolean estRenseigne(String s) {
        return s != null && !s.isBlank();
    }
}
