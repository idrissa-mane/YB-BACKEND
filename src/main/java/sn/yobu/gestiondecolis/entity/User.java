package sn.yobu.gestiondecolis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String telephone;

    @Column(nullable = true)
    private String nom;

    // Constructeurs   
    public User() { 
    }
    public User(String telephone, String nom) {
        this.telephone = telephone;
        this.nom = nom; 
    }

    // Getters et Setters
    public String getNom() {
        return nom;
    }
    public void setNom(String nom) {
        this.nom = nom;
    }

    public Long getId() {
        return id;
    }  
    public void setId(Long id) {
        this.id = id;
    } 
    public String getTelephone() {
        return telephone;
    }
    public void setTelephone(String telephone) {    
        this.telephone = telephone;
    }
}
