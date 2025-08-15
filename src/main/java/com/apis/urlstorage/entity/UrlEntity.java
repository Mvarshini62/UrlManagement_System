package com.apis.urlstorage.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="UrlsTable")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class UrlEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long urlId;
    @Column(name="url_name",nullable = false)
    private String urlName;
    @Column(name = "url_description",nullable = false)
    private String urlDescription;
    @Column(name = "url_link",nullable = false)
    private String urlLink;
    @Column(name="url_category",nullable = false)
    private String urlCategory;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="user_id",nullable = false)
    private UserEntity userId;
}
