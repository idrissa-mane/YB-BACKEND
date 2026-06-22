package sn.yobu.gestiondecolis.service;

import org.springframework.stereotype.Service;

@Service
public class SmsService {

    public void sendSms(String telephone, String message) {
        // Logique d'envoi de SMS (ex: via Orange, Twilio, etc.)
        System.out.println("Envoi du SMS à " + telephone + ": " + message);
    }       
}
