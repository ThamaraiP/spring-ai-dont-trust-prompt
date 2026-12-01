package com.example.copilot.gateway;

import com.example.copilot.domain.ActionRequest;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class SimulatedRollbackExecutor implements ActionExecutor {

  private final List<ActionRequest> executed = new CopyOnWriteArrayList<>();

  @Override
  public void execute(ActionRequest action) {
    executed.add(action);
  }

  public List<ActionRequest> executed() {
    return List.copyOf(executed);
  }
}
