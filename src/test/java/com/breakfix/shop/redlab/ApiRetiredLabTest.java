package com.breakfix.shop.redlab;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiRetiredLabTest {
    @Test
    void acceptsOnlyTheCompletePolicy() {
        var lab = new ApiRetiredLab().apiRetiredLab();
        assertEquals("api-retired", lab.lesson().id());
        var result = lab.run(1);
        assertTrue(result.passed());
        assertEquals(4, result.checks().size());
        assertEquals("Да", result.checks().getFirst().observed());
        assertTrue(result.checks().stream().skip(1).allMatch(c -> c.observed().equals("Нет")));
        assertFalse(lab.run(0).passed());
        assertFalse(lab.run(2).passed());
    }
}
