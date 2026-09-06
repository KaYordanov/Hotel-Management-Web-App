package com.hotel.app.security;

import com.twilio.security.RequestValidator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Component
public class TwilioSignatureFilter extends OncePerRequestFilter {
    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${ngrok.url}")
    private String ngrokUrl;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        if (!request.getRequestURI().startsWith("/api/twilio")) {
            filterChain.doFilter(request, response);
            return;
        }

        String twilioSignature = request.getHeader("X-Twilio-Signature");
        if (twilioSignature == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Missing Twilio Signature Header");
            return;
        }

        String constructedUrl = "https://" + ngrokUrl + request.getRequestURI();
        if (request.getQueryString() != null) {
            constructedUrl += "?" + request.getQueryString();
        }

        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, value) -> params.put(key, value[0]));

        RequestValidator validator = new RequestValidator(authToken);
        boolean isValid = validator.validate(constructedUrl, params, twilioSignature);

        if (isValid) {
            filterChain.doFilter(request, response);
        } else {
            System.err.println("WARNING: Rejected invalid Twilio request to " + constructedUrl);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied: Invalid Twilio Signature");
        }
    }
}

