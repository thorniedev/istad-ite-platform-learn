package kh.edu.istad.platform.order.persistence.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Table(name = "orders")
public class OrderEntity implements Persistable<UUID> {
    @Id
    private UUID id;

    private UUID businessId;
    private UUID customerId;

    @Column("failure_messages")
    private String failureMessage;

    private String orderStatus;
    private BigDecimal price;
    private UUID trackingId;
    private UUID orderAddressId;

    @Transient
    private boolean isNewRecord = true;

    @Override
    public boolean isNew() {
        return isNewRecord;
    }
}
