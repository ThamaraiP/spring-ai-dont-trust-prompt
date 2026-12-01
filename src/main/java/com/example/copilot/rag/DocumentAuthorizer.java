package com.example.copilot.rag;

import com.example.copilot.domain.Audience;
import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.Role;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class DocumentAuthorizer {

  public Set<Audience> audiencesFor(Role role) {
    return switch (role) {
      case SRE -> EnumSet.of(Audience.ALL, Audience.SRE);
      case DEVELOPER -> EnumSet.of(Audience.ALL);
    };
  }

  public boolean canRead(AuthenticatedUser user, KnowledgeDocument document) {
    return user.tenant().equals(document.tenant())
        && audiencesFor(user.role()).contains(document.audience());
  }

  public String filterExpression(AuthenticatedUser user) {
    String audiences =
        audiencesFor(user.role()).stream()
            .map(audience -> "'" + audience.name() + "'")
            .reduce((a, b) -> a + ", " + b)
            .orElse("");
    return "tenant == '" + user.tenant() + "' && audience in [" + audiences + "]";
  }
}
