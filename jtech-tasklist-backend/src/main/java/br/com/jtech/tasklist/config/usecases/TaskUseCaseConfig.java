/*
 *  @(#)TaskUseCaseConfig.java
 *
 *  Copyright (c) J-Tech Solucoes em Informatica.
 *  All Rights Reserved.
 */
package br.com.jtech.tasklist.config.usecases;

import br.com.jtech.tasklist.application.core.usecases.CreateTaskUseCase;
import br.com.jtech.tasklist.application.core.usecases.DeleteTaskUseCase;
import br.com.jtech.tasklist.application.core.usecases.FindTaskUseCase;
import br.com.jtech.tasklist.application.core.usecases.UpdateTaskUseCase;
import br.com.jtech.tasklist.application.ports.output.TaskPersistenceOutputGateway;
import br.com.jtech.tasklist.application.ports.output.TasklistPersistenceOutputGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TaskUseCaseConfig {

    @Bean
    public CreateTaskUseCase createTaskUseCase(TaskPersistenceOutputGateway tasks,
                                               TasklistPersistenceOutputGateway tasklists) {
        return new CreateTaskUseCase(tasks, tasklists);
    }

    @Bean
    public FindTaskUseCase findTaskUseCase(TaskPersistenceOutputGateway tasks) {
        return new FindTaskUseCase(tasks);
    }

    @Bean
    public UpdateTaskUseCase updateTaskUseCase(TaskPersistenceOutputGateway tasks,
                                               TasklistPersistenceOutputGateway tasklists) {
        return new UpdateTaskUseCase(tasks, tasklists);
    }

    @Bean
    public DeleteTaskUseCase deleteTaskUseCase(TaskPersistenceOutputGateway tasks) {
        return new DeleteTaskUseCase(tasks);
    }
}
