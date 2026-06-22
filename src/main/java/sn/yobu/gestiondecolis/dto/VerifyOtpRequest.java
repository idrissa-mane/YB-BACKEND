package sn.yobu.gestiondecolis.dto;

public class VerifyOtpRequest {

    private String telephone;
    private String otp;

    // Constructeur
    public VerifyOtpRequest() {}

    public VerifyOtpRequest(String telephone, String otp) {
        this.telephone = telephone;
        this.otp = otp;
    }

    // Getters et Setters
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }  

}
