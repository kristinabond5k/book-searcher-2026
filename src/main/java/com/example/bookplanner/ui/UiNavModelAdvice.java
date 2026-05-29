package com.example.bookplanner.ui;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * {@code navSearchQuery} для шапки на всіх сторінках, включно з {@code /error} (без обмеження basePackages).
 */
@ControllerAdvice
public class UiNavModelAdvice {

    @ModelAttribute("navSearchQuery")
    public String navSearchQuery(HttpServletRequest request) {
        String q = request.getParameter("q");
        return q != null ? q : "";
    }
}
