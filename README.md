# Mugloar Dragon Trainer Backend

Backend API for playing and automating the Mugloar Dragon Trainer game.

The application is built with:

- Java 17
- Spring Boot
- Maven
- Spring `RestClient`
- JUnit 5
- Docker / Docker Compose

The backend communicates with the Mugloar helper API, stores the current game state in memory, exposes REST endpoints for manual gameplay, and includes automation endpoints that can run the game toward a target score.

---

## Features

- Start a new Mugloar game
- Store current game state in memory
- Fetch available ads/messages
- Solve selected ads/messages manually
- Fetch shop items
- Buy shop items manually
- Fetch reputation
- Run one automated game step
- Run automated game loop until:
  - target score is reached
  - game is over
  - no suitable ad is available
  - max step limit is reached
- Static OpenAPI documentation
- Dockerized application
- CORS enabled for local frontend development

---

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot |
| Build Tool | Maven |
| HTTP Client | Spring `RestClient` |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| API Documentation | Static `docs/openapi.yaml` |
| Containerization | Docker, Docker Compose |

---

## Project Structure

```text
src/main/java/com/mugloar/dragontrainer/
  config/
    MugloarApiProperties.java
    RestClientConfig.java
    WebConfig.java

  controller/
    GameController.java
    GlobalExceptionHandler.java

  dto/
    Ad.java
    BuyItemRequest.java
    BuyResult.java
    ErrorResponse.java
    GameOverResponse.java
    GameRunRequest.java
    GameRunResult.java
    GameState.java
    GameStepResult.java
    Reputation.java
    ShopItem.java
    SolveAdRequest.java
    SolveResult.java

  exception/
    GameStateException.java
    MugloarApiException.java
    MugloarGameOverException.java

  service/
    GameRunnerService.java
    MugloarApiClient.java

  service/state/
    GameStateStore.java
    InMemoryGameStateStore.java

  service/strategy/
    AdSelectionStrategy.java
    ItemPurchaseStrategy.java

docs/
  openapi.yaml

Dockerfile
docker-compose.yml
```

---

## Configuration

The Mugloar helper API base URL is configured in:

```text
src/main/resources/application.yml
```

Default configuration:

```yaml
mugloar:
  api:
    base-url: https://dragonsofmugloar.com/api/v2
```

The backend runs on port:

```text
8080
```

---

## Running Locally

### 1. Run tests

```bash
./mvnw test
```

### 2. Start the application

```bash
./mvnw spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

---

## Running with Docker

### 1. Build Docker image

```bash
docker build -t mugloar-dragon-trainer .
```

### 2. Run Docker container

```bash
docker run --rm \
  --name mugloar-dragon-trainer \
  -p 8080:8080 \
  mugloar-dragon-trainer
```

The API will be available at:

```text
http://localhost:8080
```

---

## Running with Docker Compose

```bash
docker compose up --build
```

To stop:

```bash
docker compose down
```

---

## API Endpoints

### Game

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/game/start` | Start a new game |
| `GET` | `/api/game/state` | Get current backend game state |
| `POST` | `/api/game/step` | Run one automated game step |
| `POST` | `/api/game/run` | Run automated game loop |

### Messages / Ads

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/game/messages` | Fetch available ads/messages |
| `POST` | `/api/game/messages/solve` | Solve a selected ad/message |

### Shop

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/game/shop` | Fetch shop items |
| `POST` | `/api/game/shop/buy` | Buy a shop item |

### Reputation

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/game/reputation` | Fetch reputation |

---

## OpenAPI Documentation

Static OpenAPI documentation is available in:

```text
docs/openapi.yaml
```

This file documents:

- request bodies
- success responses
- error responses
- reusable schemas
- automation endpoints

---

## Example Manual Gameplay Flow

### 1. Start game

```bash
curl -s -X POST http://localhost:8080/api/game/start | jq
```

### 2. Check state

```bash
curl -s http://localhost:8080/api/game/state | jq
```

### 3. Fetch messages

```bash
curl -s http://localhost:8080/api/game/messages | jq
```

### 4. Solve an ad

Replace `ad123` with a real `adId` from the messages response.

```bash
curl -s -X POST http://localhost:8080/api/game/messages/solve \
  -H "Content-Type: application/json" \
  -d '{"adId":"ad123"}' | jq
```

### 5. Fetch shop

```bash
curl -s http://localhost:8080/api/game/shop | jq
```

### 6. Buy item

```bash
curl -s -X POST http://localhost:8080/api/game/shop/buy \
  -H "Content-Type: application/json" \
  -d '{"itemId":"hpot"}' | jq
```

---

## Example Automation Flow

### 1. Start game

```bash
curl -s -X POST http://localhost:8080/api/game/start | jq
```

### 2. Run one automated step

```bash
curl -s -X POST http://localhost:8080/api/game/step | jq
```

### 3. Run until target score

```bash
curl -s -X POST http://localhost:8080/api/game/run \
  -H "Content-Type: application/json" \
  -d '{"targetScore":1000,"maxSteps":100}' | jq
```

The automation stops when one of these statuses is reached:

```text
target_reached
game_over
no_suitable_ad
max_steps_reached
```

---

## Strategy Notes

The backend includes a conservative strategy layer.

### Ad Selection

The ad strategy considers:

- reward
- probability label
- remaining lives
- expiration
- encrypted status

Encrypted ads are skipped because the helper API does not document how they should be handled.

Known probability labels include:

```text
Sure thing
Piece of cake
Walk in the park
Quite likely
Hmmm....
Risky
Gamble
Rather detrimental
Suicide mission
```

Missing or unknown probability labels are treated as moderate risk.

### Item Purchase

The item strategy currently buys only:

```text
hpot - Healing potion
```

Most other item effects are undocumented, so they are ignored by the first strategy version.

The current tuned behavior buys healing potion when lives are low and the player can afford it.

---

## Error Response Format

Errors use a consistent response format:

```json
{
  "error": {
    "code": "NO_ACTIVE_GAME",
    "message": "No active game. Start a game first."
  }
}
```

Common error codes:

```text
NO_ACTIVE_GAME
MUGLOAR_API_ERROR
GAME_OVER
VALIDATION_ERROR
```

---

## Frontend Compatibility

CORS is enabled for local frontend development origins:

```text
http://localhost:3000
http://localhost:5173
```

This supports a separate frontend project, for example:

```text
React + Vite + TypeScript
```

---

## Testing

Run all tests:

```bash
./mvnw test
```

The test suite covers:

- DTO behavior
- helper API client behavior
- game state store
- strategy logic
- game runner logic
- controller endpoints
- validation errors
- CORS configuration

---

## Known Limitations

- Game state is stored in memory and is lost when the application restarts.
- The helper API does not document all item effects.
- The helper API does not fully document probability/encrypted behavior.
- Strategy may require further tuning because ads vary between games.
- This backend is designed for local/evaluation use, not production deployment.

---

## Future Improvements

Possible improvements:

- Persist game state in database or Redis
- Add strategy explanation endpoint
- Return ad recommendation scores to the frontend
- Add detailed automation logs
- Add production CORS configuration
- Add CI pipeline
- Add generated API docs viewer
