package com.mugloar.dragontrainer.service;

import com.mugloar.dragontrainer.dto.Ad;
import com.mugloar.dragontrainer.dto.BuyResult;
import com.mugloar.dragontrainer.dto.GameState;
import com.mugloar.dragontrainer.dto.Reputation;
import com.mugloar.dragontrainer.dto.ShopItem;
import com.mugloar.dragontrainer.dto.SolveResult;
import com.mugloar.dragontrainer.exception.MugloarApiException;
import com.mugloar.dragontrainer.exception.MugloarGameOverException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.util.List;

public class MugloarApiClientTest {
    private MockRestServiceServer server;
    private MugloarApiClient client;

    @BeforeEach
    void setup() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://dragonsofmugloar.com/api/v2");

        server = MockRestServiceServer.bindTo(builder).build();
        client = new MugloarApiClient(builder.build());
    }

    @Test
    void startGame() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game/start"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                          "gameId": "game123",
                          "lives": 3,
                          "gold": 0,
                          "level": 0,
                          "score": 0,
                          "highScore": 0,
                          "turn": 0
                        }
                        """, MediaType.APPLICATION_JSON));

        GameState result = client.startGame();

        assertEquals("game123", result.gameId());
        assertEquals(3, result.lives());
        assertEquals(0, result.gold());
        assertEquals(0, result.level());
        assertEquals(0, result.score());
        assertEquals(0, result.highScore());
        assertEquals(0, result.turn());

        server.verify();
    }

    @Test
    void getMessages() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/messages"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        """
                                [
                                  {
                                    "adId": "ad123",
                                    "message": "Help someone recover stolen chickens",
                                    "reward": 50,
                                    "expiresIn": 4,
                                    "encrypted": null,
                                    "probability": "Walk in the park"
                                  },
                                  {
                                    "adId": "ad456",
                                    "message": "Convince a neighbour to return land",
                                    "reward": 120,
                                    "expiresIn": 2,
                                    "encrypted": null,
                                    "probability": "Gamble"
                                  }
                                ]
                                """, MediaType.APPLICATION_JSON));

        List<Ad> result = client.getMessages("game123");

        Ad first = result.get(0);
        assertEquals("ad123", first.adId());
        assertEquals("Help someone recover stolen chickens", first.message());
        assertEquals(50, first.reward());
        assertEquals(4, first.expiresIn());
        assertEquals("Walk in the park", first.probability());

        Ad second = result.get(1);
        assertEquals("ad456", second.adId());
        assertEquals("Convince a neighbour to return land", second.message());
        assertEquals(120, second.reward());
        assertEquals(2, second.expiresIn());
        assertEquals("Gamble", second.probability());

        server.verify();
    }

    @Test
    void solvesMessages() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/solve/ad123"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                    {
                      "success": true,
                      "lives": 3,
                      "gold": 178,
                      "score": 178,
                      "highScore": 178,
                      "turn": 9,
                      "message": "You successfully solved the mission!"
                    }
                    """, MediaType.APPLICATION_JSON));

        SolveResult result = client.solveMessage("game123", "ad123");

        assertEquals(true, result.success());
        assertEquals(3, result.lives());
        assertEquals(178, result.gold());
        assertEquals(178, result.score());
        assertEquals(178, result.highScore());
        assertEquals(9, result.turn());
        assertEquals("You successfully solved the mission!", result.message());

        server.verify();
    }

    @Test
    void throwsGameOverExceptionWhenSolvingAfterGameOver() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/solve/ad123"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.GONE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                            {
                              "status": "Game Over"
                            }
                            """));

        MugloarGameOverException exception = assertThrows(
                MugloarGameOverException.class,
                () -> client.solveMessage("game123", "ad123")
        );

        assertEquals("Game Over", exception.getMessage());

        server.verify();
    }

    @Test
    void getsShopItems() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/shop"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    [
                      {
                        "id": "hpot",
                        "name": "Healing potion",
                        "cost": 50
                      },
                      {
                        "id": "cs",
                        "name": "Claw Sharpening",
                        "cost": 100
                      }
                    ]
                    """, MediaType.APPLICATION_JSON));

        List<ShopItem> result = client.getShopItems("game123");

        assertEquals(2, result.size());
        ShopItem first = result.get(0);
        assertEquals("hpot", first.id());
        assertEquals("Healing potion", first.name());
        assertEquals(50, first.cost());

        ShopItem second = result.get(1);
        assertEquals("cs", second.id());
        assertEquals("Claw Sharpening", second.name());
        assertEquals(100, second.cost());

        server.verify();
    }

    @Test
    void buysItem() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/shop/buy/hpot"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                    {
                      "shoppingSuccess": true,
                      "gold": 128,
                      "lives": 4,
                      "level": 0,
                      "turn": 12
                    }
                    """, MediaType.APPLICATION_JSON));

        BuyResult result = client.buyItem("game123", "hpot");

        assertEquals(true, result.shoppingSuccess());
        assertEquals(128, result.gold());
        assertEquals(4, result.lives());
        assertEquals(0, result.level());
        assertEquals(12, result.turn());

        server.verify();
    }

    @Test
    void getsReputation() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/investigate/reputation"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    {
                      "people": 1,
                      "state": -2,
                      "underworld": 0
                    }
                    """, MediaType.APPLICATION_JSON));

        Reputation result = client.getReputation("game123");

        assertEquals(1, result.people());
        assertEquals(-2, result.state());
        assertEquals(0, result.underworld());

        server.verify();
    }

    @Test
    void throwsApiExceptionOnNotFound() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game123/messages"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withResourceNotFound());

        MugloarApiException exception = assertThrows(
                MugloarApiException.class,
                () -> client.getMessages("game123")
        );

        assertTrue(exception.getMessage().contains("Mugloar API error while trying to get messages"));
        assertTrue(exception.getMessage().contains("404"));

        server.verify();
    }

    @Test
    void throwsApiExceptionOnInvalidPayload() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game/start"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                    {
                      "gameId": "game123"
                    }
                    """, MediaType.APPLICATION_JSON));

        MugloarApiException exception = assertThrows(
                MugloarApiException.class,
                () -> client.startGame()
        );

        assertTrue(exception.getMessage().contains("Invalid Mugloar API response while trying to start game"));

        server.verify();
    }

    @Test
    void throwsApiExceptionOnInvalidJsonResponse() {
        server.expect(once(), requestTo("https://dragonsofmugloar.com/api/v2/game/start"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                    not-json
                    """, MediaType.APPLICATION_JSON));

        MugloarApiException exception = assertThrows(
                MugloarApiException.class,
                () -> client.startGame()
        );

        assertTrue(exception.getMessage().contains("Invalid Mugloar API response while trying to start game"));

        server.verify();
    }
}
