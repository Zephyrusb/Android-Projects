package com.example.myapplication;

public class User {
    public String firstName, lastName, email, password;

    public User() {
        // Default constructor required for Firebase
    }

    public User(String firstName, String lastName, String email, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }
}
