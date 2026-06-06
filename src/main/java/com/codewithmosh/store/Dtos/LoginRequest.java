package com.codewithmosh.store.Dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {
   @NotBlank(message = "Email is required")
   @Email(message = "Email must be valid")
    private String email;
   @NotBlank(message = "Password is required")
   @Size(min=6,max=25,message = "Password must be Between 6 to 25 characters long")
    private String password;
}
