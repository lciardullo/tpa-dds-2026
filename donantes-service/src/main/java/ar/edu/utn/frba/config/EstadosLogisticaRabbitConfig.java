package ar.edu.utn.frba.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class EstadosLogisticaRabbitConfig {
    public static final String COLA = "q.donaciones.estados-logistica";
    public static final String REINTENTOS = COLA + ".reintentos";
    public static final String ERRORES = COLA + ".errores";

    @Bean
    public org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory estadosLogisticaContainerFactory(
            org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        var factory = new org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        // El listener conserva el mensaje crudo y valida el JSON antes de decidir reintento o cola de errores.
        factory.setMessageConverter(new org.springframework.amqp.support.converter.SimpleMessageConverter());
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);
        factory.setDefaultRequeueRejected(false);
        factory.setPrefetchCount(1);
        factory.setConcurrentConsumers(1);
        return factory;
    }

    @Bean
    public Declarables estadosLogisticaTopology(DirectExchange eventosExchange) {
        var principal = QueueBuilder.durable(COLA).quorum().overflow(QueueBuilder.Overflow.rejectPublish)
                .withArgument("x-dead-letter-strategy", "at-least-once").deadLetterExchange(eventosExchange.getName())
                .deadLetterRoutingKey("logistica.estado.retry").build();
        var reintentos = QueueBuilder.durable(REINTENTOS).quorum().overflow(QueueBuilder.Overflow.rejectPublish)
                .withArgument("x-dead-letter-strategy", "at-least-once").ttl(5000).deadLetterExchange(eventosExchange.getName())
                .deadLetterRoutingKey("logistica.estado").build();
        var errores = QueueBuilder.durable(ERRORES).quorum().build();
        return new Declarables(principal, reintentos, errores,
                BindingBuilder.bind(principal).to(eventosExchange).with("logistica.estado"),
                BindingBuilder.bind(reintentos).to(eventosExchange).with("logistica.estado.retry"),
                BindingBuilder.bind(errores).to(eventosExchange).with("logistica.estado.error"));
    }
}
