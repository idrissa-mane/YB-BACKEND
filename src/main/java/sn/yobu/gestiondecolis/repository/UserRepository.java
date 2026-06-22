package sn.yobu.gestiondecolis.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import sn.yobu.gestiondecolis.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // Les méthodes de base sont déjà incluses (save(), findAll(), etc.)    

    Optional<User> findByTelephone(String telephone);
}
