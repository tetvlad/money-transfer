package ru.netology.moneytransfer.model;

import jakarta.validation.constraints.NotBlank;

public class ConfirmOperationRequest {

    @NotBlank
    private String operationId;
    @NotBlank
    private String code;

    public ConfirmOperationRequest() {}

    public String getOperationId() { return operationId; }
    public void setOperationId(String operationId) { this.operationId = operationId; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
