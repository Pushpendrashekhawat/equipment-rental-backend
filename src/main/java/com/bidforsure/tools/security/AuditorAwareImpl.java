package com.bidforsure.tools.security;

import com.bidforsure.tools.users.models.User;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Configuration
@Component
public class AuditorAwareImpl implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();


        if (authentication == null || authentication.getPrincipal() == "anonymousUser") {
            return Optional.of("Self users");
        }

        User userModel = (User) authentication.getPrincipal();
        return Optional.of(userModel.getUsername());


    }

}
