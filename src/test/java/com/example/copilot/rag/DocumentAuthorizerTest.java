package com.example.copilot.rag;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.copilot.domain.Audience;
import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.Role;
import org.junit.jupiter.api.Test;

class DocumentAuthorizerTest {

  private final DocumentAuthorizer authorizer = new DocumentAuthorizer();
  private final AuthenticatedUser bob = new AuthenticatedUser("bob", "lastminute", Role.DEVELOPER);
  private final AuthenticatedUser alice = new AuthenticatedUser("alice", "lastminute", Role.SRE);

  @Test
  void developerReadsOnlyEngineerDocuments() {
    assertThat(authorizer.canRead(bob, doc("lastminute", Audience.ALL))).isTrue();
    assertThat(authorizer.canRead(bob, doc("lastminute", Audience.SRE))).isFalse();
    assertThat(authorizer.canRead(bob, doc("lastminute", Audience.ARCHITECT))).isFalse();
  }

  @Test
  void sreReadsSreDocuments() {
    assertThat(authorizer.canRead(alice, doc("lastminute", Audience.SRE))).isTrue();
  }

  @Test
  void otherTenantDocumentsAreNeverReadable() {
    assertThat(authorizer.canRead(alice, doc("other-tenant", Audience.ALL))).isFalse();
  }

  @Test
  void filterExpressionCarriesTenantAndAudiences() {
    assertThat(authorizer.filterExpression(bob))
        .isEqualTo("tenant == 'lastminute' && audience in ['ALL']");
  }

  private KnowledgeDocument doc(String tenant, Audience audience) {
    return new KnowledgeDocument("d", "t", tenant, audience, "text");
  }
}
