package com.smartbanking.fraud.service;

import com.smartbanking.fraud.dto.BlockchainVerifyResponse;
import com.smartbanking.fraud.entity.AlertSeverity;
import com.smartbanking.fraud.entity.AlertType;
import com.smartbanking.fraud.entity.BankTransaction;
import com.smartbanking.fraud.entity.SecurityAlert;
import com.smartbanking.fraud.entity.TransactionStatus;
import com.smartbanking.fraud.repository.BankTransactionRepository;
import com.smartbanking.fraud.repository.SecurityAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.Utf8String;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.RawTransactionManager;
import org.web3j.tx.gas.DefaultGasProvider;
import org.web3j.utils.Numeric;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Integrates Java Spring Boot with the Solidity TransactionRegistry smart contract
 * running on the local Hardhat Ethereum network via Web3j.
 *
 * Security rule: Only SHA-256 hashes of non-sensitive transaction metadata are stored on-chain;
 * customer PII or banking credentials are NEVER written to the blockchain.
 */
@Service
public class BlockchainService {

    private static final Logger log = LoggerFactory.getLogger(BlockchainService.class);

    private final String rpcUrl;
    private final String contractAddress;
    private final String privateKey;
    private final BankTransactionRepository transactionRepository;
    private final SecurityAlertRepository alertRepository;

    public BlockchainService(
            @Value("${app.blockchain.rpc-url}") String rpcUrl,
            @Value("${app.blockchain.contract-address:}") String contractAddress,
            @Value("${app.blockchain.private-key:}") String privateKey,
            BankTransactionRepository transactionRepository,
            SecurityAlertRepository alertRepository) {
        this.rpcUrl = rpcUrl;
        this.contractAddress = contractAddress == null ? "" : contractAddress.trim();
        this.privateKey = privateKey == null ? "" : privateKey.trim();
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
    }

    public String getContractAddress() {
        return contractAddress;
    }

