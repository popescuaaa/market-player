package parsers;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import hft.Transaction;

public class CSVParser {
    private String path;
    public List<Transaction> transactions = new ArrayList<>();

    public CSVParser(String path) {
        this.path = path;
    }

    private List<String> getLines() throws IOException {
        return Files.readAllLines(Path.of(path));
    }

    public void parse() throws IOException {
        try {
            List<String> lines = this.getLines();
            for (String line : lines.subList(1, lines.size())) {
                List<String> ohlcv = List.of(line.split(","));
                String date = ohlcv.get(0);
                String openTimeNs = ohlcv.get(1);

                float open = Float.parseFloat(ohlcv.get(2).replace("\"", ""));
                float high = Float.parseFloat(ohlcv.get(3).replace("\"", ""));
                float low = Float.parseFloat(ohlcv.get(4).replace("\"", ""));
                float close = Float.parseFloat(ohlcv.get(5).replace("\"", ""));

                float volumeXML = Float.parseFloat(ohlcv.get(6).replace("\"", ""));
                float volumeEUR = Float.parseFloat(ohlcv.get(7).replace("\"", ""));

                this.transactions.add(new Transaction(date, openTimeNs, open, high, low, close, volumeXML, volumeEUR));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

}
