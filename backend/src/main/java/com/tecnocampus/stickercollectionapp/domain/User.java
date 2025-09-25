package com.tecnocampus.stickercollectionapp.domain;

import com.tecnocampus.stickercollectionapp.application.dto.UserDTO;
import com.tecnocampus.stickercollectionapp.application.exceptions.InsufficientBalanceException;
import com.tecnocampus.stickercollectionapp.application.exceptions.InvalidActionException;
import com.tecnocampus.stickercollectionapp.application.exceptions.UserRegistrationdException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Email
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, name = "second_name")
    private String secondName;

    @Column(nullable = false, name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(nullable = false, updatable = false, name = "date_of_registration")
    private LocalDate dateOfRegistration;

    @Column(nullable = false)
    private float balance;

    @ManyToMany(cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(
            name = "forum_follower",
            joinColumns = @JoinColumn(name = "follower_email"),
            inverseJoinColumns = @JoinColumn(name = "forum_id")
    )
    private List<Forum> forums = new ArrayList<>(); // User can participate in multiple forums

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private final List<Collection> collections = new ArrayList<>();

    @OneToMany(mappedBy = "seller", cascade = CascadeType.ALL)
    private List<Transaction> transactions;


    public User(String name, String secondName, String email, String password, LocalDate dateOfBirth, LocalDate dateOfRegistration) {
        this.name = name;
        this.secondName = secondName;
        this.email = email;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
        this.dateOfRegistration = Objects.requireNonNullElseGet(dateOfRegistration, LocalDate::now);
        this.role = Role.FREE;
        this.balance = 0;
    }

    public User() {}

    public User(UserDTO userDTO) {
        this.name = userDTO.name();
        this.secondName = userDTO.secondName();
        this.email = userDTO.email();
        this.dateOfBirth = userDTO.birthDate();
        if(userDTO.registrationDate() == null) {
            this.dateOfRegistration = LocalDate.now();
        }else{
            this.dateOfRegistration = userDTO.registrationDate();
        }
        this.role = userDTO.role();
        this.balance = userDTO.balance();
    }

    // Getters

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public List<Forum> getForums() {
        return forums;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public String getSecondName() {
        return secondName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public LocalDate getDateOfRegistration() {
        return dateOfRegistration;
    }

    // Methods

    public void registerToForum(Forum forum) throws UserRegistrationdException {
        if(checkIfRegisteredToForum(forum))
            throw new UserRegistrationdException("User is already registered in the forum");
        this.forums.add(forum);
    }

    public void unregisterFromForum(Forum forum) throws UserRegistrationdException {
        if(!checkIfRegisteredToForum(forum))
            throw new UserRegistrationdException("User is not registered to this forum");
        this.forums.remove(forum);
    }


    public void UpdateUserData(UserDTO userDTO){
        this.name = (userDTO.name() == null) ? this.name : userDTO.name();
        this.secondName = (userDTO.secondName() == null) ? this.secondName : userDTO.secondName();
    }

    public boolean checkIfRegisteredToForum(Forum forum){
        return this.forums.contains(forum);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public float getBalance() {
        return balance;
    }

    public boolean buySticker(Transaction transaction) {
        if(this.balance < transaction.getPrice()) {
            return false;
        }
        this.balance -= transaction.getPrice();
        return true;
    }

    public void sellSticker(Transaction transaction) {
        this.balance += transaction.getPrice();
    }

    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    public void addBalance(Float balance) {
        this.balance += balance;
    }

}
