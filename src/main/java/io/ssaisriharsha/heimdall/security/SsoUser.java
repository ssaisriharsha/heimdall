package io.ssaisriharsha.heimdall.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class SsoUser implements UserDetails, CredentialsContainer {
    private io.ssaisriharsha.heimdall.models.SsoUser ssoUser;
    private String password;
    public SsoUser(io.ssaisriharsha.heimdall.models.SsoUser ssoUser) {
        this.ssoUser = ssoUser;
    }
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return ssoUser.getUsername();
    }

    @Override
    public void eraseCredentials() {
        this.password = null;
    }
}
