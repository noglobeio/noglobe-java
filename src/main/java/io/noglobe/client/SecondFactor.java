package io.noglobe.client;

/** Proof of the second factor when signing in. */
public sealed interface SecondFactor {
  /**
   * Computes the code from the TOTP secret.
   *
   * @param secret in base32
   */
  record Secret(String secret) implements SecondFactor {}

  /**
   * A current code.
   *
   * @param code six digits
   */
  record Code(String code) implements SecondFactor {}

  /**
   * A recovery code, which works once.
   *
   * @param code as shown when the second factor was set up
   */
  record RecoveryCode(String code) implements SecondFactor {}
}
