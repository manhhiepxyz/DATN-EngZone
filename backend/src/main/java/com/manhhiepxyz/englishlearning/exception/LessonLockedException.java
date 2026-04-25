package com.manhhiepxyz.englishlearning.exception;

public class LessonLockedException extends BaseException {
    public LessonLockedException(String message) {
        super(message, 403); // 403 Forbidden
    }
}
