package ru.netology.moneytransfer.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.netology.moneytransfer.model.ConfirmOperationRequest;
import ru.netology.moneytransfer.model.TransferRequest;
import ru.netology.moneytransfer.model.TransferResponse;
import ru.netology.moneytransfer.service.TransferService;

@RestController
@CrossOrigin(origins = "*")
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request) {
        String id = service.processTransfer(request);
        return new TransferResponse(id);
    }

    @PostMapping("/confirmOperation")
    public TransferResponse confirm(@Valid @RequestBody ConfirmOperationRequest request) {
        String id = service.confirmOperation(request);
        return new TransferResponse(id);
    }
}
