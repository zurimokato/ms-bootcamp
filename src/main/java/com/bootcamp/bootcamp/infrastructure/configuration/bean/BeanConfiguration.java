package com.bootcamp.bootcamp.infrastructure.configuration.bean;

import com.bootcamp.bootcamp.domain.api.IBootcampUseCasePort;
import com.bootcamp.bootcamp.domain.spi.IBootcampPersistencePort;
import com.bootcamp.bootcamp.domain.spi.ICapabilityServicePort;
import com.bootcamp.bootcamp.domain.usecase.BootcampUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public IBootcampUseCasePort bootcampUseCasePort(IBootcampPersistencePort persistencePort,
                                                     ICapabilityServicePort capabilityServicePort) {
        return new BootcampUseCase(persistencePort, capabilityServicePort);
    }
}
