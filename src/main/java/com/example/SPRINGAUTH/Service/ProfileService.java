package com.example.SPRINGAUTH.Service;

import com.example.SPRINGAUTH.io.ProfileRequest;
import com.example.SPRINGAUTH.io.ProfileResponse;

public interface ProfileService {
   ProfileResponse createProfile(ProfileRequest request);
    ProfileResponse getProfile(String email);
void sendresetotp(String email);
void resetPassword(String email,String otp,String newp);
    void sendVerificationOtp(String email);

    void verifyOtp(String email, String otp);

}
