package com.example.copilot.identity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class PrincipalResolver {

  public AuthenticatedUser current() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null
        || !(authentication.getPrincipal() instanceof TenantUserDetails user)) {
      throw new IllegalStateException("No authenticated user");
    }
    Role role =
        user.getAuthorities().stream()
            .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
            .map(Role::valueOf)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("User has no role"));
    return new AuthenticatedUser(user.getUsername(), user.tenant(), role);
  }
}
