package com.example.urlshortener.service;

import com.example.urlshortener.entity.UrlMapping;
import com.example.urlshortener.exception.ShortUrlNotFoundException;
import com.example.urlshortener.repository.UrlMappingRepository;
import com.example.urlshortener.util.Base64Codec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UrlShortenerService {

    private final UrlMappingRepository repository;

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerService(UrlMappingRepository repository) {
        this.repository = repository;
    }

    /**
     * Creates (or reuses) a short code for the given long URL.
     *
     * Flow:
     *  1. If we've already shortened this exact URL, return the existing mapping
     *     (keeps the table small and gives idempotent behaviour).
     *  2. Otherwise save the row first so the DB assigns an auto-increment ID.
     *  3. Encode that ID into a short, URL-safe Base64 string -> the short code.
     *  4. Persist the short code back onto the same row.
     */
    @Transactional
    public UrlMapping shorten(String originalUrl) {
        return repository.findByOriginalUrl(originalUrl)
                .orElseGet(() -> createNewMapping(originalUrl));
    }

    private UrlMapping createNewMapping(String originalUrl) {
        UrlMapping mapping = new UrlMapping(originalUrl);
        mapping = repository.save(mapping); // id is generated here

        String shortCode = Base64Codec.encode(mapping.getId());
        mapping.setShortCode(shortCode);

        return repository.save(mapping);
    }

    @Transactional
    public UrlMapping resolve(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
        mapping.setClickCount(mapping.getClickCount() + 1);
        return repository.save(mapping);
    }

    public UrlMapping getStats(String shortCode) {
        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new ShortUrlNotFoundException(shortCode));
    }

    public String buildShortUrl(String shortCode) {
        return baseUrl + "/" + shortCode;
    }
}
