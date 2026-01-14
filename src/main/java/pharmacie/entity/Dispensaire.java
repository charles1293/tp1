package pharmacie.entity;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.LinkedList;
import java.util.List;

/**
 * Entité représentant un dispensaire (établissement de santé).
 * Un dispensaire peut passer plusieurs commandes.
 */
@Entity
@Getter @Setter @NoArgsConstructor @RequiredArgsConstructor @ToString
public class Dispensaire {

    @Id
    @NonNull
    @Size(min = 1, max = 10)
    @Column(length = 10)
    private String code;

    @NonNull
    
    @Size(min = 1, max = 255)
    @Column(length = 255)
    private String nom;

    @Size(max = 100)
    @Column(length = 100)
    private String contact;

    @Size(max = 100)
    @Column(length = 100)
    private String fonction;

    @Column(length = 20)
    private String telephone;

    @Column(length = 20)
    private String fax;

    @Embedded
    @Valid
    private AdressePostale adresse;

    @ToString.Exclude
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "dispensaire")
    private List<Commande> commandes = new LinkedList<>();
}
