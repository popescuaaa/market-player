package model;

public record Transaction(
    String date,
    String source, // i.e EUR
    String target, // i.e XML
    Double amount,
    Double volume,
    String uuid,
    String echangeID
) {}
