package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.enums.UserStatus;
import com.revaztutarashvili.spotify.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminServiceImpl adminService;

    @Test
    @DisplayName("მომხმარებლის დაბლოკვა წარმატებით ადმინის მიერ")
    void blockUser_Success() {
        // Arrange
        User user = new User();
        user.setStatus(UserStatus.ACTIVE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        adminService.blockUser(1L);

        // Assert
        verify(userRepository, times(1)).save(user);
        assertEquals(UserStatus.BLOCKED, user.getStatus());
    }

    @Test
    @DisplayName("მომხმარებლის Soft Delete წარმატებით ადმინის მიერ")
    void deleteUser_Success_PerformsSoftDelete() {
        // Arrange
        User user = new User();
        user.setDeleted(false);
        user.setStatus(UserStatus.ACTIVE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        adminService.deleteUser(1L);

        // Assert
        verify(userRepository, times(1)).save(user);
        assertEquals(true, user.isDeleted());
        assertEquals(UserStatus.DELETED, user.getStatus());
    }
}