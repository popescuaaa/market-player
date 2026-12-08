package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Portofolio {

    private double initialAmount;
    private double accumulator = 0.0;
    private double XML2EUR;
    private List<Exchange> exchanges = new ArrayList<>();
    private final String[] SUPPORTED_EXCHANGES = { "binance", "okx" };

    public Portofolio(double initialAmount, double XML2EUR) {
        this.initialAmount = initialAmount;
        this.XML2EUR = XML2EUR;
        for (String exchange : this.SUPPORTED_EXCHANGES) {
            Map<String, Double> c = new HashMap<>() {};
            c.put("EUR", this.initialAmount / 2.0);
            c.put("XML", this.initialAmount / (2.0 * this.XML2EUR));
            Exchange e = new Exchange(exchange, c, 0.001, 0.001, 0.001);
            this.exchanges.add(e);
        }
    }

    public boolean deposit(double amount) {
        for (Exchange e : this.exchanges) {
            double eAmount = amount / 2.0 - e.depositFee();
            e.capital().put("EUR", e.capital().get("EUR") + eAmount / 2.0);
            e.capital().put(
                "XML",
                e.capital().get("XML") + eAmount / (2.0 * this.XML2EUR)
            );
        }
        return true;
    }

    public boolean withdraw() {
        for (Exchange e : this.exchanges) {
            this.accumulator +=
                e.capital().get("XML") * this.XML2EUR - e.withdrawalFee();
        }
        return true;
    }

    public boolean executeTransaction(
        String direction,
        double volume,
        String exchangeID
    ) {
        switch (direction) {
            case "BUY":
                for (Exchange e : this.exchanges) {
                    if (e.name() == exchangeID) {
                        if (volume * this.XML2EUR > e.capital().get("EUR")) {
                            return false;
                        } else {
                            e.capital().put(
                                "EUR",
                                e.capital().get("EUR") -
                                    volume * this.XML2EUR -
                                    e.transactionFee()
                            );
                            e.capital().put("XML", volume * this.XML2EUR);
                        }
                    }
                }
                break;
            case "SELL":
                for (Exchange e : this.exchanges) {
                    if (e.name() == exchangeID) {
                        if (volume > e.capital().get("XML")) {
                            return false;
                        } else {
                            e.capital().put(
                                "XML",
                                e.capital().get("XML") -
                                    volume -
                                    e.transactionFee()
                            );
                            e.capital().put("EUR", volume * this.XML2EUR);
                        }
                    }
                }
                break;
            default:
                break;
        }
        return true;
    }

    public double getAccumulator() {
        return accumulator;
    }
}
