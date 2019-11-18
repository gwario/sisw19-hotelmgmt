package com.sisw19.hotelmgnt.service;

import com.sisw19.hotelmgnt.domain.Booking;
import com.sisw19.hotelmgnt.domain.Customer;
import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.domain.enumeration.State;
import com.sisw19.hotelmgnt.repository.BookingRepository;
import com.sisw19.hotelmgnt.repository.CustomerRepository;
import com.sisw19.hotelmgnt.repository.RoomRepository;
import com.sisw19.hotelmgnt.service.dto.BookingDTO;
import com.sisw19.hotelmgnt.service.dto.CustomerDTO;
import com.sisw19.hotelmgnt.service.dto.RoomDTO;
import com.sisw19.hotelmgnt.service.mapper.BookingMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import org.springframework.validation.annotation.Validated;

/**
 * Service Implementation for managing {@link Booking}.
 */
@Service
@Transactional
@Validated
public class BookingService {

    private final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final RoomRepository roomRepository;

    private final BookingMapper bookingMapper;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          RoomRepository roomRepository,
                          BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.roomRepository = roomRepository;
        this.bookingMapper = bookingMapper;
    }

    /**
     * Save a booking.
     *
     * @param dto the entity to save.
     * @return the persisted entity.
     */
    public BookingDTO save(@Valid BookingDTO dto) {
        log.debug("Request to save Booking : {}", dto);
        Booking booking = bookingMapper.toEntity(dto);

        fetchRelations(booking, dto);
        validate(booking, dto);

        // TODO check room to be free during period

        // TODO calculate price automatically??
        if (booking.getPrice() == null) {
            booking.setPrice(BigDecimal.valueOf(42));
        }

        booking = bookingRepository.save(booking);
        return bookingMapper.toDto(booking);
    }

    private void fetchRelations(Booking booking, BookingDTO bookingDTO) {
        List<Customer> customers = customerRepository.findAllById(bookingDTO.getCustomers().stream().map(CustomerDTO::getId).collect(Collectors.toList()));
        List<Room> rooms = roomRepository.findAllById(bookingDTO.getRooms().stream().map(RoomDTO::getId).collect(Collectors.toList()));

        booking.setCustomers(customers);
        booking.setRooms(rooms);
    }

    private void validate(Booking booking, BookingDTO bookingDTO) {
        if (bookingDTO.getCustomers().size() != booking.getCustomers().size()) {
            throw new NoSuchElementException("Invalid Customer");
        }
        if (bookingDTO.getRooms().size() != booking.getRooms().size()) {
            throw new NoSuchElementException("Invalid Room");
        }

        // TODO validate at least one adult
        // TODO validate not exceeding room's max guest number
        // TODO validate endDate after startDate
    }



    /**
     * Get all the bookings.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Bookings");
        return bookingRepository.findAll(pageable)
            .map(bookingMapper::toDto);
    }


    /**
     * Get one booking by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BookingDTO> findOne(Long id) {
        log.debug("Request to get Booking : {}", id);
        return bookingRepository.findById(id)
            .map(bookingMapper::toDto);
    }

    /**
     * Cancel the booking by id.
     *
     * @param id the id of the entity.
     */
    public void cancel(Long id) {
        log.debug("Request to cancel Booking : {}", id);
        Booking booking = bookingRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Booking " + id));

        // TODO check cancellation notice period respected

        booking.setBookingState(State.CANCELLED);
        bookingRepository.save(booking);
    }
}
