package com.sisw19.hotelmgnt.service.mapper;

import com.sisw19.hotelmgnt.domain.*;
import com.sisw19.hotelmgnt.service.dto.BookingDTO;

import org.mapstruct.*;

/**
 * Mapper for the entity {@link Booking} and its DTO {@link BookingDTO}.
 */
@Mapper(componentModel = "spring", uses = {CustomerMapper.class})
public interface BookingMapper extends EntityMapper<BookingDTO, Booking> {

    //TODO maybe not necessary
//    @Mapping(source = "customer.id", target = "customerId")
//    BookingDTO toDto(Booking booking);

    @Mapping(target = "invoices", ignore = true)
    @Mapping(target = "removeInvoices", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "removeRooms", ignore = true)
    Booking toEntity(BookingDTO bookingDTO);

    default Booking fromId(Long id) {
        if (id == null) {
            return null;
        }
        Booking booking = new Booking();
        booking.setId(id);
        return booking;
    }
}
