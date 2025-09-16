package com.example.SPRINGAUTH.Controller;

import com.example.SPRINGAUTH.Service.AppUserDetailsService;
import com.example.SPRINGAUTH.Service.ProfileServiceImp;
import com.example.SPRINGAUTH.io.AuthRequest;
import com.example.SPRINGAUTH.io.AuthResponse;
import com.example.SPRINGAUTH.io.ResetOtpRequest;
import com.example.SPRINGAUTH.util.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {
@Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    AppUserDetailsService appUserDetailsService;
    @Autowired
    JwtUtil JwtUt;
    @Autowired
    ProfileServiceImp profileServiceImp;
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest authRequest)
    {
        try {
            authenticate(authRequest.getEmail(),authRequest.getPassword());
          UserDetails userDetails=appUserDetailsService.loadUserByUsername(authRequest.getEmail());

          String JwtToken=JwtUt.generateToken(userDetails);
            String refreshToken = JwtUt.generateRefreshToken(userDetails.getUsername());
            ResponseCookie RC=ResponseCookie.from("jwt",JwtToken)
                    .httpOnly(true)
                    .path("/")
                    .maxAge(Duration.ofDays(1))
                    .sameSite("Strict")
                    .build();
            ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                    .httpOnly(true)
                    .path("/api/refresh")
                    .maxAge(Duration.ofDays(7))
                    .sameSite("None")
                    .build();
//            return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, RC.toString(),refreshCookie.toString())
//                    .body("Jwttoken:"+JwtToken+"\nrefreshtoken:"+refreshToken);
            Map<String, Object> response = new HashMap<>();
            response.put("accessToken", JwtToken);
            response.put("refreshToken", refreshToken);
            response.put("tokenType", "Bearer");
            response.put("expiresIn", 86400);

            return ResponseEntity.ok(response);

        }

        catch(BadCredentialsException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Email or password is incorrect");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch(DisabledException ex) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", true);
            error.put("message", "Account is disabled");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }catch(Exception ex) {

                ex.printStackTrace(); // Add this
                Map<String, Object> error = new HashMap<>();
                error.put("error", true);
                error.put("message", "Authentication failed: " + ex.getMessage());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);

        }

    }

    private void authenticate(String email,String password)
    {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email,password));
    }

    @GetMapping("/is-authenticated")
   public ResponseEntity<Boolean> isauthenticated(@CurrentSecurityContext(expression ="authentication?.name")String email)
    {
     return new ResponseEntity<>(email!=null,HttpStatus.OK);
    }

    @PostMapping("/send-reset-otp")
public ResponseEntity<?> sendresetotp(@CurrentSecurityContext(expression ="authentication?.name")String email)
    {
        try
        {
            profileServiceImp.sendresetotp(email);
            return new ResponseEntity<>("email is sent",HttpStatus.OK);
        }
        catch (Exception e)
        {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
        }
    }


    @PutMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetOtpRequest resetOtpRequest)
    {
        try
        {
profileServiceImp.resetPassword(resetOtpRequest.getEmail(),resetOtpRequest.getOtp(),resetOtpRequest.getNpassword());
   return new ResponseEntity<>("Password was rest",HttpStatus.OK);
    } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,e.getMessage());
        }
    }
@PostMapping("/verify-otp")
    public void verifyotp(@CurrentSecurityContext(expression ="authentication?.name")String email,@RequestBody Map<String,Object> request)
    {
        if (request.get("otp").toString() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing details");
        }
try
{
    profileServiceImp.verifyOtp(email,request.get("otp").toString());
} catch (Exception e) {
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"couldnt verify otp");
}
    }

    @PostMapping("/send-otp")
    public void sendotp(@CurrentSecurityContext(expression ="authentication?.name")String email)
    {
        try
        {
            profileServiceImp.sendVerificationOtp(email);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"couldnt send otp");
        }
    }




    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        ResponseCookie cookie = ResponseCookie.from("jwt", "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body("Logged out successfully!");
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@CookieValue(name = "refresh_token", required = false) String refreshToken) {
        if (refreshToken == null || JwtUt.isTokenExpired(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token expired or missing");
        }
        String email = JwtUt.extractEmail(refreshToken);
        UserDetails user= appUserDetailsService.loadUserByUsername(email);
        if (!JwtUt.validateToken(refreshToken, user)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        }

        String JwtToken=JwtUt.generateToken(user);
        String newRefreshToken = JwtUt.generateRefreshToken(email);

        ResponseCookie jwt = ResponseCookie.from("jwt", JwtToken)
                .httpOnly(true)
                .path("/")
                .maxAge(Duration.ofMinutes(5))
                .sameSite("None")
                .build();

        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", newRefreshToken)
                .httpOnly(true)
                .path("/api/refresh")
                .maxAge(Duration.ofDays(7))
                .sameSite("None")

                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, jwt.toString(), refreshCookie.toString())
                .body(Map.of("message", "Tokens refreshed"));
    }


}

