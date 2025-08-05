package com.lavanya.automation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

public class DeckOfCardsBlackjack {

    public static void main(String[] args) {

    	Response response = null;
    	try {
    		response = RestAssured.get("https://deckofcardsapi.com/");
    	}
    	catch(Exception e) {
            System.out.println("Site is down");
            System.exit(0);
    	}
    	
        if (response !=null && response.getStatusCode() == 200) {
            System.out.println("Site is up");
        } 

        String newDeckUrl = "https://deckofcardsapi.com/api/deck/new/";
        Response newDeckResponse = RestAssured.get(newDeckUrl);
        JsonPath newDeckJson = newDeckResponse.jsonPath();
        String deckId = newDeckJson.getString("deck_id");
        System.out.println("Deck ID: " + deckId);

        RestAssured.get("https://deckofcardsapi.com/api/deck/" + deckId + "/shuffle/");

        String drawUrl = "https://deckofcardsapi.com/api/deck/" + deckId + "/draw/?count=6";
        Response drawResponse = RestAssured.get(drawUrl);
        JsonPath drawJson = drawResponse.jsonPath();

        List<Map<String, String>> cards = drawJson.getList("cards");
        List<String> player1 = new ArrayList<String>();
        List<String> player2 = new ArrayList<String>();

        for (int i = 0; i < 3; i++) {
            player1.add(cards.get(i).get("value"));
        }
        for (int i = 3; i < 6; i++) {
            player2.add(cards.get(i).get("value"));
        }

        System.out.println("Cards of the Player 1 are " + player1);
        System.out.println("Cards of the Player 2 are " + player2);

        boolean playerOneBlackJack = checkBlackJack(player1);
        boolean playerTwoBlackJack = checkBlackJack(player2);

        if (playerOneBlackJack && playerTwoBlackJack) {
            System.out.println("Both players have Blackjack");
        } else if (playerOneBlackJack) {
            System.out.println("Player 1 has Blackjack");
        } else if (playerTwoBlackJack) {
            System.out.println("Player 2 has Blackjack");
        } else {
            System.out.println("Neither of the players have Blackjack");
        }
    }

    private static boolean checkBlackJack(List<String> cards) {
        boolean hasAce = false;
        boolean hasTenPointCard = false;

        for (String card : cards) {
            if (card.equals("ACE")) {
            	hasAce = true;
            }
            if (card.equals("10") || card.equals("KING") || card.equals("QUEEN") || card.equals("JACK")) {
                hasTenPointCard = true;
            }
        }

        return hasAce && hasTenPointCard;
    }
}
