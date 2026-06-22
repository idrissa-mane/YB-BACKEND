package sn.yobu.gestiondecolis.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import sn.yobu.gestiondecolis.dto.AuthenticationTelephoneResponse;
import sn.yobu.gestiondecolis.entity.User;
import sn.yobu.gestiondecolis.repository.UserRepository;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JavaMailSender mailSender;

    // Simulation d'un stockage temporaire (en prod, utilisez Redis avec expiration)
    private Map<String, String> otpStorage = new HashMap<>();

    public void sendOtp(String email) {
        // Génère un nombre entre 100000 et 999999
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);
        
        // Stockage (clé: email, valeur: otp)
        otpStorage.put(email, otp);

        // Envoi de l'e-mail
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Votre code de vérification");
        message.setText("Votre code OTP est : " + otp);
        
        mailSender.send(message);
    }

   public AuthenticationTelephoneResponse registerUser(String telephone) {
        // Vérifier si l'utilisateur existe déjà
        Optional<User> existingUser = userRepository.findByTelephone(telephone);
        
        if (existingUser.isPresent()) {      
            // Générer un token JWT (ex: "token123" pour la démo)
            String token = "token123";
            return new AuthenticationTelephoneResponse(token, telephone, "Nom d'utilisateur", "url_de_photo");
        }else { 
            // Créer un nouvel utilisateur   
            User user = new User();
            user.setTelephone(telephone);
            userRepository.save(user);
            // Générer un token JWT (ex: "token123" pour la démo)
            String token = "token123";
            return new AuthenticationTelephoneResponse(token, telephone, "Nom d'utilisateur", "url_de_photo");
        }
    } 
}   
