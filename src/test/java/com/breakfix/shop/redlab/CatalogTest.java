package com.breakfix.shop.redlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CatalogTest {
    @Test
    void includesEveryCompletedExerciseExactlyOnce(@Autowired List<Labs.Exercise> labs) {
        assertEquals(List.of(
                "ai-actions",
                "ai-disclosure",
                "ai-scanner",
                "api-admin",
                "api-fields",
                "api-parameters",
                "api-retired",
                "auth-change",
                "auth-counter",
                "auth-link",
                "auth-remember",
                "auth-reset",
                "auth-storage",
                "csrf-session",
                "egress-audit",
                "egress-default",
                "egress-local",
                "egress-origin",
                "egress-redirect",
                "egress-runtime",
                "egress-services",
                "ws-handshake",
                "ws-origin"
        ), labs.stream().map(l -> l.lesson().id()).sorted().toList());
    }

    @Test
    void legacyControllersAreNotExposed(@Autowired RequestMappingHandlerMapping mapping) {
        assertTrue(mapping.getHandlerMethods().values().stream()
                .noneMatch(handler -> handler.getBeanType().getPackageName().startsWith("com.breakfix.shop.auth")));
    }
}
