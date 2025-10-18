package com.revaztutarashvili.spotify.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        // Manually instantiate the service to inject the @Value field
        emailService = new EmailServiceImpl(mailSender, "noreply@spotify.com");
    }

    @Test
    @DisplayName("ვერიფიკაციის იმეილის გაგზავნა წარმატებით")
    void sendVerificationEmail_Success() {
        // Arrange
        String toEmail = "test@example.com";
        String token = "123456";
        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);

        // Act
        emailService.sendVerificationEmail(toEmail, token);

        // Assert
        verify(mailSender, times(1)).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertEquals("noreply@spotify.com", sentMessage.getFrom());
        assertEquals(toEmail, sentMessage.getTo()[0]);
        assertEquals("Spotify - Email Verification", sentMessage.getSubject());
        assertEquals("Your verification code is: 123456. This code will expire in 24 hours.", sentMessage.getText());
    }
}