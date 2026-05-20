/*
 *  @(#)BusinessException.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.infra.exceptions;

/**
 * Base for domain-level business rule violations.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
