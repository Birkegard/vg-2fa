package se.iths.christoffer.vg2fa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Incorrect username")
    @Column(unique = true, nullable = false)
    private String username;
    @NotBlank(message = "Incorrect password")
    @Column(nullable = false)
    private String password;
    private boolean twoFactor;
    @Column(nullable = true)
    private String secret;

    public AppUser() {
    }

    public AppUser(String username, String password, boolean twoFactor, String secret) {
        this.username = username;
        this.password = password;
        this.twoFactor = twoFactor;
        this.secret = secret;
    }


}
