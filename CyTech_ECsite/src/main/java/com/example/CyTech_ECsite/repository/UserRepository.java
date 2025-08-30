package com.example.CyTech_ECsite.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.CyTech_ECsite.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUserNameAndEmail(String userName, String email);

    List<User> findByUserNameContaining(String userName);
    
    Optional<User> findByUserName(String userName);
}
