package ru.netology.moneytransfer.repository;

import org.springframework.stereotype.Repository;
import ru.netology.moneytransfer.model.TransferRequest;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class TransferRepository {
    private final Map<String, TransferRequest> transfers = new ConcurrentHashMap<>();

    public void saveTransfer(String id, TransferRequest transfer) {
        transfers.put(id, transfer);
    }

    public TransferRequest getTransfer(String id) {
        return transfers.get(id);
    }

    public void removeTransfer(String id) {
        transfers.remove(id);
    }
}
