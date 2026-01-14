package pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

/**
 * Entité représentant une ligne de commande.
 * Une ligne associe une commande à un médicament avec une quantité.
 */
@Entity
@Getter @Setter @NoArgsConstructor @RequiredArgsConstructor @ToString
public class Ligne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // la clé est auto-générée par la BD, On ne veut pas de "setter"
    private Long id;

    @NotNull
    @Positive
    private Integer quantite;

    @ToString.Exclude
    @ManyToOne(optional = false)
    @NonNull
    private Commande commande;

    @ToString.Exclude
    @ManyToOne(optional = false)
    @NonNull
    private Medicament medicament;
}
