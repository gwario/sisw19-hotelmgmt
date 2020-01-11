package com.sisw19.hotelmgnt.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.*;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import com.sisw19.hotelmgnt.domain.enumeration.State;

/**
 * A Invoice.
 */
@Entity
@Table(name = "invoice")
public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    private Long id;

    @NotNull
    @Column(name = "invoice_date", nullable = false)
    private ZonedDateTime invoiceDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "invoice_state", nullable = false)
    private State invoiceState;

    @ElementCollection
    private List<InvoicePrice> prices = new ArrayList<>();

    @ManyToOne
    private Hotel hotel;

    @NotNull
    @ManyToOne
    @JsonIgnoreProperties("invoices")
    private Booking booking;

    // jhipster-needle-entity-add-field - JHipster will add fields here, do not remove
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ZonedDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public Invoice invoiceDate(ZonedDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
        return this;
    }

    public void setInvoiceDate(ZonedDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public State getInvoiceState() {
        return invoiceState;
    }

    public Invoice invoiceState(State invoiceState) {
        this.invoiceState = invoiceState;
        return this;
    }

    public void setInvoiceState(State invoiceState) {
        this.invoiceState = invoiceState;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public Invoice hotel(Hotel hotel) {
        this.hotel = hotel;
        return this;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }
    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here, do not remove

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Invoice)) {
            return false;
        }
        return id != null && id.equals(((Invoice) o).id);
    }

    @Override
    public int hashCode() {
        return 31;
    }

    @Override
    public String toString() {
        return "Invoice{" +
            "id=" + getId() +
            ", invoiceDate='" + getInvoiceDate() + "'" +
            ", invoiceState='" + getInvoiceState() + "'" +
            "}";
    }

    public static Invoice createInvoice() {
        Invoice invoice = new Invoice();
        invoice.invoiceDate = ZonedDateTime.now();
        invoice.invoiceState = State.ACTIVE;
        return invoice;
    }

    public List<InvoicePrice> getPrices() {
        return prices;
    }

    public void setPrices(List<InvoicePrice> prices) {
        this.prices = prices;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }
}
