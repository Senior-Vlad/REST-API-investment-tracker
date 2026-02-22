package com.investment.investmenttracker.service;

import com.investment.investmenttracker.exception.UserNotFoundException;
import com.investment.investmenttracker.exception.UsernameAlreadyExistsException;
import com.investment.investmenttracker.model.User;
import com.investment.investmenttracker.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_throwsWhenNotFound() {
        long id = 123L;
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(id));

        verify(userRepository, times(1)).findById(id);
    }

    @Test
    void createUser_throwsWhenBlank() {
        assertThrows(IllegalArgumentException.class, () -> userService.createUser("   "));

        verifyNoInteractions(userRepository);
    }

    @Test
    void createUser_throwsWhenUsernameExists() {
        when(userRepository.existsByUsername("test")).thenReturn(true);

        assertThrows(UsernameAlreadyExistsException.class, () -> userService.createUser("test"));

        verify(userRepository, times(1)).existsByUsername("test");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_savesTrimmedUsername() {
        when(userRepository.existsByUsername("test")).thenReturn(false);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User saved = userService.createUser("  test  ");

        assertEquals("test", saved.getUsername());
        verify(userRepository, times(1)).existsByUsername("test");
        verify(userRepository, times(1)).save(any(User.class));
    }
}
