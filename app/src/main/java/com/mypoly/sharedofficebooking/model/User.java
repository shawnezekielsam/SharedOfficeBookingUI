package com.mypoly.sharedofficebooking.model;

public class User {
    private final String id;
    private final String username;
    private final String password;
    private final String firstname;
    private final String lastname;
    private final String email;
    private final String contact;
    private final String usertype;

    public User(String username, String password, String firstname, String lastname,
                String email, String contact, String usertype) {
        this("", username, password, firstname, lastname, email, contact, usertype);
    }

    public User(String id, String username, String password, String firstname, String lastname,
                String email, String contact, String usertype) {
        this.id = id != null ? id.trim() : "";
        this.username = username != null ? username.trim() : "";
        this.password = password != null ? password : "";
        this.firstname = firstname != null ? firstname.trim() : "";
        this.lastname = lastname != null ? lastname.trim() : "";
        this.email = email != null ? email.trim() : "";
        this.contact = contact != null ? contact.trim() : "";
        this.usertype = usertype != null ? usertype.trim().toLowerCase() : "employee";
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getFullName() {
        String combined = (firstname + " " + lastname).trim();
        return combined.isEmpty() ? username : combined;
    }

    public String getEmail() {
        return email;
    }

    public String getContact() {
        return contact;
    }

    public String getUsertype() {
        return usertype;
    }

    public UserRole getRole() {
        return UserRole.fromApiValue(usertype);
    }
}