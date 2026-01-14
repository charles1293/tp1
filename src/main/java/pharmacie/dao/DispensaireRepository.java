package pharmacie.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pharmacie.entity.Dispensaire;

/**
 * Repository pour l'entité Dispensaire.
 * Auto-implémenté par Spring Data JPA.
 */
public interface DispensaireRepository extends JpaRepository<Dispensaire, String> {

    /**
     * Trouve tous les dispensaires dans une région donnée.
     * @param region la région recherchée
     * @return la liste des dispensaires de cette région
     */
    List<Dispensaire> findByAdresseRegion(String region);

    /**
     * Trouve tous les dispensaires dans une ville donnée.
     * @param ville la ville recherchée
     * @return la liste des dispensaires de cette ville
     */
    List<Dispensaire> findByAdresseVille(String ville);

    /**
     * Trouve un dispensaire par son nom.
     * @param nom le nom du dispensaire
     * @return la liste des dispensaires avec ce nom
     */
    List<Dispensaire> findByNomContaining(String nom);
}
