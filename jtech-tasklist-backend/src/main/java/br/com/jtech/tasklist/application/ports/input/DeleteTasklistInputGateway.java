/*
 *  @(#)DeleteTasklistInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import java.util.UUID;

public interface DeleteTasklistInputGateway {
    void delete(UUID id, UUID ownerId, boolean cascade);
}
