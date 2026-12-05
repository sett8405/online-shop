package org.example.service.port;

/**
 * Tells a service who is logged in and checks the role an operation needs.
 *
 * <p>Services that only need access control depend on this small interface instead of the
 * whole authentication service (ISP), and they never know how the session is stored (DIP).
 *
 * <p>Contract for every implementation: each method either returns the id of the logged-in
 * user or throws {@link IllegalStateException}; it never returns {@code null} and never
 * changes the session.
 */
public interface CurrentUserProvider {

    /**
     * Returns the id of the logged-in user, whatever its role.
     *
     * @throws IllegalStateException if nobody is logged in
     */
    String requireUserId();

    /**
     * Returns the id of the logged-in customer.
     *
     * @throws IllegalStateException if nobody is logged in or the user is not a customer
     */
    String requireCustomerId();

    /**
     * Returns the id of the logged-in admin.
     *
     * @throws IllegalStateException if nobody is logged in or the user is not an admin
     */
    String requireAdminId();
}
