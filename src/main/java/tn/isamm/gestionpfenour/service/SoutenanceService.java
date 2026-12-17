package tn.isamm.gestionpfenour.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.isamm.gestionpfenour.dto.ResultatForm;
import tn.isamm.gestionpfenour.dto.SoutenanceForm;
import tn.isamm.gestionpfenour.model.*;
import tn.isamm.gestionpfenour.repository.SoutenanceRepository;
import tn.isamm.gestionpfenour.repository.SujetRepository;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SoutenanceService {


    public static final int DUREE_MINUTES = 60;

    private final SoutenanceRepository soutenanceRepository;
    private final SujetRepository sujetRepository;
    private final UtilisateurRepository utilisateurRepository;

    public SoutenanceService(SoutenanceRepository soutenanceRepository, SujetRepository sujetRepository,
                             UtilisateurRepository utilisateurRepository) {
        this.soutenanceRepository = soutenanceRepository;
        this.sujetRepository = sujetRepository;
        this.utilisateurRepository = utilisateurRepository;
    }


    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public Soutenance planifier(SoutenanceForm f) {
        SujetPFE sujet = sujetRepository.findById(f.getSujetId())
                .orElseThrow(() -> new BusinessException("Sujet introuvable."));
        if (sujet.getStatut() != StatutPfe.ENCADRE || sujet.getEncadrant() == null) {
            throw new BusinessException("Le sujet doit être encadré avant de planifier sa soutenance.");
        }
        if (soutenanceRepository.findBySujet(sujet).isPresent()) {
            throw new BusinessException("Une soutenance existe déjà pour ce sujet.");
        }

        Utilisateur encadrant = sujet.getEncadrant();
        Utilisateur president = enseignant(f.getPresidentId(), "président");
        Utilisateur rapporteur = enseignant(f.getRapporteurId(), "rapporteur");
        Utilisateur autre = f.getAutreMembreId() == null ? null : enseignant(f.getAutreMembreId(), "membre");


        Set<Long> ids = new HashSet<>();
        for (Utilisateur u : Arrays.asList(encadrant, president, rapporteur, autre)) {
            if (u != null && !ids.add(u.getId())) {
                throw new BusinessException("Un enseignant ne peut pas occuper deux rôles dans le même jury ("
                        + u.getNom() + ").");
            }
        }

        LocalDateTime debut = LocalDateTime.of(f.getDate(), f.getHeure());
        LocalDateTime fin = debut.plusMinutes(DUREE_MINUTES);
        String salle = f.getSalle().trim();
        for (Soutenance s : soutenanceRepository.findByDate(f.getDate())) {
            LocalDateTime d = LocalDateTime.of(s.getDate(), s.getHeure());
            boolean chevauche = d.isBefore(fin) && d.plusMinutes(DUREE_MINUTES).isAfter(debut);
            if (!chevauche) continue;
            if (s.getSalle().equalsIgnoreCase(salle)) {
                throw new BusinessException("Conflit : la salle " + salle + " est déjà réservée à ce créneau.");
            }
            for (Utilisateur m : s.getMembres()) {
                if (ids.contains(m.getId())) {
                    throw new BusinessException("Conflit : " + m.getNom() + " est déjà membre d'un jury à ce créneau.");
                }
            }
        }

        Soutenance s = new Soutenance();
        s.setSujet(sujet);
        s.setDate(f.getDate());
        s.setHeure(f.getHeure());
        s.setSalle(salle);
        s.setEncadrant(encadrant);
        s.setPresident(president);
        s.setRapporteur(rapporteur);
        s.setAutreMembre(autre);

        PfeService.changerStatut(sujet, StatutPfe.SOUTENANCE_PLANIFIEE);
        sujetRepository.save(sujet);
        return soutenanceRepository.save(s);
    }

    private Utilisateur enseignant(Long id, String role) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Enseignant introuvable pour le rôle " + role + "."));
        if (u.getRole() != Role.ENSEIGNANT) {
            throw new BusinessException("Le " + role + " doit être un enseignant.");
        }
        return u;
    }


    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Transactional
    public void saisirResultat(ResultatForm f) {
        Soutenance s = soutenanceRepository.findById(f.getSoutenanceId())
                .orElseThrow(() -> new BusinessException("Soutenance introuvable."));
        if (s.getNote() != null) {
            throw new BusinessException("Le résultat de cette soutenance a déjà été enregistré.");
        }
        if (LocalDate.now().isBefore(s.getDate())) {
            throw new BusinessException("La soutenance n'a pas encore eu lieu (" + s.getDate() + ").");
        }
        s.setNote(f.getNote());
        s.setMention(calculerMention(f.getNote()));
        s.setRemarques(f.getRemarques());
        PfeService.changerStatut(s.getSujet(), StatutPfe.SOUTENU);
        sujetRepository.save(s.getSujet());
        soutenanceRepository.save(s);
    }

    public static String calculerMention(double note) {
        if (note < 10) return "Ajourné";
        if (note < 12) return "Passable";
        if (note < 14) return "Assez bien";
        if (note < 16) return "Bien";
        return "Très bien";
    }


    public boolean peutVoirResultat(Soutenance s, Utilisateur u) {
        if (s == null || u == null) return false;
        if (u.getRole() == Role.ADMINISTRATEUR) return true;
        if (u.getRole() == Role.ENSEIGNANT) return s.estMembre(u);
        if (u.getRole() == Role.ETUDIANT) return s.getSujet().impliqueEtudiant(u);
        return false;
    }

    public Soutenance getPourConsultation(Long id, Utilisateur u) {
        Soutenance s = soutenanceRepository.findById(id).orElseThrow(() -> new BusinessException("Soutenance introuvable."));
        if (!peutVoirResultat(s, u)) {
            throw new AccessDeniedException("Accès au résultat refusé.");
        }
        return s;
    }


    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public List<Soutenance> toutes() {
        return soutenanceRepository.findAllByOrderByDateAscHeureAsc();
    }

    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public Soutenance getPourSaisie(Long id) {
        return soutenanceRepository.findById(id).orElseThrow(() -> new BusinessException("Soutenance introuvable."));
    }

    public List<Soutenance> pourMembre(Utilisateur enseignant) {
        return soutenanceRepository.findByMembre(enseignant);
    }

    public Soutenance pourSujet(SujetPFE sujet) {
        return soutenanceRepository.findBySujet(sujet).orElse(null);
    }
}
