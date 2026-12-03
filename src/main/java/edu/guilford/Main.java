package edu.guilford;

import java.util.Scanner;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--cli")) {
            ServiceCalculator calculator = new ServiceCalculator();
            calculator.run(new Scanner(System.in));
        } else {
            SwingUtilities.invokeLater(() -> new BarberShopGUI().setVisible(true));
        }
    }
}