package simulation;

import java.util.HashMap;
import java.util.Map;
import model.Exchange;
import model.Portfolio;

public class SimulationEngine {

    private Portfolio portofolio;
    private SimulationConfig config;
    private Double XML2EUR = 0.79;

    public SimulationEngine(Portfolio portofolio, SimulationConfig config) {
        this.portofolio = portofolio;
        this.config = config;
        String[] supportedExchanges = { this.config.exchangePair().x, this.config.exchangePair().y };

        for (String exchange : supportedExchanges) {
            Map<String, Double> c = new HashMap<>() {
            };
            c.put("EUR", this.portofolio.getInitialAmount() / 2.0);
            c.put(
                    "XML",
                    this.portofolio.getInitialAmount() / (2.0 * this.XML2EUR));
            Exchange e = new Exchange(
                    exchange,
                    c,
                    this.config.transferFee(),
                    this.config.depositFee(),
                    this.config.withdrawalFee());
            this.portofolio.addExchange(e);
        }
    }

    @Override
    public String toString() {
        String status = "\t ~ Simulation engine ~\n\n";
        for (Exchange e : this.portofolio.getExchanges()) {
            status += "Exchange: " + e.name() + "\n";
            status += "EUR: " + e.capital().get("EUR").toString() + "\n";
            status += "XML: " + e.capital().get("XML").toString() + "\n";
            status += "-------------------------------- \n";
        }
        return status;
    }
}
