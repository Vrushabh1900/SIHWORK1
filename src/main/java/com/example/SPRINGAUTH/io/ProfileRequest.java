package com.example.SPRINGAUTH.io;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProfileRequest {

   @NotBlank(message="nigga put something")
    private String name;
   @Email
   @NotNull
    private String email;
   @Min(5)
    private String password;
    @Min(10)
   private String phonenumber;
}
