package com.deadline.app.domain;

import java.time.LocalDate;

/** Contrat convenu au Planning (guide 2.4). Propriétaire : Malek. */
public interface ExpirationCalculator {
    long daysLeft(LocalDate expiration, LocalDate today);
    ItemStatus statusOf(LocalDate expiration, LocalDate today);
}
