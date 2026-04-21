package se.iths.christoffer.vg2fa.controller;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import se.iths.christoffer.vg2fa.model.AppUser;
import se.iths.christoffer.vg2fa.repository.AppUserRepository;

@Controller
public class TwoFactorController {
    private final AppUserRepository appUserRepository;

    public TwoFactorController(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @GetMapping("/2fa")
    public String setup2FA(Model model, HttpSession session) {
        String username = (String) session.getAttribute("PRE_2FA_USER");
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));
        String otpAuthUrl = String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s",
                "MyApp",
                appUser.getUsername(),
                appUser.getSecret(),
                "MyApp"
        );

        model.addAttribute("qrurl", otpAuthUrl);

        return "qrcode";
    }

    @PostMapping("/2fa-verify")
    public String verify(@RequestParam String code, HttpSession session) {
        String username = (String) session.getAttribute("PRE_2FA_USER");
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found."));

        GoogleAuthenticator gAuth = new GoogleAuthenticator();

        boolean isValid = gAuth.authorize(appUser.getSecret(), Integer.parseInt(code));

        if (isValid) {

            return "redirect:/";
        }

        return "qrcode";
    }
}
