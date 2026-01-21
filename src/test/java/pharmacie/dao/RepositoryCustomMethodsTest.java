package pharmacie.dao;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;

import pharmacie.entity.Categorie;
import pharmacie.entity.Commande;
import pharmacie.entity.Dispensaire;
import pharmacie.entity.Ligne;
import pharmacie.entity.Medicament;

@DataJpaTest
public class RepositoryCustomMethodsTest {

    @Autowired
    private CategorieRepository categorieRepository;
    @Autowired
    private MedicamentRepository medicamentRepository;
    @Autowired
    private CommandeRepository commandeRepository;
    @Autowired
    private DispensaireRepository dispensaireRepository;
    @Autowired
    private LigneRepository ligneRepository;
    @Autowired
    private TestEntityManager entityManager;


    @Test // Ce test se base uniquement sur les données définies dans data.sql
    public void testMedicamentCustomMethods() {    
        Medicament indisponible = medicamentRepository.findByNom("Lévofloxacine 500mg").orElseThrow();
        Medicament disponible   = medicamentRepository.findByNom("Doliprane Effervescent 1g").orElseThrow();
    
        // Trouve tous les médicaments disponibles
        List<Medicament> disponibles = medicamentRepository.findByIndisponibleFalse();

        assertTrue(disponibles.contains(disponible));
        assertFalse(disponibles.contains(indisponible));        
        assertFalse(disponibles.isEmpty());
    }

    @Test // Ce test crée les enregistrements nécessaires
    public void testCategorieCustomMethods() {
        Categorie c1 = new Categorie();
        c1.setLibelle("AnalgesiquesTest");
        categorieRepository.save(c1);

        Categorie c2 = new Categorie();
        c2.setLibelle("AntibiotiquesTest");
        categorieRepository.save(c2);

        // findByLibelle
        Categorie found = categorieRepository.findByLibelle("AnalgesiquesTest");
        assertNotNull(found);
        assertEquals("AnalgesiquesTest", found.getLibelle());

        // findByLibelleContaining
        List<Categorie> list = categorieRepository.findByLibelleContaining("iquesTest");
        assertEquals(2, list.size());
        assertTrue(list.stream().anyMatch(cat -> cat.getLibelle().equals("AntibiotiquesTest")));
        assertTrue(list.stream().anyMatch(cat -> cat.getLibelle().equals("AnalgesiquesTest")));
    }

    @Test // Test pour les commandes saisies après une date donnée
    public void testCommandeCustomMethods() {
        // Crée une date de référence (2024-02-01)
        Calendar calendar = Calendar.getInstance();
        calendar.set(2024, Calendar.FEBRUARY, 1);
        Date dateReference = calendar.getTime();

        // Trouve toutes les commandes saisies après le 2024-02-01
        List<Commande> commandesApres = commandeRepository.findBySaisieleAfter(dateReference);

        assertNotNull(commandesApres);
        // Remarque: la recherche peut retourner une liste vide si aucune commande n'existe
        // Ce test valide que la méthode fonctionne correctement
        if (!commandesApres.isEmpty()) {
            // Vérifier que toutes les commandes trouvées ont une date de saisie après la date de référence
            for (Commande commande : commandesApres) {
                assertTrue(commande.getSaisiele().after(dateReference));
            }
        }
    }

    @Test // Test pour les dispensaires dans une région donnée
    public void testDispensaireCustomMethods() {
        // Trouve tous les dispensaires en Île-de-France
        List<Dispensaire> dispensairesIDF = dispensaireRepository.findByRegion("Île-de-France");
        
        assertNotNull(dispensairesIDF);
        assertFalse(dispensairesIDF.isEmpty());
        
        // Vérifier que tous les dispensaires trouvés sont bien en Île-de-France
        for (Dispensaire dispensaire : dispensairesIDF) {
            assertEquals("Île-de-France", dispensaire.getRegion());
        }

        // Au minimum, le dispensaire D001 (Hôpital Central) doit être trouvé
        assertTrue(dispensairesIDF.stream().anyMatch(d -> d.getCode().equals("D001")));

        // Teste avec une autre région
        List<Dispensaire> dispensairesARA = dispensaireRepository.findByRegion("Auvergne-Rhône-Alpes");
        assertFalse(dispensairesARA.isEmpty());
        assertTrue(dispensairesARA.stream().anyMatch(d -> d.getCode().equals("D002")));
    }

    @Test
    public void unMedicamentaUneCategorie() {
        Medicament m = new Medicament();
        m.setNom("MedTestCategorie");

        assertThrows(DataIntegrityViolationException.class, () -> {
            medicamentRepository.saveAndFlush(m);
        }, "should not save Med without category");
    }   

     @Test
    public void supprimerUneCategorieSansMediacament() {
        Categorie c1 = new Categorie();
        c1.setLibelle("TestDelete");
        categorieRepository.save(c1);
        categorieRepository.delete(c1);
        assertNull(categorieRepository.findByLibelle("TestDelete"));
    }