    public byte[] computeTransactionHashBytes(BankTransaction tx) {
        String canonicalPayload = tx.getTransactionCode() + "|"
                + tx.getCustomerId() + "|"
                + tx.getAmount().stripTrailingZeros().toPlainString() + "|"
                + tx.getLocation() + "|"
                + tx.getTransactionTimestamp().getEpochSecond();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return digest.digest(canonicalPayload.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public String computePayloadHashHex(BankTransaction tx) {
        return Numeric.toHexString(computeTransactionHashBytes(tx));
    }

    public boolean isBlockchainConnected() {
        if (contractAddress.isBlank()) {
            return false;
        }
        try {
            Web3j web3j = Web3j.build(new HttpService(rpcUrl));
            String version = web3j.web3ClientVersion().send().getWeb3ClientVersion();
            return version != null && !version.isBlank();
        } catch (Exception ex) {
            return false;
        }
    }

    public BankTransaction recordTransactionOnChain(BankTransaction tx) {
        byte[] hashBytes = computeTransactionHashBytes(tx);
        tx.setPayloadHash(Numeric.toHexString(hashBytes));

        if (contractAddress.isBlank() || privateKey.isBlank()) {
            log.info("Blockchain contract address or private key not configured; skipping on-chain write for {}",
                    tx.getTransactionCode());
            return transactionRepository.save(tx);
        }

        try {
            Web3j web3j = Web3j.build(new HttpService(rpcUrl));
            Credentials credentials = Credentials.create(privateKey);
            long chainId = web3j.ethChainId().send().getChainId().longValue();

            Function function = new Function(
                    "recordTransaction",
                    Arrays.asList(
                            new Utf8String(tx.getTransactionCode()),
                            new Bytes32(hashBytes),
                            new Bool(tx.getStatus() == TransactionStatus.SUSPICIOUS)
                    ),
                    Collections.emptyList()
            );

            String encodedFunction = FunctionEncoder.encode(function);
            RawTransactionManager txManager = new RawTransactionManager(web3j, credentials, chainId);
            EthSendTransaction txResponse = txManager.sendTransaction(
                    DefaultGasProvider.GAS_PRICE,
                    BigInteger.valueOf(300_000L),
                    contractAddress,
                    encodedFunction,
                    BigInteger.ZERO
            );

            if (txResponse.hasError()) {
                log.warn("Blockchain write error for {}: {}",
                        tx.getTransactionCode(), txResponse.getError().getMessage());
            } else {
                tx.setBlockchainTxHash(txResponse.getTransactionHash());
                tx.setBlockchainVerified(true);
            }
        } catch (Exception ex) {
            log.warn("Unable to reach Hardhat node at {} for {}: {}",
                    rpcUrl, tx.getTransactionCode(), ex.getMessage());
        }

        return transactionRepository.save(tx);
    }

    public BlockchainVerifyResponse verifyTransactionIntegrity(String transactionCode) {
        BankTransaction tx = transactionRepository.findByTransactionCode(transactionCode)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + transactionCode));

        byte[] expectedBytes = computeTransactionHashBytes(tx);
        String computedHex = Numeric.toHexString(expectedBytes);

        if (contractAddress.isBlank()) {
            return new BlockchainVerifyResponse(
                    transactionCode, false, false, tx.getPayloadHash(), computedHex,
                    tx.getBlockchainTxHash(), contractAddress,
                    "Smart contract address is not configured."
            );
        }

        try {
            Web3j web3j = Web3j.build(new HttpService(rpcUrl));
            String callerAddress = privateKey.isBlank()
                    ? "0x0000000000000000000000000000000000000000"
                    : Credentials.create(privateKey).getAddress();

            Function function = new Function(
                    "verifyTransaction",
                    Arrays.asList(
                            new Utf8String(transactionCode),
                            new Bytes32(expectedBytes)
                    ),
                    Arrays.asList(
                            new TypeReference<Bool>() {},
                            new TypeReference<Bool>() {},
                            new TypeReference<Bytes32>() {},
                            new TypeReference<Uint256>() {},
                            new TypeReference<Bool>() {}
                    )
            );

            String encoded = FunctionEncoder.encode(function);
            EthCall ethCall = web3j.ethCall(
                    Transaction.createEthCallTransaction(callerAddress, contractAddress, encoded),
                    DefaultBlockParameterName.LATEST
            ).send();

            if (ethCall.hasError()) {
                return new BlockchainVerifyResponse(
                        transactionCode, false, false, tx.getPayloadHash(), computedHex,
                        tx.getBlockchainTxHash(), contractAddress,
                        "Blockchain call failed: " + ethCall.getError().getMessage()
                );
            }

            List<Type> decoded = FunctionReturnDecoder.decode(ethCall.getValue(), function.getOutputParameters());
            boolean exists = (Boolean) decoded.get(0).getValue();
            boolean matches = (Boolean) decoded.get(1).getValue();
            byte[] onChainBytes = (byte[]) decoded.get(2).getValue();
            String onChainHex = Numeric.toHexString(onChainBytes);

            if (!exists) {
                return new BlockchainVerifyResponse(
                        transactionCode, true, false, onChainHex, computedHex,
                        tx.getBlockchainTxHash(), contractAddress,
                        "Transaction hash has not been recorded on the blockchain yet."
                );
            }

            if (!matches) {
                tx.setBlockchainVerified(false);
                transactionRepository.save(tx);

                SecurityAlert alert = new SecurityAlert();
                alert.setAlertType(AlertType.BLOCKCHAIN_MISMATCH);
                alert.setSeverity(AlertSeverity.HIGH);
                alert.setTitle("Blockchain Integrity Mismatch: " + transactionCode);
                alert.setDescription("Database record hash does not match immutable on-chain hash.");
                alert.setReferenceId(transactionCode);
                alertRepository.save(alert);

                return new BlockchainVerifyResponse(
                        transactionCode, true, false, onChainHex, computedHex,
                        tx.getBlockchainTxHash(), contractAddress,
                        "TAMPER DETECTED: Database hash differs from immutable blockchain record!"
                );
            }

            tx.setBlockchainVerified(true);
            transactionRepository.save(tx);
            return new BlockchainVerifyResponse(
                    transactionCode, true, true, onChainHex, computedHex,
                    tx.getBlockchainTxHash(), contractAddress,
                    "Integrity verified: database record matches immutable blockchain hash."
            );

        } catch (Exception ex) {
            return new BlockchainVerifyResponse(
                    transactionCode, false, false, tx.getPayloadHash(), computedHex,
                    tx.getBlockchainTxHash(), contractAddress,
                    "Blockchain node unreachable: " + ex.getMessage()
            );
        }
    }
}
