package com.example.appointmentservice.exception;

public class DoctorUnavailableException extends RuntimeException {
    private final ApiResponseError error;

    public DoctorUnavailableException(ApiResponseError error, Exception cause) {
        super(error.message(), cause);
        this.error = error;
    }

    public ApiResponseError getError() {
        return error;
    }
}
