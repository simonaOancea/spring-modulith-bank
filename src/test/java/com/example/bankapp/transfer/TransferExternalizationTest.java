package com.example.bankapp.transfer;

import com.example.bankapp.TestContainersConfiguration;
import com.example.bankapp.account.AccountService;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaAdmin;
import org.testcontainers.containers.KafkaContainer;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestContainersConfiguration.class)
class TransferExternalizationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private com.example.bankapp.transfer.internal.TransferService transferService;

    @Autowired
    private KafkaContainer kafkaContainer;

    @Test
    void transferCompletedEventIsExternalizedToKafka() throws Exception {
        // Given: two accounts with funds
        var source = accountService.openAccount("Alice", "alice@example.com");
        accountService.credit(source.getIban(), new BigDecimal("1000.00"));
        var target = accountService.openAccount("Bob", "bob@example.com");

        // When: a transfer is completed
        transferService.initiateTransfer(source.getIban(), target.getIban(), new BigDecimal("250.00"));

        // Then: the event arrives on the Kafka topic
        try (var consumer = createConsumer()) {
            consumer.subscribe(List.of("transfer-completed"));

            ConsumerRecords<String, String> records = ConsumerRecords.empty();
            // Poll with timeout — event externalization may be async
            for (int i = 0; i < 30; i++) {
                records = consumer.poll(Duration.ofSeconds(1));
                if (!records.isEmpty()) break;
            }

            assertThat(records).isNotEmpty();
            var record = records.iterator().next();
            assertThat(record.value()).contains("sourceIban");
            assertThat(record.value()).contains("250.00");
        }
    }

    private KafkaConsumer<String, String> createConsumer() {
        return new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaContainer.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName(),
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName()
        ));
    }
}
