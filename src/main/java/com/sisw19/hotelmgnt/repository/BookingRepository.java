package com.sisw19.hotelmgnt.repository;

import com.sisw19.hotelmgnt.domain.Booking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;


/**
 * Spring Data  repository for the Booking entity.
 */
@SuppressWarnings("unused")
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT distinct(b.event) FROM Booking b " +
        "WHERE b.event is not null and b.bookingState='ACTIVE' and b.endDate >= CURRENT_TIME " +
        "ORDER BY b.event asc")
    List<String> findExistingEvents();

    Page<Booking> findAllByInvoicesNotEmpty(Pageable pageable);

    Optional<Booking> findByInvoices_Id(Long id);
}
