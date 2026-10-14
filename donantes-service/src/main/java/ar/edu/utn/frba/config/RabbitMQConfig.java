package ar.edu.utn.frba.config;

import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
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
        template.setMessageConverter(messageConverter);
        template.setMandatory(true);
        return template;
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        RabbitAdmin admin = new RabbitAdmin(connectionFactory);
        admin.setAutoStartup(true);
        return admin;
    }
    /*
     * @Bean
     * public ApplicationRunner testRabbit(RabbitTemplate rabbitTemplate) {
     * return args -> {
     * rabbitTemplate.convertAndSend("eventos", "donante.inactivo",
     * "mensaje de prueba");
     * System.out.println("Mensaje de prueba enviado a RabbitMQ");
     * };
     * }
     */
}
