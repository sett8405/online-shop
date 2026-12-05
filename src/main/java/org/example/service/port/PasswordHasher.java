package org.example.service.port;

/**
 * Turns passwords into stored hashes and checks them. The hashing algorithm is a detail that
 * the account services do not know (DIP).
 *
 * <p>Contract for every implementation: for any non-null password {@code p},
 * {@code matches(p, hash(p))} is true; {@code hash} never returns a blank value; {@code matches}
 * returns false (and does not throw) for a hash it cannot read.
 */
public interface PasswordHasher {

    String hash(String password);

    boolean matches(String password, String storedHash);
}
