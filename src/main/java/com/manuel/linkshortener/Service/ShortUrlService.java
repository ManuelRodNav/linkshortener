package com.manuel.linkshortener.Service;

import com.manuel.linkshortener.Exceptions.CustomException;
import com.manuel.linkshortener.Repository.ShortUrlRepository;
import com.manuel.linkshortener.models.ShortUrl;
import java.net.URI;
import java.security.SecureRandom;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShortUrlService {

    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int CODE_LENGTH = 10;
    private static final int COLLISION_RETRIES = 5;

    @Autowired
    private ShortUrlRepository shortUrlRepository;

    private final SecureRandom random = new SecureRandom();

    @Transactional(readOnly = true)
    public List<ShortUrl> getAllUrls() {
        return shortUrlRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ShortUrl getUrl(String code) {
        return shortUrlRepository.findByCode(code);
    }

    @Transactional(readOnly = true)
    public List<ShortUrl> getActiveUrls() {
        Date now = new Date();
        return shortUrlRepository.findAll().stream()
                .filter(url -> url.getExpires_At() == null || url.getExpires_At().after(now))
                .toList();
    }

    private String generateBase62Code() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(BASE62.charAt(random.nextInt(BASE62.length())));
        }
        return code.toString();
    }

    private String validateAndNormalizeUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new CustomException("La URL no puede estar vacía");
        }
        URI uri = URI.create(rawUrl.trim());
        String scheme = uri.getScheme();
        if (scheme == null
                || (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {
            throw new CustomException("Solo se permiten URLs http o https válidas");
        }
        return uri.toString();
    }

    @Transactional
    public ShortUrl createShortUrl(String rawUrl, Date expiresAt) {
        String normalizedUrl = validateAndNormalizeUrl(rawUrl);
        Date now = new Date();

        for (int attempt = 0; attempt < COLLISION_RETRIES; attempt++) {
            String code = generateBase62Code();
            ShortUrl entity = new ShortUrl(code, normalizedUrl, now, expiresAt);
            try {
                return shortUrlRepository.saveAndFlush(entity);
            } catch (DataIntegrityViolationException ex) {
                System.out.println("Intento nº" + attempt);
            }
        }

        throw new IllegalStateException("No se pudo generar un código único tras varios reintentos");
    }
}