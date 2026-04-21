package se.iths.christoffer.vg2fa.service;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import se.iths.christoffer.vg2fa.model.AppUser;
import se.iths.christoffer.vg2fa.repository.AppUserRepository;

@Service
public class RegistrationService {
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder encoder;

    public RegistrationService(AppUserRepository appUserRepository, PasswordEncoder encoder) {
        this.appUserRepository = appUserRepository;
        this.encoder = encoder;
    }

    public AppUser registration(AppUser appUser) {
        String encryptedPassword = encoder.encode(appUser.getPassword());
        appUser.setPassword(encryptedPassword);
        return appUserRepository.save(appUser);
    }

    public AppUser twoFactorCheck(AppUser appUser) {
        if (appUser.isTwoFactor()) {
            GoogleAuthenticator gAuth = new GoogleAuthenticator();
            GoogleAuthenticatorKey credentials = gAuth.createCredentials();
            String secret = credentials.getKey();
            appUser.setSecret(secret);
            return appUser;
        }
        return appUser;
    }
}
