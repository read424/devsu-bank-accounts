package com.devsu.bank_accounts.integration;

import com.devsu.bank_accounts.application.ports.output.CustomerRepositoryPort;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class CustomerKafkaIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CustomerRepositoryPort customerRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Cuando se publica un evento de cliente en Kafka, debe guardarse en clientes_mirror")
    void whenCustomerEventPublished_thenCustomerSavedInMirrorTable() throws Exception {
        Map<String, Object> event = Map.of(
                "id",             99L,
                "clienteId",      "CLI-TEST-001",
                "nombre",         "Carlos Test",
                "identificacion", "1234567890",
                "direccion",      "Calle Test 123",
                "telefono",       "0999999999",
                "estado",         true,
                "timestamp",      LocalDateTime.now().toString()
        );
        String message = objectMapper.writeValueAsString(event);

        publishToKafka("customer-events", message);

        await()
                .atMost(15, TimeUnit.SECONDS)
                .pollInterval(500, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    var customer = customerRepository.findByClienteId("CLI-TEST-001");
                    assertThat(customer).isPresent();
                    assertThat(customer.get().getFullName()).isEqualTo("Carlos Test");
                });
    }

    private void publishToKafka(String topic, String message) {
        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers());
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            producer.send(new ProducerRecord<>(topic, message)).get();
        } catch (Exception e) {
            throw new RuntimeException("Error publicando evento en Kafka", e);
        }
    }
}
