package pharmacie.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import pharmacie.entity.Ligne;

/**
 * Repository pour l'entité Ligne.
 * Auto-implémenté par Spring Data JPA.
 */
public interface LigneRepository extends JpaRepository<Ligne, Long> {

    /**
     * Trouve toutes les lignes d'une commande donnée.
     * @param commandeNumero le numéro de la commande
     * @return la liste des lignes de la commande
     */
    List<Ligne> findByCommandeNumero(Integer commandeNumero);

    /**
     * Trouve toutes les lignes concernant un médicament donné.
     * @param medicamentReference la référence du médicament
     * @return la liste des lignes contenant ce médicament
     */
    List<Ligne> findByMedicamentReference(Integer medicamentReference);
}
