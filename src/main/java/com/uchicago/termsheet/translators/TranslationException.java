package com.uchicago.termsheet.translators;

public class TranslationException extends Exception {
    private static final long serialVersionUID = 1L;

    public TranslationException(String message) { super(message); }
    public TranslationException(String message, Throwable cause) { super(message, cause); }
}
