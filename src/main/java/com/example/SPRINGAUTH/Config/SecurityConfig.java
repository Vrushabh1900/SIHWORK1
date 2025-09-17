package com.example.SPRINGAUTH.Config;

//import com.example.SPRINGAUTH.Service.MyUserDetailsService;
import com.example.SPRINGAUTH.Filters.JwtFilter;
import com.example.SPRINGAUTH.Service.AppUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.authentication.configurers.userdetails.DaoAuthenticationConfigurer;
import org.springframework.security.config.annotation.web.WebSecurityConfigurer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import com.example.SPRINGAUTH.Filters.JwtFilter;
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
@Autowired
    JwtFilter jwtFilter;
    @Autowired
    AppUserDetailsService UDS;
    @Autowired
   CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    @Bean
   public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
    security.csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())

            .authorizeHttpRequests(requests->requests
                    .requestMatchers("/api/register","/api/login").permitAll()
                    .anyRequest().authenticated())
            .sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
            .exceptionHandling(ex->ex.authenticationEntryPoint(customAuthenticationEntryPoint));
    return security.build();

}

@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}


@Bean
    public AuthenticationManager authenticationManager()
{
    DaoAuthenticationProvider nig=new DaoAuthenticationProvider();
    nig.setPasswordEncoder(passwordEncoder());
    nig.setUserDetailsService(UDS);
return new ProviderManager(nig);
}
}
