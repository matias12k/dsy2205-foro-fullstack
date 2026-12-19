package com.foro.moderation;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class ModerationServiceApplicationTest {
    @Test
    void shouldDelegateApplicationStartup() {
        String[] args = {"--spring.profiles.active=test"};
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            ModerationServiceApplication.main(args);
            springApplication.verify(() -> SpringApplication.run(ModerationServiceApplication.class, args));
        }
    }
}
