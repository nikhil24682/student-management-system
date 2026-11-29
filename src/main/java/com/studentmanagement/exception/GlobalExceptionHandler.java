package com.studentmanagement.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.dao.DataIntegrityViolationException;

import com.studentmanagement.controller.StudentController;
import com.studentmanagement.controller.EnrollmentController;

@ControllerAdvice(assignableTypes = {StudentController.class, EnrollmentController.class})
public class GlobalExceptionHandler {

    @ExceptionHandler(StudentNotFoundException.class)
    public ModelAndView handleStudentNotFound() {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.NOT_FOUND);
        view.addObject("errorMessage", "Student not found.");
        return view;
    }

    @ExceptionHandler(StudentHasEnrollmentsException.class)
    public ModelAndView handleStudentHasEnrollments() {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.CONFLICT);
        view.addObject("errorMessage",
                "This student has enrollment records and cannot be deleted.");
        return view;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView handleDataConflict() {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.CONFLICT);
        view.addObject("errorMessage",
                "This change conflicts with related records or existing data.");
        return view;
    }

    @ExceptionHandler(InvalidBranchCodeException.class)
    public ModelAndView handleInvalidBranchCode() {
        ModelAndView view = new ModelAndView("error");
        view.setStatus(HttpStatus.BAD_REQUEST);
        view.addObject("errorMessage", "Branch code must be 2 to 8 letters or numbers.");
        return view;
    }
}