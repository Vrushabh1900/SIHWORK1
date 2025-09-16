package com.example.SPRINGAUTH.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.security.oauth2.resource.OAuth2ResourceServerProperties;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

//    @Value("${jwt.secret.key}")
    String SECRET_KEY="hF92L+89mYVYwNzrI6A4cQzGhI9sUTgm8pVzKRso6mE=";

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String username) {
        return Jwts.builder()
                .claims(claims)
                .subject(username)//username=email
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) //10  hour expiration
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();

    }

    private String generatekey() throws NoSuchAlgorithmException {
       KeyGenerator KG= KeyGenerator.getInstance("HmacSHA256");
        SecretKey SK=KG.generateKey();
        return Encoders.BASE64.encode(SK.getEncoded());
    }
    private SecretKey getKeyy()
    {
//    byte[] skey= Decoders.BASE64.decode(secretkey);
        byte[] skey= Base64.getDecoder().decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(skey);
    }
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKeyy())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String email = extractEmail(token);
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public String generateRefreshToken(String email) {
        Map<String,Object> claims=new HashMap<>();
        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration((new Date(System.currentTimeMillis()+1000*60*7)))
                .and()
                .signWith(getKeyy())
                .compact();
    }

}
