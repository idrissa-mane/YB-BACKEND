package sn.yobu.gestiondecolis.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthenticationTelephoneResponse {

    private String token;          // Le jeton JWT pour Angular
    private String phoneNumber;    // Le numéro de téléphone de l'utilisateur
    private String name;      // Optionnel : pour l'affichage sur l'accueil
    private String profilePicture;       // Optionnel : pour l'affichage sur l'accueil    
}
