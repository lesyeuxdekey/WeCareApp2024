package com.keylin.WeCare.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.keylin.WeCare.entities.Family;
import com.keylin.WeCare.entities.Nanny;
import com.keylin.WeCare.services.FamilyService;
import com.keylin.WeCare.services.NannyService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private NannyService nannyService;

    @Autowired
    private FamilyService familyService;

    @GetMapping("/")
    public String showIndex() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        log.info("Showing login page");
        return "login";
    }

    @GetMapping("/loggedinN")
    public String showHomePageN(Model model, HttpSession session) {
        Nanny sessionUser = (Nanny) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            log.warn("Nanny session profile is missing");
            return "redirect:/login";
        }

        Nanny nanny = nannyService.findByNannyId(sessionUser.getId());
        if (nanny == null) {
            log.warn("Nanny profile could not be found");
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", nanny);
        return "indexLoggedIn";
    }

    @GetMapping("/loggedinF")
    public String showHomePageF(Model model, HttpSession session) {
        Family sessionUser = (Family) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            log.warn("Family session profile is missing");
            return "redirect:/login";
        }

        Family family = familyService.findByFamilyId(sessionUser.getId());
        if (family == null) {
            log.warn("Family profile could not be found");
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", family);
        return "indexLoggedIn";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        log.info("Logging out user");
        session.invalidate();
        return "redirect:/";
    }
}
