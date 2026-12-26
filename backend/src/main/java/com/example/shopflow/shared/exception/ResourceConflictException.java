package com.example.shopflow.shared.exception;

public class ResourceConflictException extends BusinessException{
    public ResourceConflictException(String message){
        super(message);
    }
}