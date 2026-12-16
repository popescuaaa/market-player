package simulation;

import model.Tuple;

public record SimulationConfig(
        Double initialAmount,
        Double maximumTransactionAmount, // safety concerns
        Double transferDelay, // to make the system more realistic
        Double slippage, // during the execution delay, the prices may change and the final difference is
                         // called slippage
        Double minimumEstimatedProfit,
        Double transferFee,
        Double depositFee,
        Double withdrawalFee,
        Tuple<String, String> exchangePair) {
}
