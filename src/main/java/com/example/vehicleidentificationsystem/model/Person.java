package com.example.vehicleidentificationsystem.model;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.IntegerProperty;

public abstract class Person {
    protected int id;
    protected String name;
    protected String phone;
    protected String email;

    public Person(int id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public StringProperty nameProperty() {
        return new SimpleStringProperty(name);
    }

    public StringProperty phoneProperty() {
        return new SimpleStringProperty(phone);
    }

    public StringProperty emailProperty() {
        return new SimpleStringProperty(email);
    }

    public IntegerProperty idProperty() {
        return new SimpleIntegerProperty(id);
    }

    public abstract String getDetails();
}