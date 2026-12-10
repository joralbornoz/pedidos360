package cl.duoc.pedidos360.rabbitmq.consumer.dlq;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DeadLetterConsumerTest {

    private final DeadLetterConsumer consumer = new DeadLetterConsumer();

    private Message message(String body, Map<String, Object> headers) {
        MessageProperties props = new MessageProperties();
        props.setConsumerQueue("q.pedidos360.stock.dlq");
        props.setReceivedRoutingKey("q.pedidos360.stock.dlq");
        headers.forEach(props::setHeader);
        return new Message(body.getBytes(StandardCharsets.UTF_8), props);
    }

    @Test
    void extraeColaOrigenMotivoEIntentosDesdeXDeath() {
        Map<String, Object> death = Map.of("queue", "q.pedidos360.stock", "reason", "rejected", "count", 3L);
        Message msg = message("{\"productId\":7}", Map.of("x-death", List.of(death)));

        DeadLetterConsumer.DeadLetterInfo info = consumer.describe(msg);

        assertEquals("q.pedidos360.stock.dlq", info.dlq());
        assertEquals("q.pedidos360.stock", info.colaOrigen());
        assertEquals("rejected", info.motivo());
        assertEquals(3L, info.intentos());
        assertEquals("{\"productId\":7}", info.payload());
    }

    @Test
    void sinHeaderXDeathUsaValoresPorDefecto() {
        DeadLetterConsumer.DeadLetterInfo info = consumer.describe(message("texto no JSON", Map.of()));

        assertEquals("desconocida", info.colaOrigen());
        assertEquals("desconocido", info.motivo());
        assertEquals(0L, info.intentos());
        assertEquals("texto no JSON", info.payload());
    }

    @Test
    void registrarNoLanzaExcepcionConPayloadInvalido() {
        assertDoesNotThrow(() -> consumer.handleDeadLetter(message("<<basura>>", Map.of())));
    }
}
