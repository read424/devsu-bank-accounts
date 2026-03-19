package com.devsu.bank_accounts.tools;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.LocalDateTime;
import java.util.Properties;
import java.util.UUID;

/**
 * Simulador de evento CustomerCreatedEvent hacia el topic customer-events.
 * Uso: mvn exec:java -Dexec.mainClass="com.devsu.bank_accounts.tools.KafkaEventSimulator" \
 *        -Dexec.classpathScope=test \
 *        [-Dbootstrap.servers=localhost:9092] [-DclienteId=CLI-001] [-Dnombre="Juan Test"]
 */
public class KafkaEventSimulator {

    public static void main(String[] args) throws Exception {
        String bootstrapServers = System.getProperty("bootstrap.servers", "localhost:9092");
        String clienteId        = System.getProperty("clienteId", "CLI-" + System.currentTimeMillis());
        String nombre           = System.getProperty("nombre", "Cliente Simulado");
        Long   id               = Long.parseLong(System.getProperty("id", "999"));

        String payload = String.format("""
                {
                  "id": %d,
                  "clienteId": "%s",
                  "nombre": "%s",
                  "identificacion": "0000000000",
                  "direccion": "Calle Simulada 1",
                  "telefono": "0999999999",
                  "estado": true,
                  "timestamp": "%s"
                }
                """, id, clienteId, nombre, LocalDateTime.now());

        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        System.out.println("=== Enviando evento a Kafka ===");
        System.out.println("Bootstrap servers : " + bootstrapServers);
        System.out.println("Topic             : customer-events");
        System.out.println("clienteId         : " + clienteId);
        System.out.println("Payload:");
        System.out.println(payload);

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(props)) {
            producer.send(new ProducerRecord<>("customer-events", UUID.randomUUID().toString(), payload)).get();
            System.out.println("=== Evento enviado exitosamente ===");
        }
    }
}
