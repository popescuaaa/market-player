import model.Portfolio;
import model.Tuple;
import parsers.CSVFeed;
import simulation.SimulationConfig;
import simulation.SimulationEngine;

public class Main {

    public static void main(String[] args) {
        CSVFeed csvFeed = new CSVFeed("input/csv/binance_xlm_eur_may_aug_2026.csv",
                "input/csv/okx_xlm_eur_may_aug_2026.csv");

        SimulationConfig config = new SimulationConfig(
                1000.00,
                50.0,
                0.001,
                1.25,
                0.5,
                0.01,
                0.01,
                0.01,
                new Tuple<String, String>("binance", "okx"));

        Portfolio p = new Portfolio(1000.00, 0.79);
        System.out.println(p.getAccumulator());
        SimulationEngine engine = new SimulationEngine(p, config);
        System.out.println(engine);
    }
}
