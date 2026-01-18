package ru.netology.moneytransfer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.netology.moneytransfer.model.ConfirmOperationRequest;
import ru.netology.moneytransfer.model.TransferRequest;
import ru.netology.moneytransfer.repository.TransferRepository;
import ru.netology.moneytransfer.service.TransferService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository repository;

    @InjectMocks
    private TransferService service;

    private TransferRequest request;

    @BeforeEach
    void setUp() {
        request = new TransferRequest();
        request.setCardFromNumber("4242424242424242");
        request.setCardToNumber("4343434343434343");
        request.setCardFromCVV("123");
        request.setCardFromValidTill("10/30");

        TransferRequest.Amount amount = new TransferRequest.Amount();
        amount.setValue(50000);
        amount.setCurrency("RUR");
        request.setAmount(amount);
    }

    @Test
    void processTransfer_ShouldReturnOperationId() {
        String operationId = service.processTransfer(request);

        assertNotNull(operationId);
        assertFalse(operationId.isEmpty());

        Mockito.verify(repository, Mockito.times(1))
                .saveTransfer(eq(operationId), eq(request));
    }

    @Test
    void confirmOperation_Success() {
        String id = "test-id";

        Mockito.when(repository.getTransfer(id)).thenReturn(request);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId(id);
        confirmRequest.setCode("0000");

        String resultId = service.confirmOperation(confirmRequest);

        assertEquals(id, resultId);

        Mockito.verify(repository).removeTransfer(id);
    }

    @Test
    void confirmOperation_WrongCode_ShouldThrowException() {
        String id = "test-id";
        Mockito.when(repository.getTransfer(id)).thenReturn(request);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId(id);
        confirmRequest.setCode("1111");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.confirmOperation(confirmRequest);
        });

        assertEquals("Неверный код подтверждения", exception.getMessage());

        Mockito.verify(repository, Mockito.never()).removeTransfer(any());
    }

    @Test
    void confirmOperation_OperationNotFound_ShouldThrowException() {
        String id = "unknown-id";
        Mockito.when(repository.getTransfer(id)).thenReturn(null);

        ConfirmOperationRequest confirmRequest = new ConfirmOperationRequest();
        confirmRequest.setOperationId(id);
        confirmRequest.setCode("0000");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            service.confirmOperation(confirmRequest);
        });

        assertEquals("Операция не найдена", exception.getMessage());
    }
}