package com.timemanager.backend.clock;

import com.timemanager.backend.status.Status;
import com.timemanager.backend.user.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ClockTest {

    @Test
    void lombokShouldGenerateGettersAndSetters() {
        Clock c = new Clock();
        c.setId("c1");
        User u = new User(); u.setId("u1");
        c.setUser(u);
        c.setClockDate("2025-10-24");
        LocalDateTime in = LocalDateTime.of(2025,10,24,9,0);
        LocalDateTime out = LocalDateTime.of(2025,10,24,17,0);
        c.setClockIn(in);
        c.setClockOut(out);
        Status s = new Status(); s.setName("Waiting");
        c.setStatus(s);
        User mgr = new User(); mgr.setId("m1"); c.setValidateBy(mgr);
        c.setCommentaire("Justif");

        assertEquals("c1", c.getId());
        assertEquals(u, c.getUser());
        assertEquals("2025-10-24", c.getClockDate());
        assertEquals(in, c.getClockIn());
        assertEquals(out, c.getClockOut());
        assertEquals(s, c.getStatus());
        assertEquals(mgr, c.getValidateBy());
        assertEquals("Justif", c.getCommentaire());
        assertTrue(c.toString().contains("c1") || c.toString().contains("Justif"));
    }
}

