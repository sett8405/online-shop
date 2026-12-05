package org.example.service.port;

import java.util.List;
import org.example.model.SavedAddress;

/**
 * Read access to the logged-in customer's saved addresses; all that the order service needs
 * from address management (ISP).
 */
public interface CustomerAddressBook {

    /**
     * Returns copies of the logged-in customer's addresses.
     *
     * @throws IllegalStateException if the logged-in user is not a customer
     */
    List<SavedAddress> getAddresses();
}
