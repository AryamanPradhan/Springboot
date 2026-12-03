package com.ecommerce.ecom.exception;

public class ResourceNotFoundException extends RuntimeException
{
    public  ResourceNotFoundException(String message){
        super(message);
    }
}
