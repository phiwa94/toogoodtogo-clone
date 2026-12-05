package com.fhtechnikum.toogodtogo_clone.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String firstName;

    private String lastName;

    // the email is also the username for the login
    @Column(unique = true)
    private String email;

    // only the bcrypt hash is stored, never the plain password
    @Column(nullable = false)
    private String password;

    // ROLE_USER or ROLE_ADMIN, a plain string like in the course code
    @Column(nullable = false)
    private String role;

    // a user has many reservations, when the user is deleted their reservations are deleted too
    //mappedBy tells hibernate that the foreign key is on the @ManyToOne side
    // without it hibernate would create an extra join table
    @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
    private List<ReservationEntity> reservations = new ArrayList<>();

    public UserEntity(String firstName, String lastName, String email, String password, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.role = role;
    }
}
