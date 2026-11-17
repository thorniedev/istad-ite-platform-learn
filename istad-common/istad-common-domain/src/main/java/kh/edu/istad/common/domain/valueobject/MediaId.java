package kh.edu.istad.common.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record MediaId(UUID value) {
    public MediaId {
        Objects.requireNonNull(value, "MediaId value must not be null");
    }
}