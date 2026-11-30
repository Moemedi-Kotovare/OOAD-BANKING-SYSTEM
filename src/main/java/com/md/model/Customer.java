
package com.md.model;

import java.util.ArrayList;

public class Customer {

    private String customerId;
    private String firstName;
    private String surname;
    private String address;
    private String contact;
    private boolean employed;

    private ArrayList<Account> accounts = new ArrayList<>();

    public Customer(String customerId, String firstName,
                    String surname, String address,
                    String contact, boolean employed) {

        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.contact = contact;
        this.employed = employed;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getAddress() {
        return address;
    }

    public String getContact() {
        return contact;
    }

    public boolean isEmployed() {
        return employed;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public ArrayList<Account> getAccounts() {
        return new ArrayList<>(accounts);
    }
}

