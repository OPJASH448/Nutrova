package com.nutrova.backend.dto;

public class AiGenerateResponse {

    private boolean success;
    private String text;
    private String message;

    public AiGenerateResponse() {
    }

    public AiGenerateResponse(boolean success, String text, String message) {
        this.success = success;
        this.text = text;
        this.message = message;
    }

    public static AiGenerateResponse ok(String text) {
        return new AiGenerateResponse(true, text, null);
    }

    public static AiGenerateResponse fail(String message) {
        return new AiGenerateResponse(false, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
