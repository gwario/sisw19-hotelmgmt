package com.sisw19.hotelmgnt.repository;
import com.sisw19.hotelmgnt.domain.Vacation;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;


/**
 * Spring Data  repository for the Vacation entity.
 */
@SuppressWarnings("unused")
@Repository
public interface VacationRepository extends JpaRepository<Vacation, Long> {

}
