package pharmacie.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pharmacie.entity.Commande;

/**
 * Repository pour l'entité Commande.
 * Auto-implémenté par Spring Data JPA.
 */
public interface CommandeRepository extends JpaRepository<Commande, Integer> {

    /**
     * Trouve toutes les commandes saisies après une date donnée.
     * @param date la date de référence
     * @return la liste des commandes saisies après cette date
     */
    List<Commande> findBySaisieleAfter(LocalDate date);

    /**
     * Trouve toutes les commandes d'un dispensaire donné.
     * @param dispensaireCode le code du dispensaire
     * @return la liste des commandes du dispensaire
     */
    List<Commande> findByDispensaireCode(String dispensaireCode);

    /**
     * Trouve toutes les commandes non encore envoyées.
     * @return la liste des commandes en attente d'envoi
     */
    List<Commande> findByEnvoyeeleIsNull();
}
