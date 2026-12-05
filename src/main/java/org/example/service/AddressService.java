package org.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.example.model.AddressDetails;
import org.example.model.SavedAddress;
import org.example.model.User;
import org.example.service.port.CurrentUserProvider;
import org.example.service.port.CustomerAddressBook;
import org.example.service.port.UserRepository;

/**
 * Manages the saved addresses of the logged-in customer.
 */
public class AddressService implements CustomerAddressBook {

    private final UserRepository users;
    private final CurrentUserProvider currentUser;

    public AddressService(UserRepository users, CurrentUserProvider currentUser) {
        this.users = users;
        this.currentUser = currentUser;
    }

    /**
     * Adds an address to the logged-in customer and returns a copy of it.
     */
    public SavedAddress addAddress(AddressDetails details, Optional<String> title,
                                   boolean makeDefault) {
        User customer = requireCustomer();
        SavedAddress address = new SavedAddress(nextAddressId(customer), details, title);
        customer.addAddress(address, makeDefault);
        return customer.addresses().get(address.id());
    }

    /**
     * Edits one of the logged-in customer's addresses. Orders that already use the old
     * address keep their own copy, so they do not change.
     */
    public void updateAddress(String id, AddressDetails details, Optional<String> title,
                              boolean makeDefault) {
        requireCustomer().updateAddress(id, details, title, makeDefault);
    }

    public void deleteAddress(String id) {
        requireCustomer().removeAddress(id);
    }

    @Override
    public List<SavedAddress> getAddresses() {
        return new ArrayList<>(requireCustomer().addresses().values());
    }

    private User requireCustomer() {
        String id = currentUser.requireCustomerId();
        return users.findById(id)
                .orElseThrow(() -> new IllegalStateException("Please log in first."));
    }

    private static String nextAddressId(User customer) {
        Map<String, SavedAddress> addresses = customer.addresses();
        int number = addresses.size() + 1;
        while (addresses.containsKey("A-" + number)) {
            number++;
        }
        return "A-" + number;
    }
}
