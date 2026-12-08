package simulation;

import java.math.BigDecimal;

public record SimulationConfig(
    BigDecimal initialAmount,
    BigDecimal maximumTransactionAmount, // safety concerns
    BigDecimal transferDelay, // to make the system more realistic
    BigDecimal slippage, // during the execution delay, the prices may change and the final difference is called slippage
    BigDecimal minimumEstimatedProfit
) {}
