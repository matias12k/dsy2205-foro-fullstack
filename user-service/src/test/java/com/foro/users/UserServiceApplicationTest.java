package com.foro.users;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class UserServiceApplicationTest {

    @Test
    void shouldDelegateApplicationStartup() {
        String[] args = {"--spring.profiles.active=test"};
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            UserServiceApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(UserServiceApplication.class, args));
        }
    }
}
