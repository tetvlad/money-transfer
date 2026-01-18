package ru.netology.moneytransfer.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class TransferRequest {

    @NotBlank(message = "Введите номер карты отправителя")
    @Size(min = 16, message = "Номер карты отправителя должен быть 16 символов")
    private String cardFromNumber;

    @NotBlank(message = "Введите срок действия карты")
    private String cardFromValidTill;

    @NotBlank(message = "Введите CVV")
    @Size(min = 3, message = "CVV 3 символа")
    private String cardFromCVV;

    @NotBlank(message = "Введите номер карты получателя")
    @Size(min = 16, message = "Номер карты получателя должен быть 16 символов")
    private String cardToNumber;

    @NotNull(message = "Введите сумму перевода")
    @Valid
    private Amount amount;

    public TransferRequest() {}

    public String getCardFromNumber() { return cardFromNumber; }
    public void setCardFromNumber(String cardFromNumber) { this.cardFromNumber = cardFromNumber; }

    public String getCardFromValidTill() { return cardFromValidTill; }
    public void setCardFromValidTill(String cardFromValidTill) { this.cardFromValidTill = cardFromValidTill; }

    public String getCardFromCVV() { return cardFromCVV; }
    public void setCardFromCVV(String cardFromCVV) { this.cardFromCVV = cardFromCVV; }

    public String getCardToNumber() { return cardToNumber; }
    public void setCardToNumber(String cardToNumber) { this.cardToNumber = cardToNumber; }

    public Amount getAmount() { return amount; }
    public void setAmount(Amount amount) { this.amount = amount; }

    public static class Amount {
        @NotNull
        private Integer value;
        @NotBlank
        private String currency;

        public Amount() {}

        public Integer getValue() { return value; }
        public void setValue(Integer value) { this.value = value; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
    }
}