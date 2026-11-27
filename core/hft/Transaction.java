package hft;

public record Transaction(
    String date,
    String openTimeNs,
    float open,
    float high,
    float low,
    float close,
    float volumeXML,
    float volumeEUR
) {}
