package org.example.security;

import org.example.model.User;

/**
 * Minimal view of the authenticated session required by application services.
 *
 * <p>Consumers depend on this narrow interface instead of the full authentication service, which
 * keeps registration/login concerns out of catalog, cart, order and payment code (ISP + DIP).</p>
 */
public interface CurrentUserProvider {

    User getCurrentUser();

    User requireLoggedInUser();

    User requireAdminUser();
}
