package model;

import java.util.Map;

public record Exchange(
    String name,
    Map<String, Double> capital,
    double transactionFee,
    double depositFee,
    double withdrawalFee
) {}
