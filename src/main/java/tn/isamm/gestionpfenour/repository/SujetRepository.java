package tn.isamm.gestionpfenour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.isamm.gestionpfenour.model.StatutPfe;
import tn.isamm.gestionpfenour.model.SujetPFE;
import tn.isamm.gestionpfenour.model.Utilisateur;

import java.util.List;

@Repository
public interface SujetRepository extends JpaRepository<SujetPFE, Long>, JpaSpecificationExecutor<SujetPFE> {
    List<SujetPFE> findByStatut(StatutPfe statut);
    List<SujetPFE> findByEncadrant(Utilisateur encadrant);
    long countByEncadrant(Utilisateur encadrant);
    long countByStatut(StatutPfe statut);
    long countByEncadrantIsNull();
    List<SujetPFE> findByEtudiantOrEtudiant2(Utilisateur etudiant, Utilisateur etudiant2);
    List<SujetPFE> findByEtudiant2AndBinomeConfirmeFalse(Utilisateur etudiant2);

    @Query("select s.entreprise, count(s) from SujetPFE s where s.entreprise is not null group by s.entreprise order by count(s) desc")
    List<Object[]> countParEntreprise();
}
