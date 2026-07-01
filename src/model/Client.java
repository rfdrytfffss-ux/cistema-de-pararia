package model;

import java.io.Serializable;

public class Client implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String cpf;
    private int loyaltyPoints;

    public Client(String name, String cpf) {
        this.name = name;
        this.cpf = cpf;
        this.loyaltyPoints = 0;
    }

    public String getName() { return name; }
    public String getCpf() { return cpf; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public void addPoints(int points) { this.loyaltyPoints += points; }
}
