package com.tuespotsolutions.customexception;

public class SectionNotFoundException extends RuntimeException{

    public SectionNotFoundException(String message)
    {
        super(message);
    }
}
