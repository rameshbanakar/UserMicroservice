package com.example.user.Dto;

import com.example.user.Model.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class SingupDto {
    @NotNull
    private String email;
    @NotNull
    private String name;
    @NotBlank(message = "Password is required and cannot be blank")
    @Size(min = 8, max = 30, message = "Password must be between 8 and 30 characters")
    private String password;
    private String role;
}
