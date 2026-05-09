# VaultFX Treasury Engine

Runnable stage-1 scaffold for a treasury workstation.

## Local run

Backend:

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

Open `http://localhost:8080/`.

