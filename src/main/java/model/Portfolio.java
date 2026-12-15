package model;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Portfolio {

    private double initialAmount;
    private double accumulator = 0.0;
    private double XML2EUR;
    private List<Exchange> exchanges = new ArrayList<>();
    /**
     * Keep the trasactions history in the form of a ledger
     */
    private List<Transaction> ledger = new ArrayList<>();

    public Portfolio(double initialAmount, double XML2EUR) {
        this.initialAmount = initialAmount;
        this.XML2EUR = XML2EUR;
    }

    public boolean makeTransaction(
            String date,
            String destination, // i.e EUR
            String target, // i.e XML
            Double amount,
            Double volume,
            String exchangeID) {
        String uuid = UUID.randomUUID().toString().replace("-", "");
        this.ledger.add(
                new Transaction(
                        date,
                        destination,
                        target,
                        amount,
                        volume,
                        uuid,
                        exchangeID));
        return true;
    }

    public boolean deposit(double amount) {
        for (Exchange e : this.exchanges) {
            double eAmount = amount / 2.0 - e.depositFee();
            e.capital().put("EUR", e.capital().get("EUR") + eAmount / 2.0);
            e.capital().put(
                    "XML",
                    e.capital().get("XML") + eAmount / (2.0 * this.XML2EUR));
        }
        return true;
    }

    public boolean withdraw() {
        for (Exchange e : this.exchanges) {
            this.accumulator += e.capital().get("XML") * this.XML2EUR - e.withdrawalFee();
        }
        return true;
    }

    public boolean executeTransaction(
            String direction,
            double volume,
            String exchangeID,
            String date, // from Candle
            String time // from Candle
    ) {
        switch (direction) {
            case "BUY":
                for (Exchange e : this.exchanges) {
                    if (e.name().equals(exchangeID)) {
                        if (volume * this.XML2EUR > e.capital().get("EUR")) {
                            return false;
                        } else {
                            e.capital().put(
                                    "EUR",
                                    e.capital().get("EUR") -
                                            volume * this.XML2EUR -
                                            e.transactionFee());
                            e.capital().put("XML", volume * this.XML2EUR);
                            this.makeTransaction(
                                    new Date().toString(),
                                    "EUR",
                                    "XML",
                                    volume * this.XML2EUR,
                                    volume,
                                    e.name());
                        }
                    }
                }
                break;
            case "SELL":
                for (Exchange e : this.exchanges) {
                    if (e.name().equals(exchangeID)) {
                        if (volume > e.capital().get("XML")) {
                            return false;
                        } else {
                            e.capital().put(
                                    "XML",
                                    e.capital().get("XML") -
                                            volume -
                                            e.transactionFee());
                            e.capital().put("EUR", volume * this.XML2EUR);
                            this.makeTransaction(
                                    new Date().toString(),
                                    "XML",
                                    "EUR",
                                    volume * this.XML2EUR,
                                    volume,
                                    e.name());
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

    public double getInitialAmount() {
        return initialAmount;
    }

    public List<Exchange> getExchanges() {
        return exchanges;
    }

    public boolean addExchange(Exchange e) {
        return this.exchanges.add(e);
    }
}
