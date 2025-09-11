package com.elec5619.stockflow.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(
        name = "users",
        schema = "public",
        uniqueConstraints = @UniqueConstraint(name="uq_user_email", columnNames = "email")
)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "hashed_password",nullable = false, length = 255)
    private String hashedPassword;

    @Version
    private Long version;
}
