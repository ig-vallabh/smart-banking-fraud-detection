package com.smartbanking.fraud.dto;

public class BlockchainVerifyResponse {
    private String transactionCode;
    private boolean blockchainConnected;
    private boolean integrityValid;
    private String storedPayloadHash;
    private String computedPayloadHash;
    private String blockchainTxHash;
    private String contractAddress;
    private String message;

    public BlockchainVerifyResponse(String transactionCode, boolean blockchainConnected, boolean integrityValid,
                                    String storedPayloadHash, String computedPayloadHash, String blockchainTxHash,
                                    String contractAddress, String message) {
        this.transactionCode = transactionCode;
        this.blockchainConnected = blockchainConnected;
        this.integrityValid = integrityValid;
        this.storedPayloadHash = storedPayloadHash;
        this.computedPayloadHash = computedPayloadHash;
        this.blockchainTxHash = blockchainTxHash;
        this.contractAddress = contractAddress;
        this.message = message;
    }

    public String getTransactionCode() { return transactionCode; }
    public boolean isBlockchainConnected() { return blockchainConnected; }
    public boolean isIntegrityValid() { return integrityValid; }
    public String getStoredPayloadHash() { return storedPayloadHash; }
    public String getComputedPayloadHash() { return computedPayloadHash; }
    public String getBlockchainTxHash() { return blockchainTxHash; }
    public String getContractAddress() { return contractAddress; }
    public String getMessage() { return message; }
}
