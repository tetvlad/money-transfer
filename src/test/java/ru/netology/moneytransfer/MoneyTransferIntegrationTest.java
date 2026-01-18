package ru.netology.moneytransfer;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.netology.moneytransfer.model.TransferRequest;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MoneyTransferIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Container
    private static final GenericContainer<?> myApp = new GenericContainer<>("alpine:latest")
            .withCommand("top");

    @Test
    void contextLoadsAndContainerIsRunning() {
        Assertions.assertTrue(myApp.isRunning());
    }

    @Test
    void transferEndpoint_ShouldWork() {

        TransferRequest request = new TransferRequest();
        request.setCardFromNumber("4242424242424242");
        request.setCardToNumber("4343434343434343");
        request.setCardFromCVV("123");
        request.setCardFromValidTill("10/30");
        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(1000);
        amount.setCurrency("RUR");
        request.setAmount(amount);

        ResponseEntity<String> response = restTemplate.postForEntity("/transfer", request, String.class);

        Assertions.assertEquals(200, response.getStatusCodeValue());
        Assertions.assertTrue(response.getBody().contains("operationId"));
    }
}
