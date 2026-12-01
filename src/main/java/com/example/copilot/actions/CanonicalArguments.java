package com.example.copilot.actions;

import com.example.copilot.domain.ActionRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

public final class CanonicalArguments {

  private CanonicalArguments() {}

  public static String digest(ActionRequest action) {
    StringBuilder canonical = new StringBuilder();
    append(canonical, action.type());
    append(canonical, action.target());
    Map<String, String> sorted = new TreeMap<>(action.arguments());
    canonical.append(sorted.size()).append('#');
    sorted.forEach((key, value) -> {
      append(canonical, key);
      append(canonical, value);
    });
    return sha256(canonical.toString());
  }

  private static void append(StringBuilder builder, String value) {
    builder.append(value.getBytes(StandardCharsets.UTF_8).length).append(':').append(value);
  }

  private static String sha256(String text) {
    try {
      byte[] hash =
          MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