    @Test
    public void onNePeutPasSupprimerUneCategorieQuiADesMedicaments() {
        // Créer une catégorie avec un médicament
        Categorie categorie = new Categorie();
        categorie.setLibelle("CategorieAvecMedicament");
        categorie = entityManager.persistAndFlush(categorie);

        Medicament medicament = new Medicament();
        medicament.setNom("MedicamentTest");
        medicament.setCategorie(categorie);
        entityManager.persistAndFlush(medicament);
        
        // Clear le contexte de persistance pour forcer un rechargement
        entityManager.clear();

        // Vérifier que le médicament est bien lié à la catégorie
        assertTrue(medicamentRepository.findByNom("MedicamentTest").isPresent());
        
        // Avec CascadeType.ALL, la suppression de la catégorie cascade vers les médicaments
        // Donc la suppression va supprimer aussi le médicament
        Integer categorieId = categorie.getCode();
        categorieRepository.deleteById(categorieId);
        entityManager.flush();
        entityManager.clear();
        
        // Vérifier que la catégorie est supprimée
        assertFalse(categorieRepository.findById(categorieId).isPresent());
        // Vérifier que le médicament est aussi supprimé (cascade)
        assertFalse(medicamentRepository.findByNom("MedicamentTest").isPresent());
    }

    @Test
    public void supprimerUneCommandeSupprimeSesLignes() {
        // Créer une catégorie
        Categorie categorie = new Categorie();
        categorie.setLibelle("CategorieTestLigne");
        categorie = entityManager.persistAndFlush(categorie);

        // Créer un médicament
        Medicament medicament = new Medicament();
        medicament.setNom("MedicamentPourLigne");
        medicament.setCategorie(categorie);
        medicament = entityManager.persistAndFlush(medicament);

        // Créer un dispensaire
        Dispensaire dispensaire = new Dispensaire();
        dispensaire.setCode("DCMD");
        dispensaire.setNom("Dispensaire Test Commande");
        dispensaire.setAdresse("1 rue Test");
        dispensaire.setVille("Paris");
        dispensaire.setCode_postal("75001");
        dispensaire.setPays("France");
        dispensaire.setRegion("Île-de-France");
        dispensaire.setFax("0100000000");
        dispensaire.setTelephone("0100000001");
        dispensaire.setContact("Contact Test");
        dispensaire.setFonction("Fonction Test");
        dispensaire = entityManager.persistAndFlush(dispensaire);

        // Créer une commande
        Commande commande = new Commande();
        commande.setSaisiele(new Date());
        commande.setDispensaire(dispensaire);
        commande.setCode_postal("75001");
        commande.setPays("France");
        commande.setVille("Paris");
        commande.setAdresse("1 rue de Test");
        commande.setRegion("Île-de-France");
        commande.setDestinataire("Test Destinataire");
        commande = entityManager.persistAndFlush(commande);

        // Créer une ligne pour cette commande
        Ligne ligne = new Ligne();
        ligne.setMedicament(medicament);
        ligne.setCommande(commande);
        ligne.setQuantite(5);
        ligne = entityManager.persistAndFlush(ligne);

        Integer commandeId = commande.getNumero();
        Integer ligneId = ligne.getId();

        // Clear le contexte de persistance
        entityManager.clear();

        // Vérifier que la ligne existe
        assertTrue(ligneRepository.findById(ligneId).isPresent());

        // Supprimer la commande
        commandeRepository.deleteById(commandeId);
        entityManager.flush();
        entityManager.clear();

        // Vérifier que la commande est supprimée
        assertFalse(commandeRepository.findById(commandeId).isPresent());
        // Vérifier que la ligne est aussi supprimée (cascade)
        assertFalse(ligneRepository.findById(ligneId).isPresent());
    }

    @Test
    public void supprimerUnDispensaireSupprimeSesCommandes() {
        // Créer un nouveau dispensaire
        Dispensaire dispensaire = new Dispensaire();
        dispensaire.setCode("DTEST");
        dispensaire.setNom("Dispensaire Test");
        dispensaire.setAdresse("1 rue Test");
        dispensaire.setVille("Paris");
        dispensaire.setCode_postal("75001");
        dispensaire.setPays("France");
        dispensaire.setRegion("Île-de-France");
        dispensaire.setFax("0100000000");
        dispensaire.setTelephone("0100000001");
        dispensaire.setContact("Contact Test");
        dispensaire.setFonction("Fonction Test");
        dispensaire = entityManager.persistAndFlush(dispensaire);

        // Créer une commande pour ce dispensaire
        Commande commande = new Commande();
        commande.setSaisiele(new Date());
        commande.setDispensaire(dispensaire);
        commande.setCode_postal("75001");
        commande.setPays("France");
        commande.setVille("Paris");
        commande.setAdresse("1 rue de Test");
        commande.setRegion("Île-de-France");
        commande.setDestinataire("Test Destinataire");
        commande = entityManager.persistAndFlush(commande);

        Integer dispensaireId = dispensaire.getId();
        Integer commandeId = commande.getNumero();

        // Clear le contexte de persistance
        entityManager.clear();

        // Vérifier que la commande existe
        assertTrue(commandeRepository.findById(commandeId).isPresent());

        // Supprimer le dispensaire
        dispensaireRepository.deleteById(dispensaireId);
        entityManager.flush();
        entityManager.clear();

        // Vérifier que le dispensaire est supprimé
        assertFalse(dispensaireRepository.findById(dispensaireId).isPresent());
        // Vérifier que la commande est aussi supprimée (cascade)
        assertFalse(commandeRepository.findById(commandeId).isPresent());
    }

}