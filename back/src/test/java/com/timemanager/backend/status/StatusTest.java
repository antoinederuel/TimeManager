package com.timemanager.backend.status;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StatusTest {

    @Test
    void lombokShouldGenerateGettersAndSetters() {
        Status s = new Status();
        s.setId("s1");
        s.setName("Waiting");

        assertEquals("s1", s.getId());
        assertEquals("Waiting", s.getName());

        Status s2 = new Status("Waiting");
        s2.setId("s1");
        assertEquals(s, s2);
        assertTrue(s.toString().contains("Waiting") || s.toString().contains("s1"));
    }
}

