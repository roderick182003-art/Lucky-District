import java.util.*;

public class LD2 {
    static Scanner in = new Scanner(System.in);
    static Random rnd = new Random();
    static String[] names = {"Street Kiosk", "Pawn Shop", "Arcade Hall", "Neon Lounge"};
    static int[] cost = {250, 600, 1200, 2500}, rent = {60, 150, 320, 700}, propLuck = {2, 4, 6, 10};
    static boolean[] owned = new boolean[4], bought = new boolean[2];
    static String[] items = {"Rabbit's Foot (+5% luck)", "Brass Coin (+10% luck)", "Second-Chance Token (1 reroll)"};
    static int[] itemCost = {200, 450, 150};
    static double cash = 500;
    static int turn = 1;
    static boolean token = false;

    public static void main(String[] args) {
        System.out.println("=== LUCKY DISTRICT ===");
        while (cash >= 0) {
            System.out.printf("%nTurn %d | Cash: $%.2f | Luck: +%d%%%s%n", turn, cash, luck(), token ? " | Token" : "");
            System.out.print("1) Properties  2) Shop  3) Gamble  4) End turn  5) Quit: ");
            switch (num()) {
                case 1 -> property();
                case 2 -> shop();
                case 3 -> gamble();
                case 4 -> endTurn();
                case 5 -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
        System.out.println("BANKRUPT! You survived " + turn + " turns.");
    }

    static int num() {
        try { return Integer.parseInt(in.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    static int luck() {
        int t = (bought[0] ? 5 : 0) + (bought[1] ? 10 : 0);
        for (int i = 0; i < 4; i++) if (owned[i]) t += propLuck[i];
        return t;
    }

    static void property() {
        for (int i = 0; i < 4; i++)
            System.out.println((i + 1) + ") " + names[i] + " - $" + cost[i] + ", rent $" + rent[i] + (owned[i] ? " [OWNED]" : ""));
        System.out.print("Buy/sell which (0 = back): ");
        int i = num() - 1;
        if (i < 0 || i > 3) return;
        if (owned[i]) { owned[i] = false; cash += cost[i] * 0.6; System.out.println("Sold."); }
        else if (cash >= cost[i]) { owned[i] = true; cash -= cost[i]; System.out.println("Bought!"); }
        else System.out.println("Not enough cash.");
    }

    static void shop() {
        for (int i = 0; i < 3; i++)
            System.out.println((i + 1) + ") " + items[i] + " - $" + itemCost[i] + (i < 2 && bought[i] ? " [OWNED]" : ""));
        System.out.print("Buy which (0 = back): ");
        int i = num() - 1;
        if (i < 0 || i > 2) return;
        if (i < 2 && bought[i]) System.out.println("Already owned.");
        else if (i == 2 && token) System.out.println("You already have a token.");
        else if (cash < itemCost[i]) System.out.println("Not enough cash.");
        else { cash -= itemCost[i]; if (i < 2) bought[i] = true; else token = true; System.out.println("Bought!"); }
    }

    static void gamble() {
        System.out.print("1) Dice  2) Card draw  0) Back: ");
        int game = num();
        if (game != 1 && game != 2) return;
        System.out.print("BET: $");
        int bet = num();
        if (bet <= 0 || bet > cash) { System.out.println("Invalid BET."); return; }
        int pick = 0;
        if (game == 1) {
            System.out.print("1) Under 7 (2x)  2) Over 7 (2x)  3) Exact 7 (4.5x): ");
            pick = num();
            if (pick < 1 || pick > 3) return;
        }
        boolean won = play(game, pick);
        if (!won && token) { System.out.println("Second-Chance Token used! Rerolling..."); token = false; won = play(game, pick); }
        double mult = game == 2 ? 1.9 : pick == 3 ? 4.5 : 2;
        if (won) { cash += bet * (mult - 1); System.out.println("You win!"); }
        else { cash -= bet; System.out.println("You lose."); }
    }

    static boolean play(int game, int pick) {
        boolean win;
        if (game == 1) {
            int sum = rnd.nextInt(6) + rnd.nextInt(6) + 2;
            System.out.println("Dice total: " + sum);
            win = pick == 1 && sum < 7 || pick == 2 && sum > 7 || pick == 3 && sum == 7;
        } else {
            int you = rnd.nextInt(13) + 2, dealer = rnd.nextInt(13) + 2;
            System.out.println("You: " + you + " | Dealer: " + dealer);
            win = you > dealer;
        }
        if (!win && rnd.nextInt(100) < luck()) { System.out.println("Luck kicked in!"); return true; }
        return win;
    }

    static void endTurn() {
        int income = 0;
        for (int i = 0; i < 4; i++) if (owned[i]) income += rent[i];
        int tax = 20 + turn / 5 * 15;
        cash += income - tax;
        System.out.println("Rent +$" + income + " | Tax -$" + tax);
        turn++;
    }
}