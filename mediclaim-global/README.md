# Sample Hardhat 3 Beta Project (minimal)

This project has a minimal setup of Hardhat 3 Beta, without any plugins.

## What's included?

The project includes native support for TypeScript, Hardhat scripts, tasks, and support for Solidity compilation and tests.

## Running the backend against a local Ethereum test node (recommended for development)

Quick steps (PowerShell):

1. Start a local Hardhat node (pre-funded accounts):

```powershell
npx hardhat node
```

2. When the node starts it will print a list of accounts and their private keys. Copy one of the private keys.

3. Create a local application properties file and set the RPC URL and private key (copy the included example):

```powershell
# from project root
cp src\main\resources\application-local.properties.example src\main\resources\application-local.properties
# open and edit src\main\resources\application-local.properties and paste one of the private keys
# OR set env var (PowerShell):
$env:WEB3J_NODE = 'http://127.0.0.1:8545'
$env:WEB3J_PRIVATE_KEY = '0xyourprivatekeyhere'
```

4. Run the Spring Boot app (it will use the overridden properties):

```powershell
mvn -DskipTests spring-boot:run
```

Notes:
- The Hardhat node provides pre-funded accounts so your transactions will not fail with "insufficient funds".
- If you prefer Ganache, run Ganache and point `web3j.node` to the RPC URL shown by Ganache.
