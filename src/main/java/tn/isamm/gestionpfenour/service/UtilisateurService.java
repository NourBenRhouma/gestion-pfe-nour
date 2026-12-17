package tn.isamm.gestionpfenour.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isamm.gestionpfenour.dto.InscriptionForm;
import tn.isamm.gestionpfenour.dto.UtilisateurAdminForm;
import tn.isamm.gestionpfenour.model.Role;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.repository.SoutenanceRepository;
import tn.isamm.gestionpfenour.repository.SujetRepository;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

import java.util.List;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final SujetRepository sujetRepository;
    private final SoutenanceRepository soutenanceRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository, SujetRepository sujetRepository,
                              SoutenanceRepository soutenanceRepository, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.sujetRepository = sujetRepository;
        this.soutenanceRepository = soutenanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Utilisateur getParEmail(String email) {
        Utilisateur u = utilisateurRepository.findByEmail(email);
        if (u == null) throw new BusinessException("Utilisateur introuvable.");
        return u;
    }

    @Transactional
    public Utilisateur inscrireEtudiant(InscriptionForm f) {
        if (!f.getMotDePasse().equals(f.getConfirmation())) {
            throw new BusinessException("Les mots de passe ne correspondent pas.");
        }
        String email = f.getEmail().trim().toLowerCase();
        String matricule = f.getMatricule().trim();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new BusinessException("Cet email est déjà utilisé.");
        }
        if (utilisateurRepository.existsByMatricule(matricule)) {
            throw new BusinessException("Ce matricule est déjà inscrit.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(f.getNom().trim());
        u.setEmail(email);
        u.setMotDePasse(passwordEncoder.encode(f.getMotDePasse()));
        u.setRole(Role.ETUDIANT);
        u.setFiliere(f.getFiliere().trim());
        u.setNiveau(f.getNiveau());
        u.setMatricule(matricule);
        return utilisateurRepository.save(u);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public Utilisateur creerParAdmin(UtilisateurAdminForm f) {
        if (f.getRole() == Role.ETUDIANT) {
            throw new BusinessException("Les étudiants s'inscrivent eux-mêmes via la page d'inscription.");
        }
        String email = f.getEmail().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new BusinessException("Cet email est déjà utilisé.");
        }
        Utilisateur u = new Utilisateur();
        u.setNom(f.getNom().trim());
        u.setEmail(email);
        u.setMotDePasse(passwordEncoder.encode(f.getMotDePasse()));
        u.setRole(f.getRole());
        if (f.getRole() == Role.ENSEIGNANT) {
            if (f.getQuotaMax() == null || f.getQuotaMax() < 1) {
                throw new BusinessException("Le quota maximum de PFE doit être au moins 1 pour un enseignant.");
            }
            u.setQuotaMax(f.getQuotaMax());
        }
        return utilisateurRepository.save(u);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public void modifierQuota(Long id, int quota) {
        Utilisateur u = utilisateurRepository.findById(id).orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
        if (u.getRole() != Role.ENSEIGNANT) throw new BusinessException("Le quota ne concerne que les enseignants.");
        long charge = sujetRepository.countByEncadrant(u);
        if (quota < 1 || quota < charge) {
            throw new BusinessException("Quota invalide : l'enseignant encadre déjà " + charge + " PFE.");
        }
        u.setQuotaMax(quota);
        utilisateurRepository.save(u);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public void supprimer(Long id, String emailCourant) {
        Utilisateur u = utilisateurRepository.findById(id).orElseThrow(() -> new BusinessException("Utilisateur introuvable."));
        if (u.getEmail().equals(emailCourant)) throw new BusinessException("Vous ne pouvez pas supprimer votre propre compte.");
        boolean utilise = !sujetRepository.findByEtudiantOrEtudiant2(u, u).isEmpty()
                || sujetRepository.countByEncadrant(u) > 0
                || !soutenanceRepository.findByMembre(u).isEmpty();
        if (utilise) throw new BusinessException("Suppression impossible : cet utilisateur est lié à un PFE ou à une soutenance.");
        utilisateurRepository.delete(u);
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public List<Utilisateur> lister() {
        return utilisateurRepository.findAll();
    }

    public List<Utilisateur> enseignants() {
        return utilisateurRepository.findByRoleOrderByNom(Role.ENSEIGNANT);
    }
}
