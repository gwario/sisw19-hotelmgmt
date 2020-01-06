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
import com.sisw19.hotelmgnt.service.exception.BadRequestValidationException;
import com.sisw19.hotelmgnt.service.mapper.BookingMapper;
import com.sisw19.hotelmgnt.service.mapper.RoomOccupancyMapper;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.*;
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
    private final RoomOccupancyMapper roomOccupancyMapper;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          RoomRepository roomRepository,
                          RoomOccupancyRepository roomOccupancyRepository,
                          BookingMapper bookingMapper,
                          RoomOccupancyMapper roomOccupancyMapper) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.roomRepository = roomRepository;
        this.roomOccupancyRepository = roomOccupancyRepository;
        this.bookingMapper = bookingMapper;
        this.roomOccupancyMapper = roomOccupancyMapper;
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

        System.out.println("=Before fetch relations======================================================");
        System.out.println(ToStringBuilder.reflectionToString(bookingDTO));
        System.out.println("=============================================================================");
        System.out.println(ToStringBuilder.reflectionToString(booking));
        System.out.println("=============================================================================");

        fetchRelations(booking, bookingDTO);

        System.out.println("=After fetch relations=======================================================");
        System.out.println(ToStringBuilder.reflectionToString(bookingDTO));
        System.out.println("=============================================================================");
        System.out.println(ToStringBuilder.reflectionToString(booking));
        System.out.println("=============================================================================");

        createNewRelations(booking, bookingDTO);

        System.out.println("=After create new relations==================================================");
        System.out.println(ToStringBuilder.reflectionToString(bookingDTO));
        System.out.println("=============================================================================");
        System.out.println(ToStringBuilder.reflectionToString(booking));
        System.out.println("=============================================================================");

        validate(booking, bookingDTO);

        System.out.println("=After validate==============================================================");
        System.out.println(ToStringBuilder.reflectionToString(bookingDTO));
        System.out.println("=============================================================================");
        System.out.println(ToStringBuilder.reflectionToString(booking));
        System.out.println("=============================================================================");

        booking = bookingRepository.save(booking);
        return bookingMapper.toDto(booking);
    }

    private void createNewRelations(Booking booking, BookingDTO bookingDTO) {

        List<RoomOccupancyDTO> bindingsToCreateDTO = bookingDTO.getRooms().stream()
            .filter(r -> booking.getRooms().stream().noneMatch(dto -> r.getId().equals(dto.getId())))
            .collect(Collectors.toList());

        Set<RoomOccupancy> ros = bindingsToCreateDTO.stream().map(ro -> {
            Room room = roomRepository.findById(ro.getRoom().getId()).orElseThrow();
            RoomOccupancy tostore = roomOccupancyMapper.toEntity(ro);
            tostore.setRoom(room);
            return tostore;
        }).collect(Collectors.toSet());
        roomOccupancyRepository.saveAll(ros);

        booking.addRooms(ros);
    }

    private void fetchRelations(Booking booking, BookingDTO bookingDTO) {
        Customer customer = customerRepository.findById(bookingDTO.getCustomer().getId())
            .orElseThrow(() -> new NoSuchElementException("Customer " + bookingDTO.getCustomer().getId()));
        List<RoomOccupancy> fetchedRoomOccupancies = roomOccupancyRepository.findAllById(bookingDTO.getRooms().stream().map(RoomOccupancyDTO::getId).collect(Collectors.toList()));
        Set<RoomOccupancy> fetchedRoomOccupancySet = new HashSet<>();
        fetchedRoomOccupancySet.addAll(fetchedRoomOccupancies);

        booking.setRooms(fetchedRoomOccupancySet);
        booking.setCustomer(customer);
    }

    private void validate(Booking booking, BookingDTO bookingDTO) {
//        if (bookingDTO.getRooms().size() != booking.getRooms().size()) {
//            throw new NoSuchElementException("Number of submitted rooms and valid rooms does not match!");
//        }
        // TODO check room to be free during period

        // TODO calculate price automatically??

        // TODO validate unique rooms
        // TODO check rooms to be free during period
        // TODO validate price of booking or remove price field


        booking.getRooms()
            .forEach(roomOccupancy -> {
                Room room = roomOccupancy.getRoom();

                // validate room exists
                if(room == null || room.getId() == null || roomRepository.findById(room.getId()).isEmpty()) {
                    throw new NoSuchElementException("Room does not exist!");
                }

                // validate not exceeding room's max guest number
                if (room.getMaxCapacity() < roomOccupancy.getNumberAdults() + roomOccupancy.getNumberChildren()) {
                    throw new BadRequestValidationException("Capacity ("+room.getMaxCapacity()+") of room "+room.getNumber()+" exceeded (with "+roomOccupancy.getNumberAdults()+" Ad, "+roomOccupancy.getNumberChildren()+" Ch)!","booking","capacity_exceeded");
                }
            });

        // validate endDate after startDate
        if(booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new BadRequestValidationException("End date is before start date!", "booking", "end_before_start");
        }
        // validate duration is at least one day
        if(booking.getEndDate().toEpochSecond() - booking.getStartDate().toEpochSecond() < 24*60*60) {
            throw new BadRequestValidationException("Duration is less than a day!","booking","less_than_day");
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
