package tn.isamm.gestionpfenour.service;

import org.springframework.stereotype.Service;
import tn.isamm.gestionpfenour.model.*;
import tn.isamm.gestionpfenour.repository.SoutenanceRepository;
import tn.isamm.gestionpfenour.repository.SujetRepository;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

import java.util.*;

@Service
public class StatsService {

    private static final List<String> MENTIONS = List.of("Ajourné", "Passable", "Assez bien", "Bien", "Très bien");

    private final SujetRepository sujetRepository;
    private final SoutenanceRepository soutenanceRepository;
    private final UtilisateurRepository utilisateurRepository;

    public StatsService(SujetRepository sujetRepository, SoutenanceRepository soutenanceRepository,
                        UtilisateurRepository utilisateurRepository) {
        this.sujetRepository = sujetRepository;
        this.soutenanceRepository = soutenanceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Map<String, Object> statsAdmin() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", sujetRepository.count());
        m.put("nbDeposes", sujetRepository.countByStatut(StatutPfe.DEPOSE));
        m.put("nbValides", sujetRepository.countByStatut(StatutPfe.VALIDE));
        m.put("nbEncadres", sujetRepository.countByStatut(StatutPfe.ENCADRE));
        m.put("nbPlanifies", sujetRepository.countByStatut(StatutPfe.SOUTENANCE_PLANIFIEE));
        m.put("nbSoutenus", sujetRepository.countByStatut(StatutPfe.SOUTENU));
        m.put("nbSansEncadrant", sujetRepository.countByEncadrantIsNull());
        m.put("nbSoutenancesPlanifiees", soutenanceRepository.count());
        m.put("nbNonPlanifiees", sujetRepository.countByStatut(StatutPfe.ENCADRE)); // encadrés mais sans soutenance

        List<Map<String, Object>> charges = new ArrayList<>();
        List<String> chargeNoms = new ArrayList<>();
        List<Long> chargeEncadres = new ArrayList<>();
        List<Integer> chargeQuotas = new ArrayList<>();
        for (Utilisateur e : utilisateurRepository.findByRoleOrderByNom(Role.ENSEIGNANT)) {
            long n = sujetRepository.countByEncadrant(e);
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("nom", e.getNom());
            ligne.put("encadres", n);
            ligne.put("quota", e.getQuotaMax());
            charges.add(ligne);
            chargeNoms.add(e.getNom());
            chargeEncadres.add(n);
            chargeQuotas.add(e.getQuotaMax());
        }
        m.put("charges", charges);
        m.put("chargeNoms", chargeNoms);
        m.put("chargeEncadres", chargeEncadres);
        m.put("chargeQuotas", chargeQuotas);

        Map<String, Long> parMention = new LinkedHashMap<>();
        MENTIONS.forEach(x -> parMention.put(x, 0L));
        double somme = 0;
        long nb = 0;
        for (Soutenance s : soutenanceRepository.findAll()) {
            if (s.getNote() != null) {
                parMention.merge(s.getMention(), 1L, Long::sum);
                somme += s.getNote();
                nb++;
            }
        }
        m.put("mentionLabels", new ArrayList<>(parMention.keySet()));
        m.put("mentionValeurs", new ArrayList<>(parMention.values()));
        m.put("moyenne", nb == 0 ? null : Math.round(somme / nb * 100.0) / 100.0);
        m.put("nbResultats", nb);

        List<String> entLabels = new ArrayList<>();
        List<Long> entValeurs = new ArrayList<>();
        for (Object[] row : sujetRepository.countParEntreprise()) {
            entLabels.add((String) row[0]);
            entValeurs.add((Long) row[1]);
        }
        m.put("entrepriseLabels", entLabels);
        m.put("entrepriseValeurs", entValeurs);
        return m;
    }
}
