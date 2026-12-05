package org.example.cli.menu;

import java.util.Optional;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.AddressDetails;
import org.example.model.PhoneNumber;
import org.example.model.SavedAddress;
import org.example.service.AddressService;

/**
 * Console screens for the customer's saved addresses (US07).
 */
public class AddressMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final AddressService addresses;

    public AddressMenu(ConsoleIO io, ConsoleViews views, AddressService addresses) {
        this.io = io;
        this.views = views;
        this.addresses = addresses;
    }

    public void open() {
        Menu.sub("My addresses", io)
                .option("List addresses", this::listAddresses)
                .option("Add address", this::addAddress)
                .option("Edit address", this::editAddress)
                .option("Delete address", this::deleteAddress)
                .loop();
    }

    private void listAddresses() {
        views.printAddresses(addresses.getAddresses());
    }

    private void addAddress() {
        AddressDetails details = readAddressDetails();
        Optional<String> title = io.readOptional("Title, e.g. Home (optional)");
        boolean makeDefault = io.readYesNo("Make this the default address?");
        SavedAddress address = addresses.addAddress(details, title, makeDefault);
        io.println("Address " + address.id() + " was saved.");
    }

    private void editAddress() {
        listAddresses();
        String id = io.readLine("Address id to edit");
        AddressDetails details = readAddressDetails();
        Optional<String> title = io.readOptional("Title (optional)");
        boolean makeDefault = io.readYesNo("Make this the default address?");
        addresses.updateAddress(id, details, title, makeDefault);
        io.println("Address " + id + " was updated.");
    }

    private void deleteAddress() {
        listAddresses();
        String id = io.readLine("Address id to delete");
        addresses.deleteAddress(id);
        io.println("Address " + id + " was deleted.");
    }

    private AddressDetails readAddressDetails() {
        String recipientName = io.readLine("Recipient name");
        PhoneNumber phone = new PhoneNumber(io.readLine("Recipient phone number"));
        String country = io.readLine("Country");
        String city = io.readLine("City");
        String addressLine = io.readLine("Address");
        String postalCode = io.readLine("Postal code (10 digits)");
        return new AddressDetails(recipientName, phone, country, city, addressLine, postalCode);
    }
}
