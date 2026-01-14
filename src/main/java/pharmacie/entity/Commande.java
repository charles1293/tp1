package pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;

/**
 * Entité représentant une commande de médicaments.
 * Une commande est passée par un dispensaire et contient plusieurs lignes.
 */
@Entity
@Getter @Setter @NoArgsConstructor @RequiredArgsConstructor @ToString
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE) // la clé est auto-générée par la BD, On ne veut pas de "setter"
    private Integer numero;

    @NonNull
    @PastOrPresent
    private LocalDate saisiele;

    @PastOrPresent
    private LocalDate envoyeele;

    @PositiveOrZero
    @Digits(integer = 10, fraction = 2)
    private BigDecimal port;

    @NonNull
    @Size(max = 255)
    @Column(length = 255)
    private String destinataire;

    @Embedded
    @Valid
    private AdressePostale adresseLivraison;

    @PositiveOrZero
    @DecimalMax(value = "100.00")
    @Digits(integer = 3, fraction = 2)
    private BigDecimal remise;

    @ToString.Exclude
    @ManyToOne(optional = false)
    @NonNull
    private Dispensaire dispensaire;

    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "commande")
    private List<Ligne> lignes = new LinkedList<>();
}
