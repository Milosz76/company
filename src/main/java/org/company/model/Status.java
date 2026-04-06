package org.company.model;

/**
 * Enumeration representing the payment status of a {@link Payable}.
 *
 * <ul>
 *   <li>{@code PENDING}   – invoice received but not yet paid</li>
 *   <li>{@code PAID}      – invoice has been settled</li>
 *   <li>{@code OVERDUE}   – payment deadline has passed without settlement</li>
 *   <li>{@code CANCELLED} – invoice was voided or withdrawn</li>
 * </ul>
 */
public enum Status {
    /** Invoice received and awaiting payment. */
    PENDING,
    /** Invoice has been fully paid. */
    PAID,
    /** Payment deadline exceeded without settlement. */
    OVERDUE,
    /** Invoice was cancelled or withdrawn. */
    CANCELLED
}
