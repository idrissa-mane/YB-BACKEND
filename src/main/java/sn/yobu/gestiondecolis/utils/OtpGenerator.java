package sn.yobu.gestiondecolis.utils;

import java.security.SecureRandom;

public class OtpGenerator {

    public static final SecureRandom secureRandom = new SecureRandom();

    public static String generateOtp(int length) {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < length; i++) {
            // Génère un chiffre entre 0 et 9
            otp.append(secureRandom.nextInt(10)); 
        }
        return otp.toString();
    }

}
