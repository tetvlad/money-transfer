package ru.netology.moneytransfer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.netology.moneytransfer.model.ConfirmOperationRequest;
import ru.netology.moneytransfer.model.TransferRequest;
import ru.netology.moneytransfer.repository.TransferRepository;
import java.util.UUID;

@Service
public class TransferService {
    private static final Logger logger = LoggerFactory.getLogger(TransferService.class);
    private final TransferRepository repository;

    public TransferService(TransferRepository repository) {
        this.repository = repository;
    }

    public String processTransfer(TransferRequest request) {
        String operationId = UUID.randomUUID().toString();
        repository.saveTransfer(operationId, request);

        logger.info("New transfer request. OperationId: {}", operationId);

        return operationId;
    }

    public String confirmOperation(ConfirmOperationRequest request) {
        TransferRequest transferData = repository.getTransfer(request.getOperationId());

        if (transferData == null) {
            logger.error("Operation not found: {}", request.getOperationId());
            throw new IllegalArgumentException("Нет такой операции");
        }

        if (!"0000".equals(request.getCode())) {
            logger.warn("Invalid code for operation: {}", request.getOperationId());
            throw new IllegalArgumentException("Неверный код подтверждения");
        }

        logger.info("TRANSFER CONFIRMED | ID: {} | From: {} | To: {} | Amount: {} {} | Commission: {}",
                request.getOperationId(),
                transferData.getCardFromNumber(),
                transferData.getCardToNumber(),
                transferData.getAmount().getValue(),
                transferData.getAmount().getCurrency(),
                transferData.getAmount().getValue() * 0.015 // Комиссия в задании не указана, делаю 1,5%
        );

        repository.removeTransfer(request.getOperationId());
        return request.getOperationId();
    }
}