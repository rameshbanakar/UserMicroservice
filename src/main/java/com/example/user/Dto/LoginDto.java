package com.example.user.Dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LoginDto {
    @NotNull
    private String email;
    @NotNull
    private String password;
}
