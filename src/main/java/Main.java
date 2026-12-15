import model.Portfolio;
import parsers.CSVFeed;
import simulation.SimulationEngine;

public class Main {

    public static void main(String[] args) {
        CSVFeed csvFeed = new CSVFeed("input/csv/binance_xlm_eur_may_aug_2026.csv",
                "input/csv/okx_xlm_eur_may_aug_2026.csv");

        System.out.println(csvFeed.getData().y);

        Portfolio p = new Portfolio(1000.00, 0.79);
        System.out.println(p.getAccumulator());
        SimulationEngine engine = new SimulationEngine(p);
        System.out.println(engine);
    }
}
