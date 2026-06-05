package com.javapplication.Java.enums;

/**
 * Billing model: postpaid (monthly bill) or prepaid (deduct from balance).
 * Water is typically postpaid; electricity supports both during REG transition.
 */
public enum BillingMode {
    POSTPAID,
    PREPAID
}
