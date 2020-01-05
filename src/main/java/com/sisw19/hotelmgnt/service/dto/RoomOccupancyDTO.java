package com.sisw19.hotelmgnt.service.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * A DTO for the {@link com.sisw19.hotelmgnt.domain.RoomOccupancy} entity.
 */
public class RoomOccupancyDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    @Max(value = 3)
    private Integer numberAdults;

    @NotNull
    @Min(value = 0)
    @Max(value = 2)
    private Integer numberChildren;

    @NotNull
    private Long bookingId;

    @NotNull
    private Long roomId;

    // jhipster-needle-entity-add-field - JHipster will add fields here, do not remove
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumberAdults() {
        return numberAdults;
    }

    public RoomOccupancyDTO numberAdults(Integer numberAdults) {
        this.numberAdults = numberAdults;
        return this;
    }

    public void setNumberAdults(Integer numberAdults) {
        this.numberAdults = numberAdults;
    }

    public Integer getNumberChildren() {
        return numberChildren;
    }

    public RoomOccupancyDTO numberChildren(Integer numberChildren) {
        this.numberChildren = numberChildren;
        return this;
    }

    public void setNumberChildren(Integer numberChildren) {
        this.numberChildren = numberChildren;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public RoomOccupancyDTO bookingId(Long bookingId) {
        this.bookingId = bookingId;
        return this;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public RoomOccupancyDTO roomId(Long roomId) {
        this.roomId = roomId;
        return this;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }
    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here, do not remove

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RoomOccupancyDTO)) {
            return false;
        }
        return id != null && id.equals(((RoomOccupancyDTO) o).id);
    }

    @Override
    public int hashCode() {
        return 31;
    }

    @Override
    public String toString() {
        return "RoomOccupancy{" +
            "id=" + getId() +
            ", numberAdults=" + getNumberAdults() +
            ", numberChildren=" + getNumberChildren() +
            ", bookingId=" + getBookingId() +
            ", roomId=" + getRoomId() +
            "}";
    }
}
