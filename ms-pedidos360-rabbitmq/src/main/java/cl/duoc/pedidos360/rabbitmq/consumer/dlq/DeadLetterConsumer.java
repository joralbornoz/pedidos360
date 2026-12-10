package cl.duoc.pedidos360.rabbitmq.consumer.dlq;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Registra los mensajes no entregados que llegan a las DLQ.
 *
 * Escucha las 3 dead-letter queues (notifications, stock y audit) y deja en el
 * log la cola de origen, el motivo del rechazo (header x-death), cuántas veces
 * murió el mensaje y su contenido. Recibe el Message crudo para no depender del
 * conversor JSON: un mensaje mal formado es justamente lo que suele terminar aquí.
 */
@Component
public class DeadLetterConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeadLetterConsumer.class);

    @RabbitListener(queues = {
            "${pedidos360.rabbit.dlqs.notifications}",
            "${pedidos360.rabbit.dlqs.stock}",
            "${pedidos360.rabbit.dlqs.audit}"
    }, ackMode = "AUTO")
    public void handleDeadLetter(Message message) {
        DeadLetterInfo info = describe(message);
        log.warn("[DLQ] Mensaje no entregado | dlq={} | colaOrigen={} | motivo={} | intentos={} | routingKey={} | payload={}",
                info.dlq(), info.colaOrigen(), info.motivo(), info.intentos(), info.routingKey(), info.payload());
    }

    /** Extrae los datos de diagnóstico del mensaje; separado para poder probarlo. */
    @SuppressWarnings("unchecked")
    DeadLetterInfo describe(Message message) {
        MessageProperties props = message.getMessageProperties();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        String colaOrigen = "desconocida";
        String motivo = "desconocido";
        long intentos = 0;

        Object xDeath = props.getHeaders().get("x-death");
        if (xDeath instanceof List<?> deaths && !deaths.isEmpty()
                && deaths.get(0) instanceof Map<?, ?> first) {
            Map<String, Object> death = (Map<String, Object>) first;
            colaOrigen = String.valueOf(death.getOrDefault("queue", colaOrigen));
            motivo = String.valueOf(death.getOrDefault("reason", motivo));
            Object count = death.get("count");
            if (count instanceof Number n) {
                intentos = n.longValue();
            }
        }

        return new DeadLetterInfo(props.getConsumerQueue(), colaOrigen, motivo, intentos,
                props.getReceivedRoutingKey(), payload);
    }

    record DeadLetterInfo(String dlq, String colaOrigen, String motivo, long intentos,
                          String routingKey, String payload) {
    }
}
