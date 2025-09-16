package com.example.SPRINGAUTH.Service;

import com.example.SPRINGAUTH.Models.Users;
import com.example.SPRINGAUTH.Repository.UserRepo;
import com.example.SPRINGAUTH.io.ProfileRequest;
import com.example.SPRINGAUTH.io.ProfileResponse;
import lombok.RequiredArgsConstructor;
import org.aspectj.apache.bcel.classfile.annotation.RuntimeInvisAnnos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@RequiredArgsConstructor
@Service
public class ProfileServiceImp implements ProfileService{


    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    UserRepo userRepo;
    @Autowired
   EmailService es;

//    @Override
//    public String createProfile(ProfileRequest request) {
//        Users returnprofile=converttousers(request);
//       if(!userRepo.existsByEmail(request.getEmail()))
//       { returnprofile= userRepo.save(returnprofile);
//       return "profile created";}
//        throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
//    }


    public ProfileResponse createProfile(ProfileRequest request) {
       Users returnprofile=converttousers(request);
       if(!userRepo.existsByEmail(request.getEmail()))
       { returnprofile= userRepo.save(returnprofile);
       return converttoPR(returnprofile);}
     throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
    }

@Override
public ProfileResponse getProfile(String email) {
Users user=userRepo.findByEmail(email)
        .orElseThrow(()-> new UsernameNotFoundException("Email isnt found:"+email));
return converttoPR(user);
}

    @Override
    public void sendresetotp(String email) {
Users user=userRepo.findByEmail(email)
        .orElseThrow(()->new UsernameNotFoundException("Email not found:"+email));
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        long expiryTime = System.currentTimeMillis() + (15 * 60 * 1000);
user.setResetOtp(otp);
user.setResetOtpExpireAt(expiryTime);
userRepo.save(user);
        try{
            es.sendResetOtpEmail(user.getEmail(), otp);
        } catch(Exception ex) {
            throw new RuntimeException("Unable to send email");
        }
    }

    @Override
    public void resetPassword(String email, String otp, String newp) {
        Users user= userRepo.findByEmail(email)
                .orElseThrow(()->new UsernameNotFoundException("Email not found:"+email));
        if (user.getResetOtp() == null || !user.getResetOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getResetOtpExpireAt() < System.currentTimeMillis()) {
            throw new RuntimeException("OTP Expired");
        }

        user.setPassword(passwordEncoder.encode(newp));
        user.setResetOtp(null);
        user.setResetOtpExpireAt(0L);

      userRepo.save(user);
    }

    @Override
    public void sendVerificationOtp(String email) {
Users user= userRepo.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("email not found"+email));
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        long expiryTime = System.currentTimeMillis() + (24*60 * 60 * 1000);
        user.setVerifyOtp(otp);
        user.setVerifyOtpExpireAt(System.currentTimeMillis()+expiryTime);
        userRepo.save(user);
try
    {
        es.sendotpemail(email,user.getVerifyOtp());
    }
catch(Exception e)
{
    throw new RuntimeException("failed to send otp");

}
    }

    @Override
    public void verifyOtp(String email, String otp) {
Users user=userRepo.findByEmail(email).orElseThrow(()->new UsernameNotFoundException("email is not found"+email));
        if (user.getVerifyOtp() == null || !user.getVerifyOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (user.getVerifyOtpExpireAt() < System.currentTimeMillis()) {
            throw new RuntimeException("OTP Expired");
        }

        user.setIsAccountVerified(true);
        user.setVerifyOtp(null);
        user.setVerifyOtpExpireAt(0L);

        userRepo.save(user);
    }



    private ProfileResponse converttoPR(Users returnprofile) {
        return ProfileResponse.builder()
                .email(returnprofile.getEmail())
                .name(returnprofile.getName())
                .userId(returnprofile.getUserId())
                .isAccountVerified(returnprofile.getIsAccountVerified())
                .build();
    }

    private Users converttousers(ProfileRequest request) {
        return Users.builder()
                .email(request.getEmail())
                .userId(UUID.randomUUID().toString())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .isAccountVerified(false)
                .resetOtpExpireAt(0L)
                .verifyOtp(null)
                .verifyOtpExpireAt(0L)
                .resetOtp(null)
                .build();

    }


}
