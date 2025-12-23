package com.example.ebank.util;

public final class RibValidator {
  private RibValidator() {}

  /**
   * Simple validator supporting:
   * - IBAN-like strings (e.g., FR76....) with MOD-97 check
   * - Or numeric/alphanumeric 20-34 chars (fallback) after normalization
   *
   * The subject in the PDF says "RIB"; in practice many apps use IBAN.
   */
  public static boolean isValid(String rib) {
    if (rib == null) return false;
    String s = rib.replaceAll("\\s+", "").toUpperCase();
    if (s.length() < 15 || s.length() > 34) return false;

    // If it looks like IBAN (2 letters + 2 digits)
    if (s.matches("^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$")) {
      return mod97(s) == 1;
    }
    // Fallback: allow alphanum length 20-34 (still quite strict)
    return s.matches("^[A-Z0-9]{20,34}$");
  }

  // Standard IBAN mod97
  private static int mod97(String iban) {
    String rearranged = iban.substring(4) + iban.substring(0, 4);
    StringBuilder numeric = new StringBuilder();
    for (char c : rearranged.toCharArray()) {
      if (Character.isDigit(c)) numeric.append(c);
      else numeric.append((int)(c - 'A' + 10));
    }
    int mod = 0;
    for (int i = 0; i < numeric.length(); i++) {
      int digit = numeric.charAt(i) - '0';
      mod = (mod * 10 + digit) % 97;
    }
    return mod;
  }
}
