package com.example.copilot.identity;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
    Map<String, TenantUserDetails> users =
        Stream.of(
                new TenantUserDetails(
                    "alice", passwordEncoder.encode("alice-pass"), DEMO_TENANT, Role.SRE),
                new TenantUserDetails(
                    "bob", passwordEncoder.encode("bob-pass"), DEMO_TENANT, Role.DEVELOPER))
            .collect(Collectors.toMap(TenantUserDetails::getUsername, Function.identity()));
    return username -> {
      TenantUserDetails user = users.get(username);
      if (user == null) {
        throw new UsernameNotFoundException(username);
      }
      return user;
    };
  }
}
