package se.iths.christoffer.vg2fa.securityconfig;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import se.iths.christoffer.vg2fa.model.AppUser;
import se.iths.christoffer.vg2fa.repository.AppUserRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final AppUserRepository appUserRepository;

    public SecurityConfig(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    @Bean
    PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity security, UserDetailsService userDetailsService) throws Exception {
        security
                .userDetailsService(userDetailsService)

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/register/**", "/", "/login", "/2fa", "/2fa-verify").permitAll()
                        .anyRequest().authenticated())

                .formLogin(form -> form
                        .successHandler(((request, response, authentication) -> {
                            AppUser user = appUserRepository
                                    .findByUsername(authentication.getName())
                                    .orElseThrow(() -> new UsernameNotFoundException("User doesn't exist."));

                            if (user.isTwoFactor()) {
                                request.getSession().setAttribute("PRE_2FA_USER", user.getUsername());

                                response.sendRedirect("/2fa");
                                return;
                            }
                            response.sendRedirect("/");
                        })));
        return security.build();
    }
}
