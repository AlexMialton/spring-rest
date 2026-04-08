package spring.database.entity;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority { // with implements GrantedAuthority we told spring securit which roles we have
    USER, ADMIN;

    @Override
    public @Nullable String getAuthority() {
        return name();
    }
}