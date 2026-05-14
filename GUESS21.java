import java.util.*;

public class GUESS21 {

    static String[] RANKS = {"2","3","4","5","6","7","8","9","10","J","Q","K","A"}; //Defines the values of the cards
    static List<String> deck = new ArrayList<>(); //make the list of cards
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        
        System.out.println("=== BLACKJACK ===");
        System.out.println("How many chips do you want to begin with?");
        int chips = sc.nextInt(); //User chooses how many chips they want to begin with
        sc.nextLine();
        while (chips > 0) { //While loop makes sure they have enough chips to bet
            System.out.println("\nChips: " + chips);
            System.out.print("Bet: ");
            int bet;
            try { bet = Integer.parseInt(sc.nextLine().trim()); }
            catch (Exception e) { continue; }
            if (bet <= 0 || bet > chips){ //If they bet more than they have it's an exception
                System.out.println("Invalid bet."); continue; 
            } 

            buildDeck(); //Resests deck
            List<String> player = new ArrayList<>(); //List where players cards will be placed
            List<String> dealer = new ArrayList<>(); //Where dealers cards will be placed

            //Deal's the cards to the player and dealer
            player.add(deal()); dealer.add(deal());
            player.add(deal()); dealer.add(deal());

            System.out.println("Dealer shows: " + dealer.get(0));
            System.out.println("Your hand: " + player + " = " + score(player));

            // Players turn
            List<Integer> adjustments = new ArrayList<>(); // adjustments per hit
            while (scoreAdj(player, adjustments) < 21) { //As long as their cards are under 21 they can still have the option to hit or stand
                System.out.print("hit or stand? (h/s)"); //User presses h to hit and s to stand
                String in = sc.nextLine().trim().toLowerCase();
                if (in.equals("h")) {
                    String newCard = deal(); //Draws a random card from the deck
                    int cardVal = cardValue(newCard);
                    //The new part
                    System.out.print("  Guess higher or lower than 6? (h/l): ");
                    String guess = sc.nextLine().trim().toLowerCase();
                    boolean guessedHigher = guess.equals("h");
                    boolean isHigher = cardVal > 6;
                    boolean isLower  = cardVal < 6;
                    int adjustment = 0;
                    if (cardVal == 6) { //If card is 6 then there is no adjustment because 6 can't be higher or lower than 6
                        System.out.println("  Card is exactly 6 — no adjustment.");
                    } else if ((guessedHigher && isHigher) || (!guessedHigher && isLower)) {
                        adjustment = -3;
                        System.out.println("  Correct! -3 applied to card."); //If the guess was right it changes the value to the card to 3 less than the original.
                    } else {
                        adjustment = 3;
                        System.out.println("  Wrong! +3 applied to card."); //If the guess was wrong it changes the value to the card to 3 more than the original.
                    }
                    player.add(newCard); //Adds another card to the hand (Alex Was Here)
                    
                    adjustments.add(adjustment);
                    System.out.println("  Drew: " + newCard + " (value " + cardVal + (adjustment != 0 ? (adjustment > 0 ? " +" : " ") + adjustment : "") + ")");
                    System.out.println("Your hand: " + player + " = " + scoreAdj(player, adjustments));
                } else if (in.equals("s")) {
                    break; //If player chooses stand than it won't add anymore cards
                }
            }

            if (scoreAdj(player, adjustments) > 21) { //If you have over 21 you bust
                System.out.println("Bust! You lose " + bet + " chips.");
                chips -= bet;
            } else {
                // Dealer turn
                System.out.println("Dealer's hand: " + dealer + " = " + score(dealer));
                while (score(dealer) < 17) {
                    dealer.add(deal());
                    System.out.println("Dealer hits: " + dealer + " = " + score(dealer));
                }
                int p = scoreAdj(player, adjustments), d = score(dealer);
                if (d > 21 || p > d){  //If dealer has over 21, then the dealer busts and you win. And if you have a total higher value than the dealer than you also win.
                    System.out.println("You win " + bet + "!"); chips += bet; 

                }
                else if (p == d){ 
                    System.out.println("Push."); 

                }
                else { 
                    System.out.println("Dealer wins. You lose " + bet + "."); chips -= bet; 
                }
            }

            System.out.print("Play again? (y/n): ");
            if (!sc.nextLine().trim().equalsIgnoreCase("y")) break;
        }

        System.out.println("You can't play because you're broke!");
    }

    static void buildDeck() {
        deck.clear(); //Refreshes the deck
        for (String r : RANKS)
            for (int i = 0; i < 4; i++) //Puts 4 of every card in the deck
                deck.add(r);
        Collections.shuffle(deck); //Shuffles the deck
    }

    static String deal() { return deck.remove(deck.size() - 1); } //Removes the card that was delt from the deck

    static int cardValue(String card) {
        switch (card) {
            case "J": case "Q": case "K": return 10; //Converts Jacks, Queens, and Kings to 10
            case "A": return 11; //Converts Ace to 11
            default: return Integer.parseInt(card);
        }
    }

    //Calculates the players score after the +/-3 adjustments
    static int scoreAdj(List<String> hand, List<Integer> adjustments) {
        int total = 0, aces = 0;
        for (int i = 0; i < hand.size(); i++) {
            int val = cardValue(hand.get(i));
            int adj = (i >= 2 && (i - 2) < adjustments.size()) ? adjustments.get(i - 2) : 0; //If conditions aren't true there's no adjustment
            val = Math.max(1, val + adj); //Makes sure card can't be below 1
            if (hand.get(i).equals("A")) aces++;
            total += val;
        }
        //If they get over 21, the ace turns into 1 instead of 11
        while (total > 21 && aces-- > 0) total -= 10;
        return total;
    }

    static int score(List<String> hand) {
        int total = 0, aces = 0;
        for (String card : hand) {
            switch (card) {
                case "J": case "Q": case "K": total += 10; break;
                case "A": total += 11; aces++; break;
                default: total += Integer.parseInt(card); //ParseInt converts the Strings into an integer
            }
        }

        while (total > 21 && aces-- > 0) total -= 10;
        return total;
    }
}
