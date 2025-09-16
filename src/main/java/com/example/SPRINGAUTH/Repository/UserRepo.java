package com.example.SPRINGAUTH.Repository;

import com.example.SPRINGAUTH.Models.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepo extends JpaRepository<Users,Integer>  {


    public boolean existsByEmail(String email);


    Optional<Users> findByEmail(String email);


}
