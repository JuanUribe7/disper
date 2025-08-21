package co.com.redeban.model.util;

public interface SensitiveMasking {
  default String maskString(String input, int charactersToMask) {
    if (input == null) return "null";
    if (input.length() <= charactersToMask) return "*".repeat(input.length());
    return "*".repeat(charactersToMask) + input.substring(charactersToMask);
  }

  default String maskString(String input) {
    return maskString(input, 4);
  }
}
