// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

/**
 * @title TransactionRegistry
 * @notice Stores tamper-evident SHA-256 hashes of banking transaction metadata.
 * @dev SECURITY RULE: Never store sensitive customer PII or banking credentials on-chain.
 */
contract TransactionRegistry {
    struct TransactionRecord {
        bytes32 dataHash;
        uint256 timestamp;
        bool isSuspicious;
        address recordedBy;
        bool exists;
    }

    mapping(string => TransactionRecord) private records;
    string[] private transactionCodes;

    event TransactionRecorded(
        string indexed transactionCodeRef,
        string transactionCode,
        bytes32 dataHash,
        bool isSuspicious,
        uint256 timestamp,
        address recordedBy
    );

    /**
     * @notice Stores an immutable transaction metadata hash on-chain.
     */
    function recordTransaction(
        string calldata transactionCode,
        bytes32 dataHash,
        bool isSuspicious
    ) external {
        require(bytes(transactionCode).length > 0, "Transaction code required");
        require(dataHash != bytes32(0), "Valid SHA-256 hash required");
        require(!records[transactionCode].exists, "Transaction already recorded");

        records[transactionCode] = TransactionRecord({
            dataHash: dataHash,
            timestamp: block.timestamp,
            isSuspicious: isSuspicious,
            recordedBy: msg.sender,
            exists: true
        });

        transactionCodes.push(transactionCode);

        emit TransactionRecorded(
            transactionCode,
            transactionCode,
            dataHash,
            isSuspicious,
            block.timestamp,
            msg.sender
        );
    }

    /**
     * @notice Verifies whether a database transaction's SHA-256 hash matches the immutable on-chain hash.
     */
    function verifyTransaction(
        string calldata transactionCode,
        bytes32 expectedHash
    )
        external
        view
        returns (
            bool exists,
            bool matches,
            bytes32 storedHash,
            uint256 timestamp,
            bool isSuspicious
        )
    {
        TransactionRecord memory rec = records[transactionCode];
        if (!rec.exists) {
            return (false, false, bytes32(0), 0, false);
        }
        return (
            true,
            rec.dataHash == expectedHash,
            rec.dataHash,
            rec.timestamp,
            rec.isSuspicious
        );
    }

    function getTotalRecords() external view returns (uint256) {
        return transactionCodes.length;
    }
}
