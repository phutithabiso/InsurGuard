
package org.dolvem.insurguard.Services.implementation;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PendingAuthenticationSessionService {

    public static final String PENDING_AUTHENTICATION_ATTRIBUTE = "INSURGUARD_PENDING_AUTHENTICATION";

    public PendingAuthentication create(HttpServletRequest request, UUID customerId
    ) {
        if (request == null || customerId == null) {
            throw new IllegalArgumentException("Request and customer ID are required");
        }
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        PendingAuthentication pending = PendingAuthentication.create(customerId);
        session.setAttribute(PENDING_AUTHENTICATION_ATTRIBUTE, pending);
        return pending;
    }

    public PendingAuthentication getValid(HttpServletRequest request
    ) {
        if (request == null) {
            return null;
        }

        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }

        Object value = session.getAttribute(PENDING_AUTHENTICATION_ATTRIBUTE);
        if (!(value instanceof PendingAuthentication pending)) {
            return null;
        }

        if (pending.isExpired()) {
            clear(request);
            return null;
        }
        return pending;
    }

    public PendingAuthentication attachChallenge(
            HttpServletRequest request,
            UUID challengeId
    ) {
        PendingAuthentication pending = getValid(request);
        if (pending == null) {
            throw new IllegalStateException("No valid pending authentication was found");
        }
        PendingAuthentication updated = pending.withChallenge(challengeId);
        request.getSession(false).setAttribute(PENDING_AUTHENTICATION_ATTRIBUTE, updated);
        return updated;
    }

    public void clear(HttpServletRequest request) {
        if (request == null) {
            return;
        }

        HttpSession session = request.getSession(false);

        if (session != null) {
            session.removeAttribute(
                    PENDING_AUTHENTICATION_ATTRIBUTE
            );
        }
    }

    // Temporary compatibility method for existing callers.
    public void clear(
            HttpServletRequest request,
            UUID customerId
    ) {
        clear(request);
    }

}
