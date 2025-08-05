package com.ecommerce.ecommerce_backend.security;

import com.ecommerce.ecommerce_backend.model.User;
import com.ecommerce.ecommerce_backend.repository.UserRepository;
import com.ecommerce.ecommerce_backend.util.PasswordUtil;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A custom AuthenticationProvider that uses a user's unique salt and a hardcoded pepper
 * to validate passwords, as per the existing business logic.
 */
@Component
public class CustomAuthenticationProvider implements AuthenticationProvider {

    private final UserRepository userRepository;
    private final PasswordUtil passwordUtil; // New dependency

    public CustomAuthenticationProvider(UserRepository userRepository, PasswordUtil passwordUtil) {
        this.userRepository = userRepository;
        this.passwordUtil = passwordUtil; // Initialize the new dependency
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String email = authentication.getName();
        String password = authentication.getCredentials().toString();

        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new BadCredentialsException("User not found");
        }

        User user = userOpt.get();

        try {
            // Use the injected PasswordUtil instance to call its methods.
            String hash = passwordUtil.hashPassword(password, user.getSalt());

            // Compare the newly computed hash with the hash stored in the database.
            if (!hash.equals(user.getPasswordHash())) {
                throw new BadCredentialsException("Invalid password");
            }
        } catch (Exception e) {
            // Handle any exceptions from the hashing process.
            throw new BadCredentialsException("Authentication failed due to server error");
        }

        // Authentication successful. Create an Authentication object.
        List<GrantedAuthority> authorities = new ArrayList<>();
        // You can add user roles here if you have them. For now, we'll assume a default 'USER' role.
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        return new UsernamePasswordAuthenticationToken(user.getEmail(), password, authorities);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}