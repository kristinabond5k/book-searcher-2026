package com.example.bookplanner.openlibrary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenLibrarySearchResponseJson(
        @JsonProperty("docs") List<OpenLibrarySearchItemJson> search,
        @JsonProperty("numFound") Integer totalResults
) {
}
