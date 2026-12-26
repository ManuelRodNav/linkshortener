package com.manuel.linkshortener.Exceptions;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CustomException extends RuntimeException {
   private String message;
   private Date timestamp = new Date(); 
    public CustomException(String message){
        this.message = message;
    }
}
