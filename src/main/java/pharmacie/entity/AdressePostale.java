package pharmacie.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Classe embarquable représentant une adresse postale.
 * Utilisée dans Dispensaire et Commande.
 */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @ToString
public class AdressePostale {

    @Size(max = 255)
    @Column(length = 255)
    private String rue;

    @Column(length = 5)
    private String codePostal;

    @Size(max = 100)
    @Column(length = 100)
    private String ville;

    @Size(max = 100)
    @Column(length = 100)
    private String region;

    @Size(max = 100)
    @Column(length = 100)
    private String pays;
}
