package UberBackend.UberProject_AuthService.helpers;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import UberBackend.UberProject_EntityService.models.Passenger;

public class AuthPassengerDetails extends Passenger implements UserDetails {

    private final String username; // email
    private final String password;

    public AuthPassengerDetails(Passenger passenger) {
        super(); // initializes parent class if needed
        this.username = passenger.getEmail();
        this.password = passenger.getPassword(); // bcrypt hash from DB
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return null; // add roles here if needed
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
