package cl.duoc.pedidos360.rabbitmq;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.sql.init.mode=never",
        "pedidos360.rabbit.listeners.auto-startup=false",   // <-- nueva
        "RABBITMQ_PASSWORD=test",
        "SUPABASE_DB_PASSWORD=test",
        "CATALOG_SERVICE_URL=http://localhost:8082"
})
class MsPedidos360RabbitmqApplicationTests {

    @Test
    void contextLoads() {
        // Verifica que el contexto de Spring arranca con una BD en memoria
    }
}