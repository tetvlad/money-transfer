package ru.netology.moneytransfer.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.netology.moneytransfer.model.ConfirmOperationRequest;
import ru.netology.moneytransfer.model.TransferRequest;
import ru.netology.moneytransfer.service.TransferService;

import java.util.Collections;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*") // Без этой аннотации никак не смог связать бэк и фронт, разрешение на запросы от кого угодно
public class TransferController {

    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/transfer")
    public Map<String, String> transfer(@Valid @RequestBody TransferRequest request) {
        String id = service.processTransfer(request);
        return Collections.singletonMap("operationId", id);
    }

    @PostMapping("/confirmOperation")
    public Map<String, String> confirm(@Valid @RequestBody ConfirmOperationRequest request) {
        String id = service.confirmOperation(request);
        return Collections.singletonMap("operationId", id);
    }
}
