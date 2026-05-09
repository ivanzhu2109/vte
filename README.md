# VaultFX Treasury Engine

Stage-1 scaffold for an on-prem treasury workstation.

## Run locally

Backend API:

```bash
cd repo/backend
mvn spring-boot:run
```

Frontend dev server:

```bash
cd repo/frontend
npm install
npm run dev
```

## Tests

```bash
cd repo/backend
mvn test
```

## Docker

From the task root:

```bash
docker build -t vaultfx .
docker run --rm -p 8080:8080 vaultfx
```

Open `http://localhost:8080/` after the container starts.
