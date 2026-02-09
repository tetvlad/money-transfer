package ru.netology.moneytransfer.repository;

import org.springframework.stereotype.Repository;
import ru.netology.moneytransfer.model.Card;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class CardRepository {
    private final Map<String, Card> cards = new ConcurrentHashMap<>();

    public CardRepository() {
        // Для инициализации тестовых карт
        cards.put("1111111111111111", new Card("1111111111111111", "12/26", "123", 1000000L));
        cards.put("2222222222222222", new Card("2222222222222222", "12/27", "456", 500000L));
        cards.put("4242424242424242", new Card("4242424242424242", "10/30", "123", 2000000L));
        cards.put("4343434343434343", new Card("4343434343434343", "11/28", "789", 300000L));
    }

    public Card getCard(String number) {
        return cards.get(number);
    }

    public synchronized void updateBalance(String cardNumber, Long newBalance) {
        Card card = cards.get(cardNumber);
        if (card != null) {
            card.setBalance(newBalance);
        }
    }
}

