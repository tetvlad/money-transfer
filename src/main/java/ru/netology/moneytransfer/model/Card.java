package ru.netology.moneytransfer.model;

public class Card {
    private String number;
    private String validTill;
    private String cvv;
    private Long balance; // в копейках

    public Card(String number, String validTill, String cvv, Long balance) {
        this.number = number;
        this.validTill = validTill;
        this.cvv = cvv;
        this.balance = balance;
    }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getValidTill() { return validTill; }
    public void setValidTill(String validTill) { this.validTill = validTill; }

    public String getCvv() { return cvv; }
    public void setCvv(String cvv) { this.cvv = cvv; }

    public Long getBalance() { return balance; }
    public void setBalance(Long balance) { this.balance = balance; }
}
