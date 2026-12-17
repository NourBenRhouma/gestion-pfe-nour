package tn.isamm.gestionpfenour.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.isamm.gestionpfenour.model.Niveau;
import tn.isamm.gestionpfenour.model.Role;
import tn.isamm.gestionpfenour.model.Utilisateur;
import tn.isamm.gestionpfenour.repository.UtilisateurRepository;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UtilisateurRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.findByEmail("admin@isamm.tn") != null) return;

            creer(repo, encoder, "Admin", "admin@isamm.tn", "admin123", Role.ADMINISTRATEUR, null, null, null, 0);

            for (int i = 1; i <= 4; i++) {
                creer(repo, encoder, "Enseignant " + i, "ens" + i + "@isamm.tn", "ens123", Role.ENSEIGNANT, null, null, null, 3);
            }
            creer(repo, encoder, "Etudiant Ingénieur", "etu1@isamm.tn", "etu123", Role.ETUDIANT, "Informatique", Niveau.INGENIEUR, "ING001", 0);
            creer(repo, encoder, "Etudiant Licence A", "etu2@isamm.tn", "etu123", Role.ETUDIANT, "Informatique", Niveau.LICENCE, "LIC001", 0);
            creer(repo, encoder, "Etudiant Licence B", "etu3@isamm.tn", "etu123", Role.ETUDIANT, "Informatique", Niveau.LICENCE, "LIC002", 0);
            System.out.println("Données de démonstration créées (admin@isamm.tn / admin123).");
        };
    }

    private void creer(UtilisateurRepository repo, PasswordEncoder encoder, String nom, String email, String mdp,
                       Role role, String filiere, Niveau niveau, String matricule, int quota) {
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(encoder.encode(mdp));
        u.setRole(role);
        u.setFiliere(filiere);
        u.setNiveau(niveau);
        u.setMatricule(matricule);
        u.setQuotaMax(quota);
        repo.save(u);
    }
}
