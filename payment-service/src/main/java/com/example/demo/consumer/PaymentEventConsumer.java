package com.example.demo.consumer;

import com.example.demo.model.PaymentEvent;
import com.example.demo.producer.PaymentEventProducer;
import com.example.demo.repository.PaymentEventRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class PaymentEventConsumer {

    private final PaymentEventProducer paymentEventProducer;
    private final PaymentEventRepository paymentEventRepository;
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    public PaymentEventConsumer(PaymentEventRepository paymentEventRepository,
            JdbcTemplate jdbcTemplate,
            PaymentEventProducer paymentEventProducer) {
        this.paymentEventRepository = paymentEventRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.paymentEventProducer = paymentEventProducer;
    }

    @KafkaListener(topics = "order.created", groupId = "payment-group")
    @Transactional
    public void handleOrderCreated(String message) {
        try {
            JsonNode json = objectMapper.readTree(message);
            Long orderId = json.get("orderId").asLong();
            double amount = json.get("amount").asDouble();

            System.out.println("📨 Payment received for order: " + orderId);

            // IDEMPOTENCIA: verificar si ya procesamos esta orden
            if (paymentEventRepository.findByOrderId(orderId).isPresent()) {
                System.out.println("⚠️ Order " + orderId + " already processed. Ignoring.");
                return;
            }

            // Simular lógica de pago (80% éxito)
            boolean success = random.nextDouble() < 0.8;
            String paymentStatus = success ? "PAID" : "FAILED";

            System.out.println("💰 Payment " + (success ? "SUCCESS" : "FAILED") + " for order " + orderId);

            // Guardar registro de pago (idempotencia)
            PaymentEvent event = new PaymentEvent();
            event.setOrderId(orderId);
            event.setStatus(paymentStatus);
            event.setProcessedAt(LocalDateTime.now());
            paymentEventRepository.save(event);

            // ACTUALIZAR la orden en la base de datos
            String sql = "UPDATE orders SET status = ? WHERE id = ?";
            int updated = jdbcTemplate.update(sql, paymentStatus, orderId);
            // Cambiar de "event" a "paymentEvent"
            String paymentEvent = String.format(
                    "{\"orderId\":%d,\"status\":\"%s\"}",
                    orderId, paymentStatus);
            paymentEventProducer.sendPaymentCompleted(paymentEvent);
            System.out.println("📤 Payment completed event published for order " + orderId);
            if (updated > 0) {
                System.out.println("✅ Order " + orderId + " updated to " + paymentStatus);
            } else {
                System.out.println("❌ Order " + orderId + " not found");
            }

        } catch (Exception e) {
            System.err.println("Error processing payment: " + e.getMessage());
        }
    }
}