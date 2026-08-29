package com.yoowkim.checkmate.application.exception;

/** 요청한 도메인 리소스가 존재하지 않을 때 발생한다. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " not found: " + id);
    }
}
