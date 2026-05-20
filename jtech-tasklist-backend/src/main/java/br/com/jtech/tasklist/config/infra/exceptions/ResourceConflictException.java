/*
 *  @(#)ResourceConflictException.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.infra.exceptions;

public class ResourceConflictException extends BusinessException {
    public ResourceConflictException(String message) {
        super(message);
    }
}
