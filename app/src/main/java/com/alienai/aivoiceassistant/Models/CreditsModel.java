package com.alienai.aivoiceassistant.Models;

public class CreditsModel {
    String creditsNumber, creditsPrice, creditsCutPrice;

    public CreditsModel(String creditsNumber, String creditsPrice, String creditsCutPrice) {
        this.creditsNumber = creditsNumber;
        this.creditsPrice = creditsPrice;
        this.creditsCutPrice = creditsCutPrice;
    }

    public String getCreditsCutPrice() {
        return creditsCutPrice;
    }

    public void setCreditsCutPrice(String creditsCutPrice) {
        this.creditsCutPrice = creditsCutPrice;
    }

    public String getCreditsNumber() {
        return creditsNumber;
    }

    public void setCreditsNumber(String creditsNumber) {
        this.creditsNumber = creditsNumber;
    }

    public String getCreditsPrice() {
        return creditsPrice;
    }

    public void setCreditsPrice(String creditsPrice) {
        this.creditsPrice = creditsPrice;
    }
}
