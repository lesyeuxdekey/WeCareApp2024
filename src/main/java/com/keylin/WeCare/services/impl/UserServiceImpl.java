package com.keylin.WeCare.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.keylin.WeCare.entities.Authorities;
import com.keylin.WeCare.entities.Family;
import com.keylin.WeCare.entities.Nanny;
import com.keylin.WeCare.entities.Users;
import com.keylin.WeCare.repositories.AuthoritiesRepository;
import com.keylin.WeCare.repositories.FamilyRepository;
import com.keylin.WeCare.repositories.NannyRepository;
import com.keylin.WeCare.repositories.UserRepository;
import com.keylin.WeCare.services.FamilyService;
import com.keylin.WeCare.services.NannyService;
import com.keylin.WeCare.services.UserService;

import jakarta.transaction.Transactional;

@Service
public class UserServiceImpl implements UserService {

    // The loggers to give detailed info when running in console
    Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    // 'Injections' needed

    @Autowired
    private FamilyService familyService;

    @Autowired
    private NannyService nannyService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NannyRepository nannyRepository;

    @Autowired
    private FamilyRepository familyRepository;

    @Autowired
    private AuthoritiesRepository authoritiesRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Business logic, services
    @Override
    public Nanny getNannyDetails(String username) throws Exception {
        log.info("Starting to get nanny details");
        log.debug("username:" + username);
        Nanny nanny = nannyRepository.findByUsername(username);
        return nanny;
    }

    @Override
    public Family getFamilyDetails(String username) throws Exception {
        log.info("Starting to get family details");
        log.debug("username:" + username);
        Family family = familyRepository.findByUsername(username);
        return family;
    }
    // Register

    @Override
    @Transactional
    public void registerUserN(Users user, Nanny nannyDetails) throws Exception {
        log.info("Registering nanny account");

        validateRegistration(user, nannyDetails);
        validateRegistration(user, familyDetails);
        String username = normalizeUsername(user.getUsername());
        ensureUsernameAvailable(username);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Users savedUser = userRepository.save(user);

        // Assign the nanny role to the new user.
        Authorities authorities = new Authorities();
        authorities.setUsername(username);
        authorities.setAuthority("ROLE_N");
        authoritiesRepository.save(authorities);

        nannyDetails.setUsername(username);
        nannyDetails.setUser(savedUser);
        nannyRepository.save(nannyDetails);

        log.info("User {} registered successfully with 'ROLE_N'", username);
    }

    @Override
    @Transactional
    public void registerUserF(Users user, Family familyDetails) throws Exception {
        log.info("Registering family account");

        String username = normalizeUsername(user.getUsername());
        ensureUsernameAvailable(username);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        Users savedUser = userRepository.save(user);

        // Assign the family role to the new user.
        Authorities authorities = new Authorities();
        authorities.setUsername(username);
        authorities.setAuthority("ROLE_F");
        authoritiesRepository.save(authorities);

        familyDetails.setUsername(username);
        familyDetails.setUser(savedUser);
        familyRepository.save(familyDetails);

        log.info("User {} registered successfully with 'ROLE_F'", username);
    }

    private void validateRegistration(Users user, Object profile) {
        if (user == null) {
            throw new IllegalArgumentException("User information is required.");
        }
        if (profile == null) {
            throw new IllegalArgumentException("Profile information is required.");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
    }

    private String normalizeUsername(String username) {
        String normalizedUsername = username == null ? "" : username.trim();
        if (normalizedUsername.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }
        return normalizedUsername;
    }

    private void ensureUsernameAvailable(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already taken.");
        }
    }

    // Edit

    @Override
    public void editUserF(Long id, Family family) throws Exception {
        log.info("Edit user");
        log.debug("Family details:", family);
        try {
            familyService.updateFamily(id, family);
        } catch (Exception e) {
            log.error("Error when trying to register the user", e);
        }
    }

    // Edit

    @Override
    public void editUserN(Long id, Nanny nanny) throws Exception {
        log.info("Edit user");
        log.debug("nanny details:", nanny);
        try {
            nannyService.updateNanny(id, nanny);
        } catch (Exception e) {
            log.error("Error when trying to register the user", e);
        }
    }

    @Override
    public PasswordEncoder passwordEncoder() {
        return passwordEncoder;
    }
}
