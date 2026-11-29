package com.example.user.Controller;

import com.example.user.Dto.*;
import com.example.user.Exceptions.EmailAlreadyExistsException;
import com.example.user.Exceptions.InvalidCredentialsException;
import com.example.user.Exceptions.UserNotFound;
import com.example.user.Model.Role;
import com.example.user.Service.JWTService;
import com.example.user.Service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JWTService jwtService;

    @PostMapping("/login")
    public ResponseEntity<?> userLogin(@RequestBody LoginDto loginDto){
        try{
            UserResponseDto userResponseDto=userService.userLogin(loginDto.getEmail(),loginDto.getPassword());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(userResponseDto);
        } catch (InvalidCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message",e.getMessage()));
        } catch (UserNotFound e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",e.getMessage()));
        }
        catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",e.getMessage()));
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<?> singup(@Valid @RequestBody SingupDto singupDto){
        try{
            System.out.println(singupDto);
            UserResponseDto userResponseDto=userService.userSingup(singupDto.getEmail(),singupDto.getPassword(),singupDto.getName(),singupDto.getRole());
            return ResponseEntity.status(HttpStatus.CREATED).body(userResponseDto);
        } catch (InvalidCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", e.getMessage()));
        }
        catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message",e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message",e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> profile(Authentication authentication){
        UserDto userProfile=userService.profile(authentication.getName());
        if(userProfile==null){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(userProfile);
    }

    @GetMapping("/validate")
    public ResponseEntity<?> validateUser(@RequestHeader("Authorization") String authHeader){
        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        try{
            String token = authHeader.substring("Bearer ".length());
            Claims claims = jwtService.validateAndParse(token);
            UserDto userDto = new UserDto();
            userDto.setEmail(claims.getSubject());
            userDto.setRole(Role.valueOf(claims.get("role", String.class)));
            return new ResponseEntity<>(userDto, HttpStatus.OK);
        }catch (JwtException ex){
            return  new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }catch (Exception ex){
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }
}
