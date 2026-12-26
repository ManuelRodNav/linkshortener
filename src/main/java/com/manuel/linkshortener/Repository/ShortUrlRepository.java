package com.manuel.linkshortener.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.manuel.linkshortener.models.ShortUrl;
@Repository
public interface ShortUrlRepository extends JpaRepository<ShortUrl,Long> {
   ShortUrl findByCode(String code);
}
