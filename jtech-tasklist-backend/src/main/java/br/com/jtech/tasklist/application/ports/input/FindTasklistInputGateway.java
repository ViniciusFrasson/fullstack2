/*
 *  @(#)FindTasklistInputGateway.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.application.ports.input;

import br.com.jtech.tasklist.application.core.domains.Tasklist;

import java.util.List;
import java.util.UUID;

public interface FindTasklistInputGateway {
    List<Tasklist> findAllByOwner(UUID ownerId);

    Tasklist findByIdAndOwner(UUID id, UUID ownerId);
}
