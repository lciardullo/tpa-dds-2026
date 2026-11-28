package ar.edu.utn.frba.observability;

import java.util.List;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@AutoConfiguration
@EnableAspectJAutoProxy(proxyTargetClass = true)
@ConditionalOnProperty(name = "observability.operations.enabled", matchIfMissing = true)
public class ObservabilityAutoConfiguration {
    @Bean
    public BusinessOperationAspect businessOperationAspect(org.springframework.beans.factory.ObjectProvider<OperationContextResolver> resolvers) {
        return new BusinessOperationAspect(() -> resolvers.orderedStream().toList());
    }
}

