package com.example.shopflow.features.authentication.application;

public class InvalidRefreshTokenException extends RuntimeException{

    public InvalidRefreshTokenException(){
        super("Invalid or expired refresh token");
    }

}