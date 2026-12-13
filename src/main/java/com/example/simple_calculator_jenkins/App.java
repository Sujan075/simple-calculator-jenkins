
package com.example.simple_calculator_jenkins;

public class App {

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }
 // Testing automatic Jenkins build through GitHub Webhook
    public static void main(String[] args) {

        App calc = new App();

        System.out.println("--- Simple Calculator Execution ---");

        System.out.println("Addition (5 + 3): " + calc.add(5, 3));

        System.out.println("Subtraction (5 - 3): " + calc.subtract(5, 3));
    }
}
