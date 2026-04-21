package se.iths.christoffer.vg2fa.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import se.iths.christoffer.vg2fa.model.AppUser;
import se.iths.christoffer.vg2fa.service.RegistrationService;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping
    public String showRegistrationForm(Model model) {
        model.addAttribute("appuser", new AppUser());
        return "registration";
    }

    @PostMapping
    public String registerNewAppUser(@ModelAttribute AppUser appUser) {
        registrationService.twoFactorCheck(appUser);
        registrationService.registration(appUser);
        return "redirect:/login";
    }
}
