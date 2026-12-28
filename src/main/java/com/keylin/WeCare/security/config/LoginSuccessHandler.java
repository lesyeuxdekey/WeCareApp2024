package com.keylin.WeCare.security.config;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.keylin.WeCare.entities.Family;
import com.keylin.WeCare.entities.Nanny;
import com.keylin.WeCare.services.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class LoginSuccessHandler implements AuthenticationSuccessHandler {
    private static final Logger log = LoggerFactory.getLogger(LoginSuccessHandler.class);

    @Autowired
    private UserService userService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        log.info("Login successful");

        boolean isNanny = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_N"::equals);

        boolean isFamily = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_F"::equals);

        try {
            HttpSession session = request.getSession();

            if (isNanny) {
                Nanny nannyDetails = userService.getNannyDetails(authentication.getName());
                if (nannyDetails == null) {
                    log.error("No nanny profile found for authenticated account");
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "The account profile could not be loaded.");
                    return;
                }
                session.setAttribute("user", nannyDetails);
                response.sendRedirect("/loggedinN");
                return;
            }

            if (isFamily) {
                Family familyDetails = userService.getFamilyDetails(authentication.getName());
                if (familyDetails == null) {
                    log.error("No family profile found for authenticated account");
                    response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                            "The account profile could not be loaded.");
                    return;
                }
                session.setAttribute("user", familyDetails);
                response.sendRedirect("/loggedinF");
                return;
            }

            log.error("Authenticated account has no supported application role");
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "The account does not have a supported role.");
        } catch (Exception e) {
            log.error("Unable to load the authenticated user's profile", e);
            if (!response.isCommitted()) {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to load the account profile.");
            }
        }
    }
}
