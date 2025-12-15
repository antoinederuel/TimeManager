package com.timemanager.backend.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChangePasswordRequestTest {

    @Test
    void lombokAccessorsWork() {
        ChangePasswordRequest req = new ChangePasswordRequest("oldPass1","NewPass1");
        assertEquals("oldPass1", req.getCurrentPassword());
        assertEquals("NewPass1", req.getNewPassword());

        ChangePasswordRequest req2 = new ChangePasswordRequest("oldPass1","NewPass1");
        assertEquals(req, req2);
        assertTrue(req.toString().contains("oldPass1") || req.toString().contains("NewPass1"));
    }
}

