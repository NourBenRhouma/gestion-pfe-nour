package tn.isamm.gestionpfenour.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.isamm.gestionpfenour.model.Soutenance;
import tn.isamm.gestionpfenour.model.SujetPFE;
import tn.isamm.gestionpfenour.model.Utilisateur;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SoutenanceRepository extends JpaRepository<Soutenance, Long> {
    List<Soutenance> findByDate(LocalDate date);
    Optional<Soutenance> findBySujet(SujetPFE sujet);
    List<Soutenance> findAllByOrderByDateAscHeureAsc();

    @Query("select s from Soutenance s where s.encadrant = :u or s.president = :u or s.rapporteur = :u or s.autreMembre = :u order by s.date, s.heure")
    List<Soutenance> findByMembre(@Param("u") Utilisateur u);
}
