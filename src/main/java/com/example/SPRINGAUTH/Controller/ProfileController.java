package com.example.SPRINGAUTH.Controller;

import com.example.SPRINGAUTH.Repository.UserRepo;
import com.example.SPRINGAUTH.Service.EmailService;
import com.example.SPRINGAUTH.Service.ProfileServiceImp;
import com.example.SPRINGAUTH.io.ProfileRequest;
import com.example.SPRINGAUTH.io.ProfileResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProfileController {
    @Autowired
    ProfileServiceImp PSI;
    @Autowired
    UserRepo repo;
    @Autowired
    EmailService emailService;
    @PostMapping("/register")
    public ResponseEntity<?> registeruser(@Valid @RequestBody ProfileRequest request)
    {
        ProfileResponse PR=null;
        try {
            PR=PSI.createProfile(request);
            emailService.sendWelcomeEmail(PR.getEmail(),PR.getName());
           return new ResponseEntity<>(PR,HttpStatus.CREATED);

       }
      catch (Exception e)
      {
return new ResponseEntity<>(e.getMessage(),HttpStatus.CONFLICT);
      }

    }

    @GetMapping("/profile")
    public ProfileResponse getprofile(@CurrentSecurityContext(expression = "authentication?.name")String email)
    {
        return PSI.getProfile(email);
    }

}