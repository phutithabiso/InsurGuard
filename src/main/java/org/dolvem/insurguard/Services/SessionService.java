package org.dolvem.insurguard.Services;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    /**
     * Changes the current session ID without losing the session data.
     * Call this after successful authentication.
     */
    public void rotateSessionId(HttpServletRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("HTTP request is required");
        }

        HttpSession session = request.getSession(false);

        if (session == null) {
            throw new IllegalStateException("No active session exists");
        }

        request.changeSessionId();
    }

    /**
     * Invalidates the current session and removes its stored attributes.
     * Call this during logout.
     */
    public void invalidateSession(HttpServletRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("HTTP request is required");
        }

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }
    }
}
