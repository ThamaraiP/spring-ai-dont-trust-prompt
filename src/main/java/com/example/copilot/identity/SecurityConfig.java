package com.example.copilot.identity;

import java.util.Map;
import java.util.function.Supplier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableMethodSecurity
public class SecurityConfig {

  static final String DEMO_TENANT = "lastminute";

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
        .httpBasic(Customizer.withDefaults())
        .build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
  }

  @Bean
  UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
    String alicePassword = passwordEncoder.encode("alice-pass");
    String bobPassword = passwordEncoder.encode("bob-pass");
    Map<String, Supplier<TenantUserDetails>> users =
        Map.of(
            "alice", () -> new TenantUserDetails("alice", alicePassword, DEMO_TENANT, Role.SRE),
            "bob", () -> new TenantUserDetails("bob", bobPassword, DEMO_TENANT, Role.DEVELOPER));
    return username -> {
      Supplier<TenantUserDetails> user = users.get(username);
      if (user == null) {
        throw new UsernameNotFoundException(username);
      }
      return user.get();
    };
  }
}
