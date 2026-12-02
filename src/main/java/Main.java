import java.io.IOException;
import model.Candle;
import parsers.CSVParser;


public class Main {
    public static void main(String[] args) {
        CSVParser binance = new CSVParser("data/binance_xlm_eur_may_aug_2026.csv");
        CSVParser okx = new CSVParser("data/okx_xlm_eur_may_aug_2026.csv");

        try {
            binance.parse();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        System.out.println(
            binance.transactions.get(0).open()
        );
    }
}
