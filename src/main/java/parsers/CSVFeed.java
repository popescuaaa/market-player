package parsers;

import java.io.IOException;
import java.util.ArrayList;

import model.Candle;
import model.Tuple;

public class CSVFeed {
    private CSVParser firstExchangeParser;
    private CSVParser secondExchangeParser;
    private Integer currentIndex = -1;

    public CSVFeed(String firstFileName, String secondFileName) {
        this.firstExchangeParser = new CSVParser(firstFileName);
        this.secondExchangeParser = new CSVParser(secondFileName);
        try {
            this.firstExchangeParser.parse();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        try {
            this.secondExchangeParser.parse();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }

    public Tuple<Candle, Candle> getData() {
        this.currentIndex += 1;
        return new Tuple<Candle, Candle>(this.firstExchangeParser.candles.get(currentIndex),
                this.secondExchangeParser.candles.get(currentIndex));
    }

}
