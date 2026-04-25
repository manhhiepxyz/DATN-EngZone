package com.manhhiepxyz.englishlearning.exception;

public class PremiumRequiredException extends BaseException {
    public PremiumRequiredException(String message) {
        super(message, 403);
    }
}
