package com.ayuva.ayuva.service;

import com.ayuva.ayuva.dto.LoginRequest;
import com.ayuva.ayuva.dto.LoginResponse;
import com.ayuva.ayuva.dto.UserUpdateRequest;
import com.ayuva.ayuva.entity.Users;
import com.ayuva.ayuva.exception.InvalidCredentialsException;
import com.ayuva.ayuva.exception.UserNotFoundException;
import com.ayuva.ayuva.repository.UsersRepository;
import com.ayuva.ayuva.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.ayuva.ayuva.exception.EmailAlreadyExistsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class UsersService {
    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UsersService (UsersRepository usersRepository, PasswordEncoder passwordEncoder, JwtService jwtService)
    {
        this.usersRepository=usersRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
    }

    public Users createUser(Users user)
    {
        if (usersRepository.existsByEmail(user.getEmail()))
        {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("General User");
        user.setVerificationStatus("Not Requested");

        return usersRepository.save(user);
    }

    //retrieving all users
    public List<Users> getAllUsers()
    {
        return usersRepository.findAll();
    }

    //retrieving user by id
    public Users getUserById(Long id) {
        return usersRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with ID: "+id));
    }

    //updating user
    public Users updateUser(Long id, UserUpdateRequest updatedUser)
    {
        Users existingUser= usersRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException("User not found with ID: " +id));

        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setDateOfBirth(updatedUser.getDateOfBirth());
        existingUser.setGender(updatedUser.getGender());
        existingUser.setProfilePicture(updatedUser.getProfilePicture());

        return usersRepository.save(existingUser);
    }

    //deleting user
    public void deleteUser(Long id)
    {
       Users user= usersRepository.findById(id).
               orElseThrow(()-> new UserNotFoundException("User not found with ID: "+ id));

       usersRepository.delete(user);
    }

    //user login
    public LoginResponse login(LoginRequest loginRequest)
    {
        Users user= usersRepository.findByEmail(loginRequest.getEmail()).
                orElseThrow(()-> new InvalidCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
        {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        LoginResponse loginResponse= new LoginResponse();

        //setting the fields in login response with user's data
        loginResponse.setUserId(user.getUserId());
        loginResponse.setFirstName(user.getFirstName());
        loginResponse.setLastName(user.getLastName());
        loginResponse.setEmail(user.getEmail());
        loginResponse.setDateOfBirth(user.getDateOfBirth());
        loginResponse.setGender(user.getGender());
        loginResponse.setProfilePicture(user.getProfilePicture());
        loginResponse.setRole(user.getRole());
        loginResponse.setVerificationStatus(user.getVerificationStatus());

        loginResponse.setAccessToken(jwtService.generateToken(user));
        loginResponse.setRefreshToken(jwtService.generateRefreshToken(user));

        return loginResponse;
    }
}
