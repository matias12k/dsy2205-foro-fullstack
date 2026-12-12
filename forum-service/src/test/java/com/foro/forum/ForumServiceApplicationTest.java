package com.foro.forum;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class ForumServiceApplicationTest {

    @Test
    void shouldDelegateApplicationStartup() {
        String[] args = {"--spring.profiles.active=test"};
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            ForumServiceApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(ForumServiceApplication.class, args));
        }
    }
}
