package com.example.bookplanner.openlibrary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenLibraryWorkJson(
        @JsonProperty("title") String title,
        @JsonProperty("key") String imdbId,
        @JsonProperty("description") JsonNode plot,
        @JsonProperty("covers") List<Integer> covers,
        @JsonProperty("first_publish_date") String year
) {
}
