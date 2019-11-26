package com.sisw19.hotelmgnt.repository;

import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.domain.enumeration.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data  repository for the Room entity.
 */
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @Query(value = "select distinct room from Room room left join fetch room.bookings",
        countQuery = "select count(distinct room) from Room room")
    Page<Room> findAllWithEagerRelationships(Pageable pageable);

    @Query("select distinct room from Room room left join fetch room.bookings")
    List<Room> findAllWithEagerRelationships();

    @Query("select room from Room room left join fetch room.bookings where room.id =:id")
    Optional<Room> findOneWithEagerRelationships(@Param("id") Long id);

    @Query("select distinct room from Room room left join fetch room.bookings booking where room.maxCapacity >= :minCapacity and booking.bookingState = :bookingState and ((booking.startDate >= :fromDate and booking.startDate <= :toDate) or (booking.startDate <= :fromDate and booking.endDate >= :fromDate) or (booking.startDate >= :fromDate and booking.endDate <= :toDate))")
    List<Room> findAllOccupiedRoomsInRangeWithState(@Param("minCapacity") Integer minCapacity, @Param("fromDate") ZonedDateTime fromDate, @Param("toDate") ZonedDateTime toDate, @Param("bookingState") State bookingState);

    List<Room> findAllByMaxCapacityGreaterThanEqual(Integer minCapacity);

    Room findOneByNumber(String number);
}
