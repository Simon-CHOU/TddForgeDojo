package com.mooctest.domain.model;

public class SubmissionRejectedException extends RuntimeException {
    public SubmissionRejectedException(String message) {
        super(message);
    }
}
