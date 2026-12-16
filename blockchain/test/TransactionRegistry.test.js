const { expect } = require("chai");
const { ethers } = require("hardhat");

describe("TransactionRegistry", function () {
  it("records a transaction hash and verifies integrity", async function () {
    const Registry = await ethers.getContractFactory("TransactionRegistry");
    const registry = await Registry.deploy();
    await registry.waitForDeployment();

    const code = "TXN-20261216-ABC123";
    const hash = ethers.sha256(ethers.toUtf8Bytes("TXN-20261216-ABC123|CUST-SYN-101|5000|Bengaluru, IN|1700000000"));

    await expect(registry.recordTransaction(code, hash, false))
      .to.emit(registry, "TransactionRecorded");

    const [exists, matches, storedHash, , isSuspicious] =
      await registry.verifyTransaction(code, hash);

    expect(exists).to.equal(true);
    expect(matches).to.equal(true);
    expect(storedHash).to.equal(hash);
    expect(isSuspicious).to.equal(false);
    expect(await registry.getTotalRecords()).to.equal(1n);
  });

  it("detects tampering when expected hash differs from stored hash", async function () {
    const Registry = await ethers.getContractFactory("TransactionRegistry");
    const registry = await Registry.deploy();
    await registry.waitForDeployment();

    const code = "TXN-20261216-TAMPER";
    const originalHash = ethers.sha256(ethers.toUtf8Bytes("original-amount-1000"));
    const tamperedHash = ethers.sha256(ethers.toUtf8Bytes("tampered-amount-999999"));

    await registry.recordTransaction(code, originalHash, true);

    const [exists, matches, , , isSuspicious] =
      await registry.verifyTransaction(code, tamperedHash);

    expect(exists).to.equal(true);
    expect(matches).to.equal(false);
    expect(isSuspicious).to.equal(true);
  });

  it("rejects duplicate transaction codes", async function () {
    const Registry = await ethers.getContractFactory("TransactionRegistry");
    const registry = await Registry.deploy();
    await registry.waitForDeployment();

    const code = "TXN-DUP-001";
    const hash = ethers.sha256(ethers.toUtf8Bytes("payload"));

    await registry.recordTransaction(code, hash, false);
    await expect(registry.recordTransaction(code, hash, false))
      .to.be.revertedWith("Transaction already recorded");
  });
});
