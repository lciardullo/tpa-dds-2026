package ar.edu.utn.frba.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
    @Bean
    public MessageRecoverer incentivosMessageRecoverer() {
        return new RejectAndDontRequeueRecoverer();
    }
    @Value("${donnatrack.events.queues.incentivos}") private String incentivosQueue;
    @Value("${donnatrack.events.queues.incentivos-errores}") private String erroresQueue;
    @Value("${donnatrack.events.exchange}") private String exchange;
    @Value("${donnatrack.events.routing-keys.incentivos-perfil}") private String perfilKey;
    @Value("${donnatrack.events.routing-keys.incentivos-donacion}") private String donacionKey;
    @Value("${donnatrack.events.routing-keys.incentivos-error}") private String errorKey;

    @Bean public Queue queueIncentivos() {
        return QueueBuilder.durable(incentivosQueue).deadLetterExchange(exchange).deadLetterRoutingKey(errorKey).build();
    }
    @Bean public Queue queueIncentivosErrores() { return QueueBuilder.durable(erroresQueue).build(); }
    @Bean public Binding bindingIncentivosPerfil(Queue queueIncentivos, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueIncentivos).to(eventosExchange).with(perfilKey);
    }
    @Bean public Binding bindingIncentivosDonacion(Queue queueIncentivos, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueIncentivos).to(eventosExchange).with(donacionKey);
    }
    @Bean public Binding bindingIncentivosErrores(Queue queueIncentivosErrores, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueIncentivosErrores).to(eventosExchange).with(errorKey);
    }
    // este es el canal de comunicacion, donde voy a publicar
    @Bean
    public DirectExchange eventosExchange(@Value("${donnatrack.events.exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMandatory(true);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
