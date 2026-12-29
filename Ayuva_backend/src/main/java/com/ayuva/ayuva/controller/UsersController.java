package com.ayuva.ayuva.controller;

import com.ayuva.ayuva.dto.LoginRequest;
import com.ayuva.ayuva.dto.LoginResponse;
import com.ayuva.ayuva.dto.UserUpdateRequest;
import com.ayuva.ayuva.entity.Users;
import com.ayuva.ayuva.service.UsersService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UsersController {
    private final UsersService usersService;

    public UsersController(UsersService usersService)
    {
        this.usersService=usersService;
    }

    //registration endpoint
    @PostMapping
    public Users registerUser(@Valid @RequestBody Users user)
    {
        return usersService.createUser(user);
    }

    //endpoint to get all users
    @GetMapping
    public List<Users> fetchAllUsers()
    {
        return usersService.getAllUsers();
    }

    //endpoint to get user by id
    @GetMapping("/{id}")
    public Users fetchUserById(@PathVariable Long id)
    {
        return usersService.getUserById(id);
    }

    //endpoint to update user details
    @PutMapping("/{id}")
    public Users editUser(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest user)
    {
        return usersService.updateUser(id, user);
    }

    //endpoint to delete user
    @DeleteMapping("/{id}")
    public String removeUser(@PathVariable Long id)
    {
        usersService.deleteUser(id);
        return "User deleted successfully.";
    }

    //login endpoint
    @PostMapping("/login")
    public LoginResponse loginUser(@Valid @RequestBody LoginRequest loginRequest)
    {
        return usersService.login(loginRequest);
    }
}
