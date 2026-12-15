package simulation;

import java.util.HashMap;
import java.util.Map;
import model.Exchange;
import model.Portfolio;

public class SimulationEngine {

    private Portfolio portofolio;
    // private SimulationConfig config;
    private final String[] SUPPORTED_EXCHANGES = { "binance", "okx" };
    private Double XML2EUR = 0.79;

    public SimulationEngine(Portfolio portofolio) {
        // this.config = config;
        this.portofolio = portofolio;
        for (String exchange : this.SUPPORTED_EXCHANGES) {
            Map<String, Double> c = new HashMap<>() {};
            c.put("EUR", this.portofolio.getInitialAmount() / 2.0);
            c.put(
                "XML",
                this.portofolio.getInitialAmount() / (2.0 * this.XML2EUR)
            );
            Exchange e = new Exchange(exchange, c, 0.001, 0.001, 0.001);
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
        }
        return status;
    }
}
