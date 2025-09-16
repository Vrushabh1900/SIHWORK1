package com.example.SPRINGAUTH.Service;

import com.fasterxml.jackson.databind.introspect.SimpleMixInResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;
@Service
public class EmailService {
    @Autowired
    JavaMailSender javaMailSender;
    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    public void sendWelcomeEmail(String toEmail, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Welcome to Our Platform");
        message.setText("Hello "+name+",\n\nThanks for registering with us nigger!\n\nRegards,\nAuthify Team");
        javaMailSender.send(message);
    }

    public void sendResetOtpEmail(String email, String otp) {
        SimpleMailMessage smp=new SimpleMailMessage();
        smp.setFrom(fromEmail);
        smp.setTo(email);
        smp.setSubject("Password reset otp");
        smp.setText("Your OTP for resetting your password is "+otp+". Use this OTP to proceed with resetting your password.");
        javaMailSender.send(smp);
    }

    public void sendotpemail(String toEmail, String otp)
    {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Verification otp");
        message.setText("your verification otp is :"+otp);
        javaMailSender.send(message);
    }

}
