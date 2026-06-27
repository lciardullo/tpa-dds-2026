package ar.edu.utn.frba.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitMQConfig {

    @Value("${donnatrack.events.exchange}")
    private String exchangeName;

    @Value("${donnatrack.events.queues.inactividad-prolongada}")
    private String queueInactividadName;

    @Value("${donnatrack.events.queues.donacion-asignada}")
    private String queueDonacionAsignadaName;

    @Value("${donnatrack.events.queues.aviso-donante}")
    private String queueAvisoDonanteName;

    @Value("${donnatrack.events.queues.mision-cumplida}")
    private String queueMisionCumplidaName;

    @Value("${donnatrack.events.queues.cambio-categoria}")
    private String queueCambioCategoriaName;

    @Value("${donnatrack.events.queues.notificacion-logistica}")
    private String queueNotificacionLogisticaName;

    @Value("${donnatrack.events.routing-keys.inactividad-prolongada}")
    private String routingKeyInactividad;

    @Value("${donnatrack.events.routing-keys.donacion-asignada}")
    private String routingKeyDonacionAsignada;

    @Value("${donnatrack.events.routing-keys.aviso-donante}")
    private String routingKeyAvisoDonante;

    @Value("${donnatrack.events.routing-keys.mision-cumplida}")
    private String routingKeyMisionCumplida;

    @Value("${donnatrack.events.routing-keys.cambio-categoria}")
    private String routingKeyCambioCategoria;

    @Value("${donnatrack.events.routing-keys.notificacion-logistica}")
    private String routingKeyNotificacionLogistica;

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public DirectExchange eventosExchange() {
        return new DirectExchange(exchangeName, true, false);
    }

    @Bean
    public Queue queueInactividad() {
        return QueueBuilder.durable(queueInactividadName).build();
    }

    @Bean
    public Queue queueDonacionAsignada() {
        return QueueBuilder.durable(queueDonacionAsignadaName).build();
    }

    @Bean
    public Queue queueAvisoDonante() {
        return QueueBuilder.durable(queueAvisoDonanteName).build();
    }

    @Bean
    public Queue queueMisionCumplida() {
        return QueueBuilder.durable(queueMisionCumplidaName).build();
    }

    @Bean
    public Queue queueCambioCategoria() {
        return QueueBuilder.durable(queueCambioCategoriaName).build();
    }

    @Bean
    public Queue queueNotificacionLogistica() {
        return QueueBuilder.durable(queueNotificacionLogisticaName).build();
    }

    @Bean
    public Binding bindingInactividad(Queue queueInactividad, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueInactividad).to(eventosExchange).with(routingKeyInactividad);
    }

    @Bean
    public Binding bindingDonacionAsignada(Queue queueDonacionAsignada, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueDonacionAsignada).to(eventosExchange).with(routingKeyDonacionAsignada);
    }

    @Bean
    public Binding bindingAvisoDonante(Queue queueAvisoDonante, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueAvisoDonante).to(eventosExchange).with(routingKeyAvisoDonante);
    }

    @Bean
    public Binding bindingMisionCumplida(Queue queueMisionCumplida, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueMisionCumplida).to(eventosExchange).with(routingKeyMisionCumplida);
    }

    @Bean
    public Binding bindingCambioCategoria(Queue queueCambioCategoria, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueCambioCategoria).to(eventosExchange).with(routingKeyCambioCategoria);
    }

    @Bean
    public Binding bindingNotificacionLogistica(Queue queueNotificacionLogistica, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueNotificacionLogistica).to(eventosExchange).with(routingKeyNotificacionLogistica);
    }
}
