package com.example.patientservice.controller;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.context.scope.refresh.RefreshScope;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.MapPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WelcomeControllerRefreshTest {
    @Test
    void welcomeChangesAfterRefreshWithoutRestartingContext() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("welcome-config",
                    Map.of("app.welcome", "Chào mừng tới BV RikkeiAcademy")));
            context.register(ScopeConfig.class, WelcomeController.class);
            context.refresh();

            long startupDate = context.getStartupDate();
            WelcomeController controller = context.getBean(WelcomeController.class);
            assertEquals("Chào mừng tới BV RikkeiAcademy", controller.welcome());

            context.getEnvironment().getPropertySources().replace("welcome-config",
                new MapPropertySource("welcome-config",
                    Map.of("app.welcome", "Chào mừng tới BV RikkeiEducation")));
            context.getBean(RefreshScope.class).refreshAll();

            assertEquals("Chào mừng tới BV RikkeiEducation", controller.welcome());
            assertEquals(startupDate, context.getStartupDate());
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class ScopeConfig {
        @Bean
        static RefreshScope refreshScope() {
            return new RefreshScope();
        }
    }
}
