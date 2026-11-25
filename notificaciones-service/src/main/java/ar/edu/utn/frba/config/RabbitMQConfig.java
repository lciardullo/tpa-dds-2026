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

    @Bean
    public org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory notificacionesContainerFactory(
            org.springframework.amqp.rabbit.connection.ConnectionFactory connectionFactory) {
        var factory = new org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(new org.springframework.amqp.support.converter.SimpleMessageConverter());
        factory.setAcknowledgeMode(org.springframework.amqp.core.AcknowledgeMode.AUTO);
        factory.setDefaultRequeueRejected(true);
        factory.setPrefetchCount(1);
        factory.setConcurrentConsumers(1);
        return factory;
    }

    @Bean
    public org.springframework.amqp.rabbit.core.RabbitTemplate rabbitTemplate(org.springframework.amqp.rabbit.connection.ConnectionFactory cf) {
        var template = new org.springframework.amqp.rabbit.core.RabbitTemplate(cf);
        template.setMandatory(true);
        return template;
    }

    @Bean
    public org.springframework.amqp.core.Declarables reintentosNotificaciones(DirectExchange eventosExchange) {
        var elementos = new java.util.ArrayList<org.springframework.amqp.core.Declarable>();
        var errores = QueueBuilder.durable("q.notificaciones.errores").quorum().build();
        elementos.add(errores);
        elementos.add(BindingBuilder.bind(errores).to(eventosExchange).with("notificacion.error"));
        for (String key : java.util.List.of(routingKeyInactividad, routingKeyDonacionAsignada, routingKeyAvisoDonante,
                routingKeyBienvenidaEntidad, routingKeyMisionCumplida, routingKeyCambioCategoria, routingKeyNotificacionLogistica)) {
            var cola = QueueBuilder.durable("q.notificaciones.reintentos." + key).quorum()
                    .overflow(QueueBuilder.Overflow.rejectPublish).withArgument("x-dead-letter-strategy", "at-least-once")
                    .ttl(5000).deadLetterExchange(eventosExchange.getName()).deadLetterRoutingKey(key).build();
            elementos.add(cola);
            elementos.add(BindingBuilder.bind(cola).to(eventosExchange).with("notificacion.retry." + key));
        }
        return new org.springframework.amqp.core.Declarables(elementos);
    }

    @Value("${donnatrack.events.exchange}")
    private String exchangeName;

    @Value("${donnatrack.events.queues.inactividad-prolongada}")
    private String queueInactividadName;

    @Value("${donnatrack.events.queues.donacion-asignada}")
    private String queueDonacionAsignadaName;

    @Value("${donnatrack.events.queues.aviso-donante}")
    private String queueAvisoDonanteName;

    @Value("${donnatrack.events.queues.bienvenida-entidad}")
    private String queueBienvenidaEntidadName;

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

    @Value("${donnatrack.events.routing-keys.bienvenida-entidad}")
    private String routingKeyBienvenidaEntidad;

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
    public Queue queueBienvenidaEntidad() {
        return QueueBuilder.durable(queueBienvenidaEntidadName).build();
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
    public Binding bindingBienvenidaEntidad(Queue queueBienvenidaEntidad, DirectExchange eventosExchange) {
        return BindingBuilder.bind(queueBienvenidaEntidad).to(eventosExchange).with(routingKeyBienvenidaEntidad);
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
