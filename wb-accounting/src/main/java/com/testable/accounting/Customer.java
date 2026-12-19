package com.testable.accounting;

/** Customer record used by the accounting fixture (fields named as a real system would; all data invented). */
public final class Customer {
    public final String name;
    public final String email;
    public final String phone;
    public final String ssn;
    public final String dob;

    public Customer(String name, String email, String phone, String ssn, String dob) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.ssn = ssn;
        this.dob = dob;
    }
}
