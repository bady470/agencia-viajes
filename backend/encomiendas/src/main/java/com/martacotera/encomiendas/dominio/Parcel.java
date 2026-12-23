package com.martacotera.encomiendas.dominio;

import java.time.Instant;
import java.util.UUID;

/** Una encomienda con su guia. */
public final class Parcel {

    private final UUID id;
    private final String trackingCode;
    private final Instant registeredAt;
    private ParcelDetails details;
    private ParcelStatus status;
    private Instant paidAt;
    private String paidTo;
    private Instant deliveredAt;

    public Parcel(UUID id, String trackingCode, Instant registeredAt, ParcelDetails details, ParcelStatus status,
                  Instant paidAt, String paidTo, Instant deliveredAt) {
        this.id = id;
        this.trackingCode = trackingCode;
        this.registeredAt = registeredAt;
        this.details = details;
        this.status = status;
        this.paidAt = paidAt;
        this.paidTo = paidTo;
        this.deliveredAt = deliveredAt;
    }

    /** @param number consecutivo de la guia: 7 queda como MC-0007 */
    public static Parcel register(long number, ParcelDetails details, boolean paid, String user, Instant now) {
        return new Parcel(UUID.randomUUID(), "MC-%04d".formatted(number), now, details, ParcelStatus.RECEIVED,
            paid ? now : null, paid ? user : null, null);
    }

    /** Lo ya pagado no cambia de valor: habria que corregir primero el pago. */
    public void changeDetails(ParcelDetails newDetails) {
        if (isPaid() && newDetails.price() != details.price()) {
            throw new ParcelConflictException("Ya está pagada. Quita el pago antes de cambiar el valor.");
        }
        this.details = newDetails;
    }

    public void changeStatus(ParcelStatus next, Instant now) {
        if (next == null) {
            throw new InvalidParcelException("Indica el nuevo estado de la encomienda.");
        }
        if (next == status) {
            return;
        }
        if (!status.canChangeTo(next)) {
            throw new ParcelConflictException("La encomienda debe pasar primero por el camión.");
        }
        this.status = next;
        this.deliveredAt = next == ParcelStatus.DELIVERED ? now : null;
    }

    /** @param user quien recibe la plata o quita el pago */
    public void changePaid(boolean paid, String user, Instant now) {
        if (paid != isPaid()) {
            this.paidAt = paid ? now : null;
            this.paidTo = paid ? user : null;
        }
    }

    public boolean isPaid() {
        return paidAt != null;
    }

    public UUID id() {
        return id;
    }

    public String trackingCode() {
        return trackingCode;
    }

    public Instant registeredAt() {
        return registeredAt;
    }

    public ParcelDetails details() {
        return details;
    }

    public ParcelStatus status() {
        return status;
    }

    public Instant paidAt() {
        return paidAt;
    }

    public String paidTo() {
        return paidTo;
    }

    public Instant deliveredAt() {
        return deliveredAt;
    }
}
