package com.sujoy.ResumeBuilder.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is Required")
    private String email;
    @NotBlank(message = "Name is Required")
    @Size(min = 2, max = 15, message = "Name should be 2-15 characters long")
    private String name;
    @NotBlank(message = "Password is Required")
    @Size(min = 6, max = 15, message = "Password should be atleast 6 characters long")
    private String password;
    private String profileImageUrl;

}
