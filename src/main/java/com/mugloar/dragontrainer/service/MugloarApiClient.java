package com.mugloar.dragontrainer.service;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameOverResponse;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.Reputation;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.exception.MugloarApiException;
import com.mugloar.dragontrainer.exception.MugloarGameOverException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Service
public class MugloarApiClient {
    private final RestClient restClient;

    public MugloarApiClient(RestClient mugloarRestClient) {
        this.restClient = mugloarRestClient;
    }

    public GameState startGame() {
        return execute("start game", () -> restClient
                .post()
                .uri("/game/start")
                .retrieve()
                .body(GameState.class));
    }

    public List<Ad> getMessages(String gameId) {
        return execute("get messages", () ->restClient
                .get()
                .uri("/{gameId}/messages", gameId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Ad>>() {
                }));
    }

    public SolveResult solveMessage(String gameId, String adId) {
        return execute("solve message", () -> restClient
                .post()
                .uri("/{gameId}/solve/{adId}", gameId, adId)
                .retrieve()
                .body(SolveResult.class));
    }

    public List<ShopItem> getShopItems(String gameId) {
        return execute("get shop items", () -> restClient
                .get()
                .uri("/{gameId}/shop", gameId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                }));
    }

    public BuyResult buyItem(String gameId, String itemId) {
        return execute("buy item", () -> restClient
                .post()
                .uri("/{gameId}/shop/buy/{itemId}", gameId, itemId)
                .retrieve()
                .body(BuyResult.class));
    }

    public Reputation getReputation(String gameId) {
        return execute("get reputation", () -> restClient
                .get()
                .uri("/{gameId}/investigate/reputation", gameId)
                .retrieve()
                .body(Reputation.class));
    }

    private <T> T execute(String action, MugloarApiCall<T> call) {
        try {
            T result = call.execute();

            if (result == null) {
                throw new MugloarApiException(
                        "Mugloar API returned an empty response while trying to " + action + "."
                );
            }

            return result;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.GONE) {
                GameOverResponse gameOverResponse = parseGameOverResponse(exception);

                String status = gameOverResponse != null && gameOverResponse.status() != null
                        ? gameOverResponse.status()
                        : "Game Over";

                throw new MugloarGameOverException(status, exception);
            }

            throw new MugloarApiException(
                    "Mugloar API error while trying to " + action
                    + ". HTTP status: " + exception.getStatusCode()
                    + ". Response body:" + safeBody(exception), exception
            );
        } catch (MugloarApiException | MugloarGameOverException exception) {
            throw exception;
        } catch (RestClientException | NullPointerException exception) {
            throw new MugloarApiException(
                    "Invalid Mugloar API response while trying to " + action + ".",
                    exception
            );
        } catch (Exception exception) {
            throw new MugloarApiException(
                    "Unexpected error while trying to " + action + ".",
                    exception
            );
        }
    }

    private GameOverResponse parseGameOverResponse(RestClientResponseException exception) {
        try {
            return exception.getResponseBodyAs(GameOverResponse.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String safeBody(RestClientResponseException exception) {
        String body = exception.getResponseBodyAsString();

        if (body == null || body.isBlank()) {
            return "";
        }

        return body.length() > 500 ? body.substring(0, 500) : body;
    }

    @FunctionalInterface
    private interface MugloarApiCall<T> {
        T execute();
    }
}
