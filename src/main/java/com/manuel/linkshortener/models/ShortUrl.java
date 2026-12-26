package com.manuel.linkshortener.models;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ShortUrls" , indexes = @Index(columnList = "code"))
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private  Long id;
    
    @Column(name = "code",unique = true,length = 10)

    private String code;
    private  String originalUrl;
    private Date created_At;
    private Date expires_At;
    public ShortUrl(String code, String originalUrl, Date createdAt, Date expiresAt) {
    this.code = code;
    this.originalUrl = originalUrl;
    this.created_At = createdAt;
    this.expires_At = expiresAt;
}
    
}
