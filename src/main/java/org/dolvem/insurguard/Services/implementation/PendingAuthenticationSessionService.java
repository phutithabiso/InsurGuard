package org.dolvem.insurguard.Services.implementation;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.util.UUID;

public class PendingAuthenticationSessionService {
    public static final String PENDING_AUTHENTICATION_ATTRIBUTE =" INSURGUARD_PENDING_AUTHENTICATION";
public PendingAuthentication create(HttpServletRequest request,
                                    UUID customerId ) {
    if(request == null || customerId == null) {
        throw  new IllegalArgumentException( "Request and customer ID are required");

    }
    //Rotate the session ID to reduce session-fixation risk
    HttpSession session = request.getSession(true);
    request.changeSessionId();

    PendingAuthentication pending = PendingAuthentication.create(customerId);
    session.setAttribute( PENDING_AUTHENTICATION_ATTRIBUTE, pending);
    return pending;

}
public PendingAuthentication getVaild(HttpServletRequest request) {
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
    public void clear(HttpServletRequest request) {
        if (request == null) {
            return;
        }
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(PENDING_AUTHENTICATION_ATTRIBUTE);
        }

    }
}
