package ru.netology.moneytransfer.service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.netology.moneytransfer.model.Card;
import ru.netology.moneytransfer.model.ConfirmOperationRequest;
import ru.netology.moneytransfer.model.TransferRequest;
import ru.netology.moneytransfer.repository.CardRepository;
import ru.netology.moneytransfer.repository.TransferRepository;

import java.util.UUID;

@Service
public class TransferService {
    private static final Logger logger = LoggerFactory.getLogger(TransferService.class);
    private final TransferRepository transferRepository;
    private final CardRepository cardRepository;

    public TransferService(TransferRepository transferRepository, CardRepository cardRepository) {
        this.transferRepository = transferRepository;
        this.cardRepository = cardRepository;
    }

    public String processTransfer(TransferRequest request) {
        // 1. Проверяем существование карты отправителя
        Card cardFrom = cardRepository.getCard(request.getCardFromNumber());
        if (cardFrom == null) {
            logger.error("Card not found: {}", request.getCardFromNumber());
            throw new IllegalArgumentException("Карта отправителя не найдена");
        }

        // 2. Проверяем CVV и срок действия
        if (!cardFrom.getCvv().equals(request.getCardFromCVV())) {
            logger.error("Invalid CVV for card: {}", request.getCardFromNumber());
            throw new IllegalArgumentException("Неверный CVV код");
        }
        if (!cardFrom.getValidTill().equals(request.getCardFromValidTill())) {
            logger.error("Invalid validTill for card: {}", request.getCardFromNumber());
            throw new IllegalArgumentException("Неверный срок действия карты");
        }

        // 3. Проверяем баланс (учитываем комиссию 1.5%)
        Integer amount = request.getAmount().getValue();
        Double commission = amount * 0.015;
        Long totalAmount = amount + commission.longValue();

        if (cardFrom.getBalance() < totalAmount) {
            logger.error("Insufficient funds on card: {}. Balance: {}, Required: {}",
                    request.getCardFromNumber(), cardFrom.getBalance(), totalAmount);
            throw new IllegalArgumentException("Недостаточно средств на карте");
        }

        // 4. Проверяем существование карты получателя
        Card cardTo = cardRepository.getCard(request.getCardToNumber());
        if (cardTo == null) {
            logger.error("Recipient card not found: {}", request.getCardToNumber());
            throw new IllegalArgumentException("Карта получателя не найдена");
        }

        // 5. Генерируем ID и сохраняем операцию
        String operationId = UUID.randomUUID().toString();
        transferRepository.saveTransfer(operationId, request);

        logger.info("New transfer request. OperationId: {}", operationId);
        return operationId;
    }

    public String confirmOperation(ConfirmOperationRequest request) {
        TransferRequest transferData = transferRepository.getTransfer(request.getOperationId());

        if (transferData == null) {
            logger.error("Operation not found: {}", request.getOperationId());
            throw new IllegalArgumentException("Операция не найдена");
        }

        if (!"0000".equals(request.getCode())) {
            logger.warn("Invalid code for operation: {}", request.getOperationId());
            throw new IllegalArgumentException("Неверный код подтверждения");
        }

        // Выполняем реальное списание и зачисление
        Card cardFrom = cardRepository.getCard(transferData.getCardFromNumber());
        Card cardTo = cardRepository.getCard(transferData.getCardToNumber());

        Integer amount = transferData.getAmount().getValue();
        Double commission = amount * 0.015;
        Long totalAmount = amount + commission.longValue();

        // Списываем с карты отправителя
        cardRepository.updateBalance(cardFrom.getNumber(), cardFrom.getBalance() - totalAmount);

        // Зачисляем на карту получателя (без комиссии)
        cardRepository.updateBalance(cardTo.getNumber(), cardTo.getBalance() + amount);

        logger.info("TRANSFER CONFIRMED | ID: {} | From: {} | To: {} | Amount: {} {} | Commission: {} | BalanceFrom: {} | BalanceTo: {}",
                request.getOperationId(),
                transferData.getCardFromNumber(),
                transferData.getCardToNumber(),
                transferData.getAmount().getValue(),
                transferData.getAmount().getCurrency(),
                commission,
                cardFrom.getBalance(),
                cardTo.getBalance()
        );

        transferRepository.removeTransfer(request.getOperationId());
        return request.getOperationId();
    }
}