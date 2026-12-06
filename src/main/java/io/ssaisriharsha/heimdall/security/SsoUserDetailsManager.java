package io.ssaisriharsha.heimdall.security;

import io.ssaisriharsha.heimdall.exceptions.UsernameExistsException;
import io.ssaisriharsha.heimdall.repos.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SsoUserDetailsManager implements UserDetailsManager {
    private final UserRepository repo;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void createUser(UserDetails user) {
        if(userExists(user.getUsername())) throw new UsernameExistsException(user.getUsername());
        SsoUser userDetails = (SsoUser) user;
        userDetails.getSsoUser().setPassword(passwordEncoder.encode(userDetails.getSsoUser().getPassword()));
        repo.save(userDetails.getSsoUser());
    }

    @Override
    @Transactional
    public void updateUser(UserDetails user) {
        io.ssaisriharsha.heimdall.models.SsoUser reqUpdate = ((SsoUser) user).getSsoUser();
        io.ssaisriharsha.heimdall.models.SsoUser repoUser = repo.findByUsername(user.getUsername()).orElseThrow(RuntimeException::new);
        repoUser.setEmail(reqUpdate.getEmail());
        repoUser.setUsername(reqUpdate.getUsername());
    }

    @Override
    @Transactional
    public void deleteUser(String username) {
        if(userExists(username)) repo.deleteByUsername(username);
        else throw new RuntimeException("User does not exist");
    }

    @Override
    public void changePassword(@Nullable String oldPassword, @Nullable String newPassword) {
        if(Optional.of(SecurityContextHolder.getContext())
                .map(SecurityContext::getAuthentication)
                .map(Authentication::isAuthenticated).orElse(false)) {
            UserDetails details = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            io.ssaisriharsha.heimdall.models.SsoUser user = repo.findByUsername(details.getUsername()).get();
            if(passwordEncoder.matches(oldPassword, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(newPassword));
                repo.save(user);
            }
            else throw new RuntimeException("Old password is incorrect");
        }
        else throw new RuntimeException("User is not authenticated");
    }

    @Override
    public boolean userExists(String username) {
        return repo.existsByUsername(username);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if(!userExists(username)) throw UsernameNotFoundException.fromUsername(username);
        io.ssaisriharsha.heimdall.models.SsoUser user = repo.findByUsername(username).get();
        SsoUser userDetails = new SsoUser(user);
        return userDetails;
    }
}
