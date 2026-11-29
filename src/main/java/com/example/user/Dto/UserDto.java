package com.example.user.Dto;


import com.example.user.Model.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDto {
    private String name;
    private String email;
    private Role role;
}
