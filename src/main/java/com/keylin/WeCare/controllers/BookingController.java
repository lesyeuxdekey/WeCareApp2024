package com.keylin.WeCare.controllers;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.keylin.WeCare.entities.Booking;
import com.keylin.WeCare.entities.Family;
import com.keylin.WeCare.entities.Nanny;
import com.keylin.WeCare.services.BookingService;
import com.keylin.WeCare.services.FamilyService;
import com.keylin.WeCare.services.NannyService;

import jakarta.servlet.http.HttpSession;

@Controller
public class BookingController {
    private static final Logger log = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @Autowired
    private NannyService nannyService;

    @Autowired
    private FamilyService familyService;

    // Show the bookings for the logged-in nanny.
    @GetMapping("/n/bookings")
    public String getBookingN(HttpSession session, Model model) {
        Nanny sessionUser = (Nanny) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            return "redirect:/login";
        }

        Nanny nanny = nannyService.findByNannyId(sessionUser.getId());
        if (nanny == null) {
            return "redirect:/login";
        }

        List<Booking> bookings = bookingService.getBookingByNannyId(nanny.getId());
        model.addAttribute("booking", bookings);
        log.info("Showing bookings for the logged-in nanny");
        return "bookings";
    }

    // Show the bookings for the logged-in family.
    @GetMapping("/f/bookings")
    public String getBookingF(HttpSession session, Model model) {
        Family sessionUser = (Family) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            return "redirect:/login";
        }

        Family family = familyService.findByFamilyId(sessionUser.getId());
        if (family == null) {
            return "redirect:/login";
        }

        List<Booking> bookings = bookingService.getBookingByFamilyId(family.getId());
        model.addAttribute("booking", bookings);
        log.info("Showing bookings for the logged-in family");
        return "bookings";
    }

    // Create a booking requested by a nanny.
    @PostMapping("/n/{idFamily}/requestbooking")
    public String createBookingFromN(HttpSession session, @PathVariable("idFamily") Long idFamily,
            Booking booking, Model model) {
        Nanny sessionUser = (Nanny) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            return "redirect:/login";
        }

        try {
            Nanny nanny = nannyService.findByNannyId(sessionUser.getId());
            if (nanny == null) {
                return "redirect:/login";
            }

            bookingService.createBookingFromN(booking, nanny.getId(), idFamily);
            log.info("Booking requested by nanny with id {}", nanny.getId());
            return "redirect:/n/bookings";
        } catch (Exception e) {
            log.error("Error while trying to create a booking", e);
            model.addAttribute("error", "Error while trying to request the booking. Please try again.");
            return "profileFamily";
        }
    }

    // Create a booking requested by a family.
    @PostMapping("/f/{idNanny}/requestbooking")
    public String createBookingFromF(HttpSession session, @PathVariable("idNanny") Long idNanny,
            Booking booking, Model model) {
        Family sessionUser = (Family) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) {
            return "redirect:/login";
        }

        try {
            Family family = familyService.findByFamilyId(sessionUser.getId());
            if (family == null) {
                return "redirect:/login";
            }

            bookingService.createBookingFromF(booking, idNanny, family.getId());
            log.info("Booking requested by family with id {}", family.getId());
            return "redirect:/f/bookings";
        } catch (Exception e) {
            log.error("Error while trying to create a booking", e);
            model.addAttribute("error", "Error while trying to request the booking. Please try again.");
            return "profileNanny";
        }
    }
}
