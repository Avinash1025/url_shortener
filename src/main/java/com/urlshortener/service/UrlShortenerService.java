package com.urlshortener.service;

import com.urlshortener.dto.ShortenRequest;
import com.urlshortener.dto.ShortenResponse;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.model.UrlMapping;
import com.urlshortener.repository.UrlMappingRepository;
import com.urlshortener.util.HashUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UrlShortenerService {

    private final UrlMappingRepository repository;

    @Value("${app.base-url}")
    private String baseUrl;

    public ShortenResponse shortenUrl(ShortenRequest request) {
        String originalUrl = request.getUrl();
        String shortCode = HashUtils.generateShortCode(originalUrl);

        // Handle potential collisions by appending a timestamp if code exists with
        // different URL
        UrlMapping existing = repository.findByShortCode(shortCode).orElse(null);
        if (existing != null && !existing.getOriginalUrl().equals(originalUrl)) {
            // Collision occurred, generate a new hash using a salt
            shortCode = HashUtils.generateShortCode(originalUrl + System.currentTimeMillis());
        }

        if (existing != null && existing.getOriginalUrl().equals(originalUrl)) {
            return buildResponse(existing);
        }

        UrlMapping newMapping = UrlMapping.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .createdAt(LocalDateTime.now())
                .clickCount(0)
                .build();

        repository.save(newMapping);
        log.info("Created short URL {} for original URL {}", shortCode, originalUrl);

        return buildResponse(newMapping);
    }

    public String getOriginalUrl(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("URL not found for short code: " + shortCode));

        // Increment click count
        mapping.setClickCount(mapping.getClickCount() + 1);
        repository.save(mapping);
        log.debug("Incremented click count for short code: {}", shortCode);

        return mapping.getOriginalUrl();
    }

    public List<UrlMapping> getAllUrls() {
        return repository.findAll();
    }

    private ShortenResponse buildResponse(UrlMapping mapping) {
        return ShortenResponse.builder()
                .shortUrl(baseUrl + mapping.getShortCode())
                .originalUrl(mapping.getOriginalUrl())
                .shortCode(mapping.getShortCode())
                .build();
    }
}
