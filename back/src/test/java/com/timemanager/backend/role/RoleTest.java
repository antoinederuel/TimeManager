package com.timemanager.backend.role;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleTest {

    @Test
    void lombokShouldGenerateGettersAndSetters() {
        Role r = new Role();
        r.setId("r1");
        r.setName("ADMIN");

        assertEquals("r1", r.getId());
        assertEquals("ADMIN", r.getName());

        Role r2 = new Role("ADMIN");
        r2.setId("r1");
        assertEquals(r, r2);
        assertTrue(r.toString().contains("ADMIN") || r.toString().contains("r1"));
    }
}

