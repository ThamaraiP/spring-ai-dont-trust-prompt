package com.example.copilot.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class AuditLogListener {

  private static final Logger LOG = LoggerFactory.getLogger("audit");

  @EventListener
  public void on(AuditEvent event) {
    LOG.info(
        "action={} tenant={} user={} outcome={} refs={}",
        event.action(),
        event.tenant(),
        event.user(),
        event.outcome(),
        event.references());
  }
}
