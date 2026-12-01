package com.example.copilot.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.copilot.testsupport.PgVectorTestContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PgVectorTestContainer.class)
class SecurityConfigTest {

  @Autowired MockMvc mockMvc;
  @Autowired UserDetailsService userDetailsService;
  @Autowired PrincipalResolver principalResolver;

  @Test
  void rejectsRequestsWithoutCredentials() throws Exception {
    mockMvc.perform(get("/api/anything")).andExpect(status().isUnauthorized());
  }

  @Test
  void rejectsWrongPassword() throws Exception {
    mockMvc
        .perform(get("/api/anything").with(httpBasic("bob", "wrong")))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void acceptsKnownUser() throws Exception {
    mockMvc
        .perform(get("/api/anything").with(httpBasic("bob", "bob-pass")))
        .andExpect(status().isNotFound());
  }

  @Test
  void resolvesTenantAndRoleFromPrincipal() {
    var bob = userDetailsService.loadUserByUsername("bob");
    SecurityContextHolder.getContext()
        .setAuthentication(
            UsernamePasswordAuthenticationToken.authenticated(bob, null, bob.getAuthorities()));

    AuthenticatedUser current = principalResolver.current();

    assertThat(current).isEqualTo(new AuthenticatedUser("bob", "lastminute", Role.DEVELOPER));
    SecurityContextHolder.clearContext();
  }
}
