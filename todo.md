## Assignment: Build an exchange simulation

**Goal:** Read XLM/EUR candles from Binance and OKX. Simulate buying XLM on one exchange, transferring it, and selling it on the other. Print the final profit or loss.

Use your Maven structure: put the Java packages under `src/main/java/`.

### 1. Create the data model

**`Candle`**

Store the interval start time, open, high, low, close, and volume. Use a Java `record`.

**`Portfolio`**

Track the EUR and XLM balance at each exchange. Add methods to update and read the balances. Reject an action if the balance is insufficient.

**`Transfer`**

Store the source, destination, XLM amount, and arrival time. The XLM is in transit until the arrival time.

**Check:** Create a portfolio with €1,000. Transfer no money yet. The total must remain €1,000.

### 2. Read the CSV files

Implement `CSVParser` to:

- Read the header and convert each data row to a `Candle`.
- Report the file and row number if a row is invalid.
- Return candles in timestamp order. Check that the timestamps and intervals match your assumptions.

Use a CSV library if fields can contain quoted commas. Do not remove all quotation marks manually.

**Check:** Print the first candle from each file. Compare the values with the CSV rows.

### 3. Add simulation settings

Implement `SimulationConfig` with:

- Starting EUR at each exchange.
- Trade size in EUR.
- Buy and sell fees.
- Transfer fee in XLM and transfer delay.
- Slippage and minimum estimated profit.

Use `BigDecimal` for prices, amounts, and fees. Define a rounding rule for each calculation.

### 4. Implement the trading rule

Define a `Strategy` interface. Give it the available candles, balances, and configuration. It returns either a trade recommendation or no trade.

Implement `SpreadStrategy`:

1. Compare both directions: Binance → OKX and OKX → Binance.
2. Estimate the buy cost and the sell proceeds at the **current** prices.
3. Include fees and slippage.
4. Recommend a trade only if estimated profit is above the configured minimum.

The future sell price is unknown when the strategy makes its decision. The actual result can be a loss.

### 5. Implement the simulation engine

Implement `SimulationEngine` to:

1. Match the candle files by timestamp. Skip intervals that are missing from either file.
2. Process each completed interval in time order. Use its close price only after the interval ends.
3. Process transfers that have arrived.
4. Ask the strategy for a recommendation.
5. For an accepted trade, subtract the EUR cost and buy fee. Create a transfer after subtracting the XLM transfer fee.
6. At arrival, sell the XLM at the first available destination price at or after arrival. Apply slippage and the sell fee.
7. Continue until the data ends.

For the first version, allow **one transfer at a time**. This makes the balance checks easier.

**Check:** With zero fees, zero delay, and equal prices, the simulation must not create profit.

### 6. Produce the report

Implement `Report` to print:

- Starting and final EUR balances.
- Final XLM balances, including XLM still in transit.
- Number of completed trades and total fees.
- Final profit or loss.

Choose and state one final valuation price for all remaining XLM:

```text
profit = final EUR + (remaining XLM × valuation price) − starting EUR
```

**Check:** Use a small test file where you can calculate one trade by hand. Compare every balance and fee with the report.

### 7. Connect and test

In `Main`, create the configuration, parsers, portfolio, strategy, and engine. Run the engine and print the report.

Add tests for:

- Missing or invalid CSV rows.
- Insufficient EUR.
- Transfer arrival and a transfer still in transit at the end.
- Fees, slippage, and a price change during transfer.
- Missing timestamps and equal prices.

### 8. Reduce heap use

Start with lists of candles. Measure memory use before changing the design.

For large files, read one row at a time with `Files.newBufferedReader()`. If both files are sorted, keep only the current candle from each file and advance the earlier timestamp. This avoids keeping both complete files in heap memory. [Java file-reading documentation](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html)

Keep report totals as running values. If you need every trade in the report, write trades to a file as they happen instead of keeping all of them in a list.

For a memory test, you can limit the heap:

```sh
MAVEN_OPTS="-Xmx256m" mvn -q exec:java
```

`-Xmx` sets a maximum; choose a value that fits your server and data. [Java heap option](https://docs.oracle.com/en/java/javase/25/docs/specs/man/java.html)

**Completion criterion:** The program produces a repeatable report, passes the checks above, and gives the same result before and after the memory change.
