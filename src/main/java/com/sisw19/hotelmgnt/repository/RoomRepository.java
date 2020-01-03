package com.sisw19.hotelmgnt.repository;
import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.domain.enumeration.State;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;


/**
 * Spring Data  repository for the Room entity.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    //TODO find alternative query
    @Query("select distinct room from Room room left join fetch room.bookings booking where room.maxCapacity >= :minCapacity and booking.bookingState = :bookingState and ((booking.startDate >= :fromDate and booking.startDate <= :toDate) or (booking.startDate <= :fromDate and booking.endDate >= :fromDate) or (booking.startDate >= :fromDate and booking.endDate <= :toDate))")
    List<Room> findAllOccupiedRoomsInRangeWithState(@Param("minCapacity") Integer minCapacity, @Param("fromDate") ZonedDateTime fromDate, @Param("toDate") ZonedDateTime toDate, @Param("bookingState") State bookingState);

    //TODO query?
    List<Room> findAllByMaxCapacityGreaterThanEqual(Integer minCapacity);

    //TODO query?
    Room findOneByNumber(String number);
}
