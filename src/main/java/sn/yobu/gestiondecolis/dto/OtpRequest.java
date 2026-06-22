package sn.yobu.gestiondecolis.dto;

public class OtpRequest {
    private String telephone;

    // Constructeur
    public OtpRequest() {}

    public OtpRequest(String telephone) {
        this.telephone = telephone;
    }

    // Getter et Setter
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }  
}
