package com.example.urlshortener.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "url_mapping")
@Getter
@Setter
@NoArgsConstructor
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    // Denormalized copy of encode(id) so it can be looked up directly by code
    @Column(unique = true, length = 20)
    private String shortCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private long clickCount = 0;

    public UrlMapping(String originalUrl) {
        this.originalUrl = originalUrl;
        this.createdAt = LocalDateTime.now();
    }
}
