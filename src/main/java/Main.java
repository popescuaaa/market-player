import java.io.IOException;
import model.Portfolio;
import parsers.CSVParser;
import simulation.SimulationEngine;

public class Main {

    public static void main(String[] args) {
        CSVParser binance = new CSVParser(
            "data/binance_xlm_eur_may_aug_2026.csv"
        );
        CSVParser okx = new CSVParser("input/csv/okx_xlm_eur_may_aug_2026.csv");

        try {
            binance.parse();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        System.out.println(binance.transactions.get(0).open());

        Portfolio p = new Portfolio(1000.00, 0.79);
        System.out.println(p.getAccumulator());
        SimulationEngine engine = new SimulationEngine(p);
        System.out.println(engine);
    }
}
