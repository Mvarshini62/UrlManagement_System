package com.apis.urlstorage.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.autoconfigure.web.WebProperties;

@Entity
@Table(name="users")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long userId;

    @Column(name="email", nullable=false)
    private String email;

    @Column(name="password", nullable = false)
    private String password;

    @Column(name="DOB",nullable = false)
    private String dob;

    @Column(name="Profession",nullable = false)
    private String profession;

    @Column(name="Mobile Number",nullable = false)
    private String mobile_number;


}
