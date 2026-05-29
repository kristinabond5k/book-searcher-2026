package com.example.bookplanner.ui;

import com.example.bookplanner.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(basePackages = "com.example.bookplanner.ui")
public class UiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView notFound(ResourceNotFoundException ex) {
        ModelAndView mv = new ModelAndView("error-ui");
        mv.addObject("message", ex.getMessage());
        mv.addObject("status", 404);
        mv.addObject("navSearchQuery", "");
        return mv;
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView badRequest(IllegalStateException ex) {
        ModelAndView mv = new ModelAndView("error-ui");
        mv.addObject("message", ex.getMessage());
        mv.addObject("status", 400);
        mv.addObject("navSearchQuery", "");
        return mv;
    }
}
