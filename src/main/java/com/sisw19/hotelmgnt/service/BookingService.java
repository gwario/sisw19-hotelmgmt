package com.sisw19.hotelmgnt.service;

import com.sisw19.hotelmgnt.domain.Booking;
import com.sisw19.hotelmgnt.domain.Customer;
import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.domain.RoomOccupancy;
import com.sisw19.hotelmgnt.domain.enumeration.State;
import com.sisw19.hotelmgnt.repository.BookingRepository;
import com.sisw19.hotelmgnt.repository.CustomerRepository;
import com.sisw19.hotelmgnt.repository.RoomOccupancyRepository;
import com.sisw19.hotelmgnt.repository.RoomRepository;
import com.sisw19.hotelmgnt.service.dto.BookingDTO;
import com.sisw19.hotelmgnt.service.dto.RoomOccupancyDTO;
import com.sisw19.hotelmgnt.service.mapper.BookingMapper;
import com.sisw19.hotelmgnt.web.rest.errors.ValidationException;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.stream.Collectors;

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
    private final RoomOccupancyRepository roomOccupancyRepository;

    private final BookingMapper bookingMapper;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          RoomRepository roomRepository,
                          RoomOccupancyRepository roomOccupancyRepository,
                          BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.roomRepository = roomRepository;
        this.roomOccupancyRepository = roomOccupancyRepository;
        this.bookingMapper = bookingMapper;
    }

    /**
     * Save a booking.
     *
     * @param bookingDTO the entity to save.
     * @return the persisted entity.
     */
    public BookingDTO save(BookingDTO bookingDTO) {
        log.debug("Request to save Booking : {}", bookingDTO);
        Booking booking = bookingMapper.toEntity(bookingDTO);


        fetchRelations(booking, bookingDTO);
        validate(booking, bookingDTO);

        // TODO calculate price automatically??

        booking = bookingRepository.save(booking);
        return bookingMapper.toDto(booking);
    }

    private void fetchRelations(Booking booking, BookingDTO bookingDTO) {
        Customer customer = customerRepository.findById(bookingDTO.getCustomer().getId())
            .orElseThrow(() -> new NoSuchElementException("Customer " + bookingDTO.getCustomer().getId()));
        List<Room> rooms = roomRepository.findAllById(bookingDTO.getRooms().stream().map(r -> r.getRoom().getId()).collect(Collectors.toList()));
        Map<Long, Room> roomMap = rooms.stream().collect(Collectors.toMap(Room::getId, room -> room));

        booking.setCustomer(customer);

        Set<RoomOccupancy> roomsToPersist;

        // delete any existing roomOccupancies that have been removed
        roomsToPersist= booking.getRooms().stream()
            .filter(r -> bookingDTO.getRooms().stream().noneMatch(dto -> r.getId().equals(dto.getId())))
            .collect(Collectors.toSet());

        // map new roomOccupancies
        bookingDTO.getRooms().stream()
            .filter(r -> r.getId() == null)
            .forEach(roomOccupancyDTO ->
                roomsToPersist.add(new RoomOccupancy()
                    .room(roomMap.get(roomOccupancyDTO.getRoom().getId()))
                    .booking(booking)
                    .numberAdults(roomOccupancyDTO.getNumberAdults())
                    .numberChildren(roomOccupancyDTO.getNumberChildren())));

        // update existing roomOccupancies
        bookingDTO.getRooms().stream()
            .filter(r -> r.getId() != null)
            .forEach(roomOccupancyDTO ->
                roomsToPersist.add(new RoomOccupancy()
                    .id(roomOccupancyDTO.getId())
                    .room(roomMap.get(roomOccupancyDTO.getRoom().getId()))
                    .booking(booking)
                    .numberAdults(roomOccupancyDTO.getNumberAdults())
                    .numberChildren(roomOccupancyDTO.getNumberChildren())));

        booking.getRooms().clear();
        booking.addRooms(roomsToPersist);
    }

    private void validate(Booking booking, BookingDTO bookingDTO) {
        if (bookingDTO.getRooms().size() != booking.getRooms().size()) {
            throw new NoSuchElementException("Number of submitted rooms and valid rooms does not match!");
        }

        // TODO validate unique rooms
        // TODO check room to be free during period
        // TODO validate price of booking or remove price field

        // validate not exceeding room's max guest number
        booking.getRooms()
            .forEach(roomOccupancy -> {
                Room room = roomOccupancy.getRoom();
                if (room.getMaxCapacity() < roomOccupancy.getNumberAdults() + roomOccupancy.getNumberChildren()) {
                    throw new ValidationException("Exceeding capacity (" + room.getMaxCapacity() + ") of room " + room.getNumber(), "RoomOccupancy", "business");
                }
            });

        // validate endDate after startDate
        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new ValidationException("End date is before start date", "Booking", "business");
        }
        // validate duration is at least one day
        if (booking.getEndDate().toEpochSecond() - booking.getStartDate().toEpochSecond() < 24 * 60 * 60) {
            throw new ValidationException("Duration is less than a day", "Booking", "business");
        }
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
        return bookingRepository.findById(id)//findWithEagerRelationships(id)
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
