/*
 *  @(#)TasklistUseCaseConfig.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.application.core.usecases.DeleteTasklistUseCase;
import br.com.jtech.tasklist.application.core.usecases.FindTasklistUseCase;
import br.com.jtech.tasklist.application.core.usecases.UpdateTasklistUseCase;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TasklistUseCaseConfig {

    @Bean
    public FindTasklistUseCase findTasklistUseCase(TasklistPersistenceOutputGateway tasklists) {
        return new FindTasklistUseCase(tasklists);
    }

    @Bean
    public UpdateTasklistUseCase updateTasklistUseCase(TasklistPersistenceOutputGateway tasklists) {
        return new UpdateTasklistUseCase(tasklists);
    }

    @Bean
    public DeleteTasklistUseCase deleteTasklistUseCase(TasklistPersistenceOutputGateway tasklists,
                                                       TaskPersistenceOutputGateway tasks) {
        return new DeleteTasklistUseCase(tasklists, tasks);
    }
}
