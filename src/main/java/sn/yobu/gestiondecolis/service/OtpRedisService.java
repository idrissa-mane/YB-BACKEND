package sn.yobu.gestiondecolis.service;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class OtpRedisService {

    @Autowired
    private StringRedisTemplate redisTemplate;  

    private static final String PREFIX = "OTP:";

    // Stocker le code (Expire en 5 minutes)
    public void saveOtp(String telephone, String code) {
       redisTemplate.opsForValue().set(PREFIX + telephone, code, 5, TimeUnit.MINUTES);      
    }

    // Récupérer le code
    public String getOtp(String telephone) {
        return redisTemplate.opsForValue().get(PREFIX + telephone);
    }

    // Valider le code
    public boolean validateOtp(String telephone, String code) {
        String storedCode = getOtp(telephone);
        return code.equals(storedCode);
    }

    // Supprimer le code après validation
    public void deleteOtp(String telephone) {
        redisTemplate.delete(PREFIX + telephone);       
    }

    // Gérer les tentatives de validation (ex: bloquer après 3 échecs)   
    public boolean isBlocked(String telephone) {
        String attempts = redisTemplate.opsForValue().get("ATTEMPTS:" + telephone);
        return attempts != null && Integer.parseInt(attempts) >= 3;
    }

    // Incrémenter les tentatives de validation 
    public void incrementAttempts(String telephone) {
        String key = "ATTEMPTS:" + telephone;
        redisTemplate.opsForValue().increment(key);
        // Réinitialiser après 15 minutes
        redisTemplate.expire(key, 15, TimeUnit.MINUTES); 
    }  
    
    // Réinitialiser les tentatives après succès ou expiration
    public void resetAttempts(String telephone) {
        redisTemplate.delete("ATTEMPTS:" + telephone);      
    }
}
