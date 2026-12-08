package simulation;
import model.Portofolio;

public class SimulationEngine {
    private Portofolio portofolio;
    private SimulationConfig config;

    for (String exchange : this.SUPPORTED_EXCHANGES) {
        Map<String, Double> c = new HashMap<>() {};
        c.put("EUR", this.initialAmount / 2.0);
        c.put("XML", this.initialAmount / (2.0 * this.XML2EUR));
        Exchange e = new Exchange(exchange, c, 0.001, 0.001, 0.001);
        this.exchanges.add(e);
    }
}
