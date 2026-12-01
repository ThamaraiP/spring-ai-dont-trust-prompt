package com.example.copilot.identity;

import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class TenantUserDetails extends User {

  private final String tenant;

  public TenantUserDetails(String username, String password, String tenant, Role role) {
    super(
        username,
        password,
        List.<GrantedAuthority>of(new SimpleGrantedAuthority("ROLE_" + role.name())));
    this.tenant = tenant;
  }

  public String tenant() {
    return tenant;
  }
}
