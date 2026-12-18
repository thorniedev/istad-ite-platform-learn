package kh.edu.istad.common.domain.valueobject;

import java.util.UUID;

public record PaymentId(UUID value) {
    public PaymentId {
        if (value == null) {
            throw new IllegalArgumentException("PaymentId can't be null.");
        }
    }
}
