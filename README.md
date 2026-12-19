# Bharosa — Pharmaceutical Supply Chain Tracing

A blockchain-based dApp for tracing pharmaceutical batches from manufacturer to pharmacy. Built with Solidity + Foundry (contracts), React + Vite + wagmi (frontend), and Spring Boot + Web3j (backend indexer).

## Architecture

```
onchain/     Solidity contracts (Foundry)
frontend/    React + Vite + Reown AppKit (wagmi)
backend/     Spring Boot + Web3j + SQLite
```

- **Contracts**: `PharmaSupplyChain` with role-based access (Manufacturer, Distributor, Pharmacy, Regulator, Auditor)
- **Frontend**: Reads from chain via wagmi, reads from backend for cached/search queries
- **Backend**: Polls contract events every 5s, stores in SQLite, serves REST API

## Prerequisites

- [Foundry](https://book.getfoundry.sh/getting-started/installation) (anvil, forge, cast)
- Node.js 18+
- Java 21+
- npm

## Local Development

### 1. Start local blockchain

```bash
anvil -b 5 --port 8545
```

### 2. Deploy contracts + seed data

```bash
cd onchain

# Deploy
PRIVATE_KEY=0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80 \
forge script script/PharmacySupplyChain.s.sol --broadcast --rpc-url http://127.0.0.1:8545

# Seed 3 batches
PRIVATE_KEY=0xac0974bec39a17e36ba4a6b4d238ff944bacb478cbed5efcae784d7bf4f2ff80 \
forge script script/Seeddata.s.sol --broadcast --rpc-url http://127.0.0.1:8545
```

### 3. Start backend

```bash
cd backend
./gradlew bootJar
java -jar build/libs/supplychaintracing-0.0.1-SNAPSHOT.jar
```

Backend runs on `http://localhost:8080`. API docs at `/swagger-ui.html`.

### 4. Start frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`.

## Testing

### Contracts

```bash
cd onchain
forge test
```

57 tests covering registration, transfer, delivery, recall, audit, expire, events, edge cases, roles, and fuzz.

### Backend

```bash
cd backend
./gradlew test
```

### Frontend

```bash
cd frontend
npx tsc --noEmit
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/batches` | All batches |
| GET | `/api/batches/{batchId}` | Single batch with transfer/audit history |
| GET | `/api/batches/search?q=` | Search by drug name |
| GET | `/api/batches/stats` | Dashboard statistics |
| GET | `/api/batches/manufacturer/{addr}` | Batches by manufacturer |
| GET | `/api/batches/owner/{addr}` | Batches by current owner |

## Environment Variables

### Frontend (`frontend/.env`)

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_REOWN_PROJECT_ID` | — | Reown (WalletConnect) project ID |
| `VITE_API_URL` | `http://localhost:8080` | Backend API URL |
| `VITE_BLOCKCHAIN_RPC_URL` | `http://127.0.0.1:8545` | Blockchain RPC |
| `VITE_CONTRACT_ADDRESS` | — | Deployed contract address |

### Backend (`backend/src/main/resources/application.yaml`)

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_BLOCKCHAIN_RPC_URL` | `http://127.0.0.1:8545` | Blockchain RPC |
| `VITE_CONTRACT_ADDRESS` | — | Deployed contract address |
| `CORS_ORIGINS` | `http://localhost:5173` | Allowed CORS origins |

## Contract Roles

| Role | Abilities |
|------|-----------|
| `MANUFACTURER_ROLE` | Register batches, transfer, recall own batches |
| `DISTRIBUTOR_ROLE` | Confirm delivery |
| `PHARMACY_ROLE` | Confirm delivery |
| `REGULATOR_ROLE` | Recall any batch, update IPFS/metadata |
| `AUDITOR_ROLE` | Submit audits |

The deployer account gets `DEFAULT_ADMIN_ROLE` + `REGULATOR_ROLE` + `AUDITOR_ROLE`.

## Seed Accounts (Anvil)

| Address | Role |
|---------|------|
| `0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266` | Admin + Regulator + Auditor + Manufacturer (seeded) |
| `0x70997970C51812dc3A010C7d01b50e0d17dc79C8` | Distributor |
| `0x3C44CdDdB6a900fa2b585dd299e03d12FA4293BC` | Pharmacy |
