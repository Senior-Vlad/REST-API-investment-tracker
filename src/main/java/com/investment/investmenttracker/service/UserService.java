package com.investment.investmenttracker.service;

import com.investment.investmenttracker.exception.UserNotFoundException;
import com.investment.investmenttracker.exception.UsernameAlreadyExistsException;
import com.investment.investmenttracker.model.User;
import com.investment.investmenttracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public User getUserById(long id){
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with such an ID not found."));
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public User createUser(String username){
        String cleanUsername = username == null ? null : username.trim();

        if (cleanUsername == null || cleanUsername.isBlank()){
            throw new IllegalArgumentException("Username is mandatory");
        }

        if (userRepository.existsByUsername(cleanUsername)){
            throw new UsernameAlreadyExistsException("Username already exists.");
        }

        User user = new User(cleanUsername);
        return userRepository.save(user);
    }

    public void deleteUserById(long id){
        if (!userRepository.existsById(id)){
            throw new UserNotFoundException("User with such an ID not found.");
        }
        userRepository.deleteById(id);
    }

    public boolean existsById(long id){
        return userRepository.existsById(id);
    }
}
