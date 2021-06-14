package es.gossan.gosbilling.abonado.cc.dto;

import java.util.Optional;

public enum AbonadoPRStatus {

    SUCCESS(0),

    IN_PROGRESS(1),

    FAIL(2);

    private final int status;

    private AbonadoPRStatus(int status) {
        this.status = status;
    }

    public int value() {
        return status;
    }

    public static Optional<AbonadoPRStatus> fromValue(int status) {
        for (AbonadoPRStatus item : AbonadoPRStatus.values()) {
            if (item.status == status)
                return Optional.of(item);
        }
        return Optional.empty();
    }
}
