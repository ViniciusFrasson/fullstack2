/*
 *  @(#)InvalidInputException.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.infra.exceptions;

public class InvalidInputException extends BusinessException {
    public InvalidInputException(String message) {
        super(message);
    }
}
