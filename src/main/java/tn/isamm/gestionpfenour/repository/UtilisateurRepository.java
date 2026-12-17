package tn.isamm.gestionpfenour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.isamm.gestionpfenour.model.Role;
import tn.isamm.gestionpfenour.model.Utilisateur;

import java.util.List;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Utilisateur findByEmail(String email);
    Utilisateur findByMatricule(String matricule);
    boolean existsByEmail(String email);
    boolean existsByMatricule(String matricule);
    List<Utilisateur> findByRoleOrderByNom(Role role);
}
