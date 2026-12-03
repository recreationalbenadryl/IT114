import java.io.*;
import java.math.*;
import java.net.*;
import java.util.*;

public class bigintserver {

    public static void main(String[] args) {
        Scanner kb = new Scanner(System.in);
        int port = -1;
        while (port < 0) {
            System.out.print("Enter the port number to listen on: ");
            String line = kb.nextLine().trim();
            try {
                port = Integer.parseInt(line);
                if (port < 1 || port > 65535) {
                    System.out.println("Port must be between 1 and 65535.");
                    port = -1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number.");
            }
        }

        ServerSocket server;
        try {
            server = new ServerSocket(port);
        } catch (IOException e) {
            System.out.println("Could not listen on port " + port + ": " + e.getMessage());
            return;
        }

        System.out.println("Server listening on port " + port + ". Press CTRL-c to stop.");

        while (true) {
            try (Socket client = server.accept();
                 BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                 PrintWriter out = new PrintWriter(client.getOutputStream(), true)) {

                System.out.println("Connection from " + client.getInetAddress().getHostAddress());

                String operation = in.readLine();
                String num1 = in.readLine();
                String num2 = in.readLine();

                String result = process(operation, num1, num2);
                out.println(result);

                System.out.println("Operation: " + operation + " | " + num1 + " | " + num2 + " -> " + result);
                System.out.println("Disconnected.");
            } catch (IOException e) {
                System.out.println("Connection error: " + e.getMessage());
            }
        }
    }

    public static String process(String operation, String num1, String num2) {
        String op = (operation == null) ? "" : operation.trim().toLowerCase();
        if (!op.equals("divide") && !op.equals("swap-end-mult") && !op.equals("rev-add")) {
            return "Unknown operation";
        }

        String a = (num1 == null) ? "" : num1.trim();
        String b = (num2 == null) ? "" : num2.trim();
        boolean firstOk = isBigIntegerNumber(a);
        boolean secondOk = isBigIntegerNumber(b);

        if (!firstOk && !secondOk) {
            return "Both values: not numbers";
        }
        if (!firstOk) {
            return "First value: not a number";
        }
        if (!secondOk) {
            return "Second value: not a number";
        }

        switch (op) {
            case "divide":
                return divide(a, b);
            case "swap-end-mult":
                return swap_end_mult(a, b);
            default:
                return rev_add(a, b);
        }
    }

    public static boolean isBigIntegerNumber(String num) {
        if (num == null || num.isEmpty()) {
            return false;
        }
        int start = 0;
        if (num.charAt(0) == '-') {
            start = 1;
        }
        if (start == num.length()) {
            return false;
        }
        for (int i = start; i < num.length(); i++) {
            char c = num.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    public static String divide(String num1, String num2) {
        BigInteger a = new BigInteger(num1);
        BigInteger b = new BigInteger(num2);
        if (b.equals(BigInteger.ZERO)) {
            return "Divide by zero";
        }
        BigInteger[] qr = a.divideAndRemainder(b);
        if (qr[1].equals(BigInteger.ZERO)) {
            return qr[0].toString();
        }
        return qr[0] + ", " + qr[1];
    }

    public static String swap_end_mult(String num1, String num2) {
        BigInteger a = swapEnds(num1);
        BigInteger b = swapEnds(num2);
        return a.multiply(b).toString();
    }

    public static String rev_add(String num1, String num2) {
        BigInteger a = reverse(num1);
        BigInteger b = reverse(num2);
        return a.add(b).toString();
    }

    private static BigInteger swapEnds(String num) {
        BigInteger value = new BigInteger(num);
        boolean negative = value.signum() < 0;
        char[] digits = value.abs().toString().toCharArray();
        if (digits.length > 1) {
            char temp = digits[0];
            digits[0] = digits[digits.length - 1];
            digits[digits.length - 1] = temp;
        }
        BigInteger swapped = new BigInteger(new String(digits));
        return negative ? swapped.negate() : swapped;
    }

    private static BigInteger reverse(String num) {
        BigInteger value = new BigInteger(num);
        boolean negative = value.signum() < 0;
        String digits = value.abs().toString();

        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < digits.length(); i++) {
            stack.push(digits.charAt(i));
        }

        StringBuilder reversed = new StringBuilder();
        while (!stack.isEmpty()) {
            reversed.append(stack.pop());
        }

        BigInteger result = new BigInteger(reversed.toString());
        return negative ? result.negate() : result;
    }
}
