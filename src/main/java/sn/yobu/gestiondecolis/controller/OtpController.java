package sn.yobu.gestiondecolis.controller;

import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import sn.yobu.gestiondecolis.service.AuthService;
import sn.yobu.gestiondecolis.service.OtpRedisService;
import sn.yobu.gestiondecolis.service.SmsService;
import sn.yobu.gestiondecolis.utils.OtpGenerator;
import sn.yobu.gestiondecolis.dto.ApiResponse;
import sn.yobu.gestiondecolis.dto.OtpRequest;
import sn.yobu.gestiondecolis.dto.VerifyOtpRequest;   

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class OtpController {

    private final OtpRedisService otpRedisService;
    private final SmsService smsService;
    private final AuthService authService;



    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody OtpRequest otpRequest) {   
       try {
            // Générer l'OTP   
            String otp = OtpGenerator.generateOtp(6);

            // Stocker l'OTP dans Redis
            otpRedisService.saveOtp(otpRequest.getTelephone(), otp);

            // Envoyer l'OTP par SMS
            smsService.sendSms(otpRequest.getTelephone(), "Votre code OTP est " + otp);

            return ResponseEntity.ok(new ApiResponse(true, "Code envoyé avec succès")); //
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(new ApiResponse(false, "Erreur lors de l'envoi de l'OTP: " + e.getMessage()));          
        }
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest verifyOtpRequest) {
        
        try {
            // Vérifier si le numéro est bloqué en raison de tentatives échouées
            if (otpRedisService.isBlocked(verifyOtpRequest.getTelephone())) {       
                return ResponseEntity.status(HttpStatus.FORBIDDEN) // Génère l'erreur HTTP 403
                    .body(new ApiResponse(false, "Nombre maximum de tentatives atteint. Veuillez réessayer plus tard."));

            }       
 
            // Valider l'OTP        
            boolean isValid = otpRedisService.validateOtp(verifyOtpRequest.getTelephone(), verifyOtpRequest.getOtp());     
            if (isValid) {
                // Supprimer l'OTP et réinitialiser les tentatives après validation réussie
                otpRedisService.deleteOtp(verifyOtpRequest.getTelephone());
                otpRedisService.resetAttempts(verifyOtpRequest.getTelephone());
                return ResponseEntity.ok(authService.registerUser(verifyOtpRequest.getTelephone()));
            } else {
                // Incrémenter les tentatives de validation en cas d'échec
                otpRedisService.incrementAttempts(verifyOtpRequest.getTelephone());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                     .body(new ApiResponse(false, "OTP invalide"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(new ApiResponse(false, "Erreur lors de la vérification de l'OTP: " + e.getMessage()));
        }
    }


    //Tster OTP
    @PostMapping("/test-otp")
    public ResponseEntity<?> testOtp(@RequestBody Map<String, String> payload) {
        // Récupère la valeur associée à la clé "telephone" dans le JSON
        String telephone = payload.get("telephone");
        
        if (telephone == null || telephone.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le numéro est absent du JSON"));
        }

        System.out.println("Numéro reçu avec succès : " + telephone);

        // Simulation de réponse JSON
        return ResponseEntity.ok(Map.of(
            "status", "SUCCESS",
            "message", "Code envoyé au " + telephone,
            "otp", "123456" // À retirer plus tard pour la sécurité
        ));
    }

    @GetMapping("/bonjour")
    public String direBonjour() {
        return "Hello World from Spring Boot!";
    }


}