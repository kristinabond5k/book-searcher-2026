package com.example.bookplanner.ui;

import com.example.bookplanner.dto.BookRequestDto;
import com.example.bookplanner.dto.BookResponseDto;
import jakarta.validation.constraints.NotBlank;

public class BookForm {

    @NotBlank(message = "Вкажіть назву")
    private String title = "";

    private Integer releaseYear;
    private String imdbId;
    private String plotSummary;
    private String posterUrl;
    private Integer totalPages;

    public static BookForm from(BookResponseDto dto) {
        BookForm f = new BookForm();
        f.setTitle(dto.title());
        f.setReleaseYear(dto.releaseYear());
        f.setImdbId(dto.imdbId());
        f.setPlotSummary(dto.plotSummary());
        f.setPosterUrl(dto.posterUrl());
        f.setTotalPages(dto.totalPages());
        return f;
    }

    public BookRequestDto toRequest() {
        return new BookRequestDto(title, releaseYear, imdbId, plotSummary, posterUrl, totalPages);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getImdbId() {
        return imdbId;
    }

    public void setImdbId(String imdbId) {
        this.imdbId = imdbId;
    }

    public String getPlotSummary() {
        return plotSummary;
    }

    public void setPlotSummary(String plotSummary) {
        this.plotSummary = plotSummary;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }
}
