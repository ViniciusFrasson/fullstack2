/*
 *  @(#)UpdateTasklistInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Tasklist;

import java.util.UUID;

public interface UpdateTasklistInputGateway {
    Tasklist rename(UUID id, UUID ownerId, String newName);
}
