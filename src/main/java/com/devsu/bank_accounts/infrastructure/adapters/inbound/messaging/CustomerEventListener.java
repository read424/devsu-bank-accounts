package com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging;

import com.devsu.bank_accounts.application.ports.input.CustomerSyncUseCase;
import com.devsu.bank_accounts.domain.model.Customer;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging.dto.CustomerEventDto;
import com.devsu.bank_accounts.infrastructure.adapters.inbound.messaging.mapper.CustomerEventMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventListener {

    private final CustomerSyncUseCase customerSyncUseCase;
    private final CustomerEventMapper customerEventMapper;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "customer-events", groupId = "accounts-group")
    public void listen(String message) {
        try {
            CustomerEventDto event = objectMapper.readValue(message, CustomerEventDto.class);
            Customer customer = customerEventMapper.toDomain(event);
            customerSyncUseCase.sync(customer);
            log.info("Cliente sincronizado en mirror: {}", customer.getClientId());
        } catch (Exception e) {
            log.error("Error procesando evento de cliente: {}", e.getMessage(), e);
        }
    }
}
