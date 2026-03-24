package com.chartermeggett.charterdemo;

public record Customer(String customerId, String customerName, CustomerTransaction[] transactions) {}
