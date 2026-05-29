package com.example.bookplanner.openlibrary;

import com.example.bookplanner.dto.OpenLibrarySearchResultDto;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Component
public class OpenLibraryClient {

    private final RestClient openLibraryRestClient;

    public OpenLibraryClient(RestClient openLibraryRestClient) {
        this.openLibraryRestClient = openLibraryRestClient;
    }

    public OpenLibraryWorkJson fetchByImdbId(String rawImdbId) {
        String imdbId = normalizeImdbId(rawImdbId);
        OpenLibraryWorkJson body = openLibraryRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/works/" + imdbId + ".json")
                        .build())
                .retrieve()
                .body(OpenLibraryWorkJson.class);

        if (body == null) {
            throw new IllegalStateException("Порожня відповідь від OpenLibrary");
        }
        return body;
    }

    public static String normalizeImdbId(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return s;
        }
        if (s.startsWith("/works/")) {
            s = s.substring("/works/".length());
        }
        if (s.endsWith(".json")) {
            s = s.substring(0, s.length() - ".json".length());
        }
        return s;
    }

    public List<OpenLibrarySearchResultDto> searchBooksByTitle(String rawQuery) {
        String q = rawQuery == null ? "" : rawQuery.trim();
        if (q.length() < 2) {
            return List.of();
        }
        OpenLibrarySearchResponseJson body;
        try {
            body = openLibraryRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search.json")
                            .queryParam("title", q)
                            .queryParam("language", "eng")
                            .queryParam("limit", 20)
                            .build())
                    .retrieve()
                    .body(OpenLibrarySearchResponseJson.class);
        } catch (RestClientException e) {
            throw new IllegalStateException("Не вдалося звернутися до OpenLibrary: " + e.getMessage());
        }

        if (body == null) {
            return List.of();
        }
        if (body.search() == null || body.search().isEmpty()) {
            return List.of();
        }
        return body.search().stream()
                .map(OpenLibraryClient::toSearchDto)
                .toList();
    }

    private static OpenLibrarySearchResultDto toSearchDto(OpenLibrarySearchItemJson item) {
        String coverUrl = null;
        if (item.coverId() != null) {
            coverUrl = "https://covers.openlibrary.org/b/id/" + item.coverId() + "-M.jpg";
        }
        String year = item.year() != null ? String.valueOf(item.year()) : "";
        String workKey = item.imdbId() != null ? normalizeImdbId(item.imdbId()) : "";
        return new OpenLibrarySearchResultDto(
                item.title() != null ? item.title() : "",
                year,
                workKey,
                coverUrl
        );
    }

    public static String descriptionText(JsonNode descriptionNode) {
        if (descriptionNode == null || descriptionNode.isNull()) {
            return null;
        }
        if (descriptionNode.isTextual()) {
            return descriptionNode.asText();
        }
        JsonNode value = descriptionNode.get("value");
        if (value != null && value.isTextual()) {
            return value.asText();
        }
        return null;
    }
}
