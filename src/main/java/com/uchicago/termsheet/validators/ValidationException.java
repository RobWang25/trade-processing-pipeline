package com.uchicago.termsheet.validators;

public class ValidationException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String reasonCode;

    public ValidationException(String reasonCode, String message) {
        super(message);
        this.reasonCode = reasonCode;
    }

    public String getReasonCode() { return reasonCode; }
}
