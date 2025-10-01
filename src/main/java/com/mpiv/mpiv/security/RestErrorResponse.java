package com.mpiv.mpiv.security;

public record RestErrorResponse(int status, String message, String path) {
}
