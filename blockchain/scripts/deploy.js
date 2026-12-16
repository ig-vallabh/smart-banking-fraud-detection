const fs = require("fs");
const path = require("path");
const hre = require("hardhat");

async function main() {
  const [deployer] = await hre.ethers.getSigners();
  console.log("Deploying TransactionRegistry with account:", deployer.address);

  const Registry = await hre.ethers.getContractFactory("TransactionRegistry");
  const registry = await Registry.deploy();
  await registry.waitForDeployment();

  const contractAddress = await registry.getAddress();
  console.log("TransactionRegistry deployed to:", contractAddress);

  const output = {
    network: hre.network.name,
    chainId: hre.network.config.chainId || 31337,
    contractAddress,
    deployer: deployer.address,
    deployedAt: new Date().toISOString(),
  };

  const outPath = path.join(__dirname, "..", "deployed-contract.json");
  fs.writeFileSync(outPath, JSON.stringify(output, null, 2));
  console.log("Saved deployment metadata to:", outPath);
  console.log("\nNext: Set these environment variables before starting Spring Boot:");
  console.log(`  BLOCKCHAIN_CONTRACT_ADDRESS=${contractAddress}`);
  console.log("  BLOCKCHAIN_PRIVATE_KEY=<Account #0 private key printed by 'npx hardhat node'>");
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});
