package com.sisw19.hotelmgnt.service;

import com.sisw19.hotelmgnt.domain.*;
import com.sisw19.hotelmgnt.domain.enumeration.DefectState;
import com.sisw19.hotelmgnt.domain.enumeration.State;
import com.sisw19.hotelmgnt.repository.BookingRepository;
import com.sisw19.hotelmgnt.repository.CustomerRepository;
import com.sisw19.hotelmgnt.repository.RoomOccupancyRepository;
import com.sisw19.hotelmgnt.repository.InvoiceRepository;
import com.sisw19.hotelmgnt.repository.RoomRepository;
import com.sisw19.hotelmgnt.repository.*;
import com.sisw19.hotelmgnt.service.dto.BookingDTO;
import com.sisw19.hotelmgnt.service.exception.ValidationException;
import com.sisw19.hotelmgnt.service.mapper.BookingMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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
    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final RoomOccupancyRepository roomOccupancyRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    private final BookingMapper bookingMapper;

    public BookingService(BookingRepository bookingRepository,
                          CustomerRepository customerRepository,
                          RoomOccupancyRepository roomOccupancyRepository,
                          InvoiceRepository invoiceRepository,
                          RoomRepository roomRepository,
                          HotelRepository hotelRepository, BookingMapper bookingMapper) {
        this.bookingRepository = bookingRepository;
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.roomOccupancyRepository = roomOccupancyRepository;
        this.roomRepository = roomRepository;
        this.hotelRepository = hotelRepository;
        this.bookingMapper = bookingMapper;
    }

    /**
     * Returns the current price of the booking.
     * The price is calculated as follows:
     * <p>
     * Discounts can come from the customer, from defects on rooms and via the reservation (discount code).
     * First the price for each room is multiplied by the booking duration, then the sum of the discounts from defects is calculated and subtracted.
     * The results over all rooms are added and the customer discount is subtracted. Then the booking discount is subtracted.
     *
     * @param booking
     * @return
     */
    private BigDecimal getPrice(Booking booking) {

        //System.out.println("========================");
        long bookingDurationDays = Duration.between(booking.getEndDate(), booking.getStartDate()).abs().toDays();
        //System.out.println(String.format("===Duration: %d days================", bookingDurationDays));

        BigDecimal roomsPrice = booking.getRooms().stream()
            .map(roomOccupancy -> {
                BigDecimal price = getPriceForOccupancy(roomOccupancy);
                //System.out.println(String.format("===price per day: %f================", price));

                price = price.multiply(BigDecimal.valueOf(bookingDurationDays));
                //System.out.println(String.format("===price for days: %f================", price));

                BigDecimal discountPercent = getDiscountPercentForDefects(roomOccupancy.getRoom());
                //System.out.println(String.format("===discountPercent for days: %f================", discountPercent));

                BigDecimal priceForRoom = subtractDiscount(price, discountPercent);
                //System.out.println(String.format("===priceForRoom for days: %f================", priceForRoom));

                return priceForRoom;
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal roomsPriceWithCustomerDiscount = subtractDiscount(roomsPrice, BigDecimal.valueOf(booking.getCustomer().getDiscountPercent()));
        //System.out.println(String.format("===Customer discount: %f================", booking.getCustomer().getDiscountPercent()));
        //System.out.println(String.format("===roomsPriceWithCustomerDiscount for days: %f================", roomsPriceWithCustomerDiscount));

        BigDecimal roomsPriceWithCustomerAndBookingDiscount = subtractDiscount(roomsPriceWithCustomerDiscount, BigDecimal.valueOf(booking.getDiscountPercent()));
        //System.out.println(String.format("===Booking discount: %f================", booking.getDiscountPercent()));
        //System.out.println(String.format("===roomsPriceWithCustomerAndBookingDiscount for days: %f================", roomsPriceWithCustomerAndBookingDiscount));

        //System.out.println("========================");
        return roomsPriceWithCustomerAndBookingDiscount;
    }

    /**
     * Returns the current price of the booking.
     * The price is calculated as follows:
     * <p>
     * Discounts can come from the customer, from defects on rooms and via the reservation (discount code).
     * First the price for each room is multiplied by the booking duration, then the sum of the discounts from defects is calculated and subtracted.
     * The results over all rooms are added and the customer discount is subtracted. Then the booking discount is subtracted.
     * <p>
     * Uses {@link BookingService#getPrice(Booking)}
     *
     * @param bookingDTO the booking
     * @return
     */
    private BigDecimal getPrice(BookingDTO bookingDTO) {
        return getPrice(bookingMapper.toEntity(bookingDTO));
    }

    /**
     * Returns the price with discount subtracted.
     *
     * @param price
     * @param discountPercent
     * @return
     */
    private BigDecimal subtractDiscount(BigDecimal price, BigDecimal discountPercent) {
        BigDecimal discountAbsolute = price.multiply(discountPercent).divide(BigDecimal.valueOf(100));
        return price.subtract(discountAbsolute);
    }


    /**
     * Returns the sum of all discounts of the defects (with {@link com.sisw19.hotelmgnt.domain.enumeration.DefectState#NEW} and {@link com.sisw19.hotelmgnt.domain.enumeration.DefectState#IN_PROGRESS) of the room.
     *
     * @param room
     * @return the descount in percent
     */
    private BigDecimal getDiscountPercentForDefects(Room room) {
        return BigDecimal.valueOf(room.getDefects().stream()
            .filter(defect -> defect.getDefectState() == DefectState.IN_PROGRESS || defect.getDefectState() == DefectState.NEW)
            .map(Defect::getDiscountPercent)
            .reduce(0.0, Double::sum));
    }

    /**
     * Returns the actual price of the room depending on the occupancy.
     *
     * @param roomOccupancy
     * @return
     */
    private BigDecimal getPriceForOccupancy(RoomOccupancy roomOccupancy) {

        Integer numberAdults = roomOccupancy.getNumberAdults();
        Integer numberChildren = roomOccupancy.getNumberChildren();
        Room room = roomOccupancy.getRoom();

        //System.out.println(String.format("===Occupancy Ad:%d Ch:%d================", numberAdults, numberChildren));

        switch (numberAdults) {
            case 1:
                switch (numberChildren) {
                    case 0:
                        //System.out.println(String.format("===Room price getPriceOneAdult: %f================", room.getPriceOneAdult()));
                        return room.getPriceOneAdult();
                    case 1:
                        //System.out.println(String.format("===Room price getPriceOneAdultOneChild: %f================", room.getPriceOneAdultOneChild()));
                        return room.getPriceOneAdultOneChild();
                    case 2:
                        //System.out.println(String.format("===Room price getPriceOneAdultTwoChildren: %f================", room.getPriceOneAdultTwoChildren()));
                        return room.getPriceOneAdultTwoChildren();
                    default:
                        throw new IllegalArgumentException("Invalid room occupancy (for 1 adults, number of children has to be from the interval [0,2])!");
                }
            case 2:
                switch (numberChildren) {
                    case 0:
                        //System.out.println(String.format("===Room price getPriceTwoAdults: %f================", room.getPriceTwoAdults()));
                        return room.getPriceTwoAdults();
                    case 1:
                        //System.out.println(String.format("===Room price getPriceTwoAdultsOneChild: %f================", room.getPriceTwoAdultsOneChild()));
                        return room.getPriceTwoAdultsOneChild();
                    default:
                        throw new IllegalArgumentException("Invalid room occupancy (for 2 adults, number of children has to be from the interval [0,1])!");
                }
            case 3:
                switch (numberChildren) {
                    case 0:
                        //System.out.println(String.format("===Room price getPriceThreeAdults: %f================", room.getPriceThreeAdults()));
                        return room.getPriceThreeAdults();
                    default:
                        throw new IllegalArgumentException("Invalid room occupancy (for 3 adults, number of children has to be 0)!");
                }
            default:
                throw new IllegalArgumentException("Invalid room occupancy (number of adults has to be from the interval [1,3])!");
        }
    }

    public BookingDTO setCurrentPrice(BookingDTO bookingDTO) {
        log.debug("Request to set price preview on Booking : {}", bookingDTO);
        Booking booking = bookingMapper.toEntity(bookingDTO);

        fetchRelations(booking, bookingDTO);
        validate(booking, bookingDTO);

        //New booking, calculate price
        booking.price(getPrice(booking));

        return bookingMapper.toDto(booking);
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

        //recalculate price
        booking.price(getPrice(booking));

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
        roomsToPersist = booking.getRooms().stream()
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

        // validate unique rooms
        Set<Long> roomIds = new HashSet<>();
        boolean noDuplicateRoomIds = booking.getRooms().stream().map(RoomOccupancy::getRoom).map(Room::getId).map(roomIds::add).allMatch(roomWasNew -> roomWasNew);
        if (!noDuplicateRoomIds) {
            throw new ValidationException("Booking contains the same room multiple times!", "RoomOccupancy", "business");
        }

        // check rooms to be free during period
        List<Room> occupiedRooms;
        if (booking.getId() != null) {
            //exclude this booking for update operations
            occupiedRooms = roomOccupancyRepository.findAllOccupiedRoomsInRangeWithStateExcludeBooking(0, booking.getStartDate(), booking.getEndDate(), State.ACTIVE, booking.getId());
        } else {
            occupiedRooms = roomOccupancyRepository.findAllOccupiedRoomsInRangeWithState(0, booking.getStartDate(), booking.getEndDate(), State.ACTIVE);
        }
        List<Long> occupiedRoomIds = occupiedRooms.stream().map(Room::getId).collect(Collectors.toList());
        List<Long> alreadyOccupiedRoomIds = booking.getRooms().stream().map(RoomOccupancy::getRoom).map(Room::getId).filter(occupiedRoomIds::contains).collect(Collectors.toList());
        if (!alreadyOccupiedRoomIds.isEmpty()) {
            throw new ValidationException("Booking contains unavailable rooms!", "RoomOccupancy", "business");
        }
        // validate price of booking or remove price field -> price is always (re)calculated on create or update in the backend

        // validate not exceeding room's max guest number
        booking.getRooms()
            .forEach(roomOccupancy -> {
                Room room = roomOccupancy.getRoom();
                if (room.getMaxCapacity() < roomOccupancy.getNumberAdults() + roomOccupancy.getNumberChildren()) {
                    throw new ValidationException("Exceeding capacity (" + room.getMaxCapacity() + ") of room " + room.getNumber(), "RoomOccupancy", "business");
                }
            });

//        System.out.println("=====Start: "+booking.getStartDate()+"=========");
//        System.out.println("=====End: "+booking.getEndDate()+"=========");
//        System.out.println("=====AbsDiffSec: "+Math.abs(booking.getEndDate().toEpochSecond() - booking.getStartDate().toEpochSecond())+"=========");
//        System.out.flush();
        // validate endDate after startDate
        if (booking.getEndDate().isBefore(booking.getStartDate())) {
            throw new ValidationException("End date is before start date!", "Booking", "business");
        }
        // validate duration is at least one day
        if (Math.abs(booking.getEndDate().toEpochSecond() - booking.getStartDate().toEpochSecond()) < 24 * 60 * 60) {
            throw new ValidationException("Duration is less than a day!", "Booking", "business");
        }
    }

    /**
     * Get all the bookings.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<BookingDTO> findAll(Pageable pageable, boolean onlyWithInvoices) {
        log.debug("Request to get all Bookings");
        if (onlyWithInvoices) {
            log.debug("Request to get all Bookings with invoices");
            Page<Booking> b = bookingRepository.findAllByInvoicesNotEmpty(pageable);
            return bookingRepository.findAllByInvoicesNotEmpty(pageable)
                .map(bookingMapper::toDto);
        }
        return bookingRepository.findAll(pageable)
            .map(bookingMapper::toDto);
    }

    /**
     * Get all booking events.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<String> getEvents() {
        log.debug("Request to get all booking events");
        return bookingRepository.findExistingEvents();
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

        // check cancellation notice period respected
        if (ZonedDateTime.now().isAfter(booking.getStartDate().minusDays(booking.getCancellationNoticeNights()))) {
            throw new ValidationException("Cancellation not possible anymore!", "Booking", "business");
        }

        booking.setBookingState(State.CANCELLED);
        bookingRepository.save(booking);
    }

    /**
     * Create Invoice for Booking
     *
     * @param id the id of the booking
     */
    @Transactional
    public Long createInvoice(Long id) {
        Invoice invoice = Invoice.createInvoice();

        // It would have been better to have a "Hotel" field for bookings...
        Hotel hotel = this.hotelRepository.findAll().get(0);
        invoice.setHotel(hotel);

        Booking booking = bookingRepository.findById(id).get();

        //TODO: CALCULATE AND SAVE CORRECT PRICES

        invoiceRepository.save(invoice);
        booking.getInvoices().add(invoice);
        bookingRepository.save(booking);
        List<Invoice> invoices = bookingRepository.findById(id).get().getInvoices();

        return invoices.get(invoices.size() -1).getId();
    }

    /**
     * Get one booking by invoice id.
     *
     * @param id the id of the invoice entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<BookingDTO> findOneWithInvoiceId(Long id) {

        log.debug("Request to get Booking : {}", id);
        return bookingRepository.findByInvoices_Id(id)//findWithEagerRelationships(id)
            .map(bookingMapper::toDto);
    }
}
