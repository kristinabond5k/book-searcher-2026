package com.example.bookplanner.openlibrary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenLibrarySearchItemJson(
        @JsonProperty("title") String title,
        @JsonProperty("first_publish_year") Integer year,
        @JsonProperty("key") String imdbId,
        @JsonProperty("cover_i") Integer coverId,
        @JsonProperty("author_name") List<String> authors
) {
}
