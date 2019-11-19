package com.sisw19.hotelmgnt.service.dto;
import java.time.Period;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;
import com.sisw19.hotelmgnt.domain.enumeration.State;

/**
 * A DTO for the {@link com.sisw19.hotelmgnt.domain.Booking} entity.
 */
public class BookingDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double discountPercent;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal price;

    @NotNull
    private ZonedDateTime startDate;

    @NotNull
    private ZonedDateTime endDate;

    @NotNull
    private State bookingState;

    private Integer cancellationNoticeNights; // optional, default set by business logic


    @NotNull
    @Size(min = 1)
    private List<RoomDTO> rooms = new ArrayList<>();

    @NotNull
    @Size(min = 1)
    private List<CustomerDTO> customers = new ArrayList<>();


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(Double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public ZonedDateTime getStartDate() {
        return startDate;
    }

    public void setStartDate(ZonedDateTime startDate) {
        this.startDate = startDate;
    }

    public ZonedDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(ZonedDateTime endDate) {
        this.endDate = endDate;
    }

    public Integer getCancellationNoticeNights() {
        return cancellationNoticeNights;
    }

    public void setCancellationNoticeNights(Integer cancellationNoticeNights) {
        this.cancellationNoticeNights = cancellationNoticeNights;
    }

    public State getBookingState() {
        return bookingState;
    }

    public void setBookingState(State bookingState) {
        this.bookingState = bookingState;
    }

    public Integer getDurationNights() {
        if (this.startDate == null || this.endDate == null) return null;
        Period period = Period.between(this.startDate.toLocalDate(), this.endDate.toLocalDate());
        return period.getDays();
    }

    public List<RoomDTO> getRooms() {
        return rooms;
    }

    public void setRooms(List<RoomDTO> rooms) {
        this.rooms = rooms;
    }

    public List<CustomerDTO> getCustomers() {
        return customers;
    }

    public void setCustomers(List<CustomerDTO> customers) {
        this.customers = customers;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        BookingDTO bookingDTO = (BookingDTO) o;
        if (bookingDTO.getId() == null || getId() == null) {
            return false;
        }
        return Objects.equals(getId(), bookingDTO.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }

    @Override
    public String toString() {
        return "BookingDTO{" +
            "id=" + getId() +
            ", discountPercent=" + getDiscountPercent() +
            ", price=" + getPrice() +
            ", startDate='" + getStartDate() + "'" +
            ", endDate='" + getEndDate() + "'" +
            ", cancellationNoticeNights=" + getCancellationNoticeNights() +
            ", bookingState='" + getBookingState() + "'" +
            "}";
    }

}
