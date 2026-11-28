import com.rabbitmq.client.*;
import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import java.sql.DriverManager;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/** Uses an exclusive, auto-deleted queue and SELECT 1; never publishes to application queues. */
public class ObservabilidadRabbitJdbcSmoke {
    public static void main(String[] args) throws Exception {
        var factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");
        Span root = GlobalOpenTelemetry.getTracer("donatrack.smoke").spanBuilder("observability.rabbit.jdbc").startSpan();
        var logger = org.slf4j.LoggerFactory.getLogger(ObservabilidadRabbitJdbcSmoke.class);
        try (var scope = root.makeCurrent(); var connection = factory.newConnection(); var channel = connection.createChannel()) {
            String expected = root.getSpanContext().getTraceId();
            String queue = "observability-smoke-" + UUID.randomUUID();
            channel.queueDeclare(queue, false, true, true, null);
            var completed = new CountDownLatch(1);
            var received = new AtomicReference<String>();
            var header = new AtomicReference<String>();
            channel.basicConsume(queue, true, (tag, delivery) -> {
                received.set(Span.current().getSpanContext().getTraceId());
                var headers = delivery.getProperties().getHeaders();
                header.set(headers == null ? "" : String.valueOf(headers.get("traceparent")));
                logger.info("operation=smoke.rabbit.consume outcome=success");
                completed.countDown();
            }, tag -> {});
            channel.basicPublish("", queue, null, "observability test".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            if (!completed.await(15, TimeUnit.SECONDS)) throw new IllegalStateException("Rabbit consumer timeout");
            if (!header.get().contains(expected)) throw new IllegalStateException("Missing traceparent on Rabbit message");
            if (!expected.equals(received.get())) throw new IllegalStateException("Consumer lost producer trace context");
            try (var db = DriverManager.getConnection("jdbc:mysql://localhost:3309/donatrack_auth?useSSL=false&allowPublicKeyRetrieval=true",
                    "root", System.getenv("SMOKE_DB_PASSWORD")); var statement = db.createStatement(); var result = statement.executeQuery("SELECT 1")) {
                if (!result.next() || result.getInt(1) != 1) throw new IllegalStateException("JDBC smoke failed");
            }
            logger.info("operation=smoke.complete outcome=success");
            logger.error("operation=smoke.simulated_error outcome=expected");
            GlobalOpenTelemetry.getMeter("donatrack.smoke").counterBuilder("donatrack.observability.smoke").build().add(1);
            System.out.println("SMOKE_TRACE_ID=" + expected);
        } finally {
            root.end();
        }
        Thread.sleep(18000);
    }
}

