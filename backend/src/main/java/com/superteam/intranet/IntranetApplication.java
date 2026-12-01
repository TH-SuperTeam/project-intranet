package com.superteam.intranet;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Inaktiverar Spring Boots standardanvändare eftersom
// applikationen använder egen JWT-baserad autentisering.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class IntranetApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntranetApplication.class, args);
    }

}
