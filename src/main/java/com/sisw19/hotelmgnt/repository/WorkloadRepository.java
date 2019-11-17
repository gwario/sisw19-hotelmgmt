package com.sisw19.hotelmgnt.repository;

import com.sisw19.hotelmgnt.domain.Workload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


/**
 * Spring Data  repository for the Workload entity.
 */
@Repository
public interface WorkloadRepository extends JpaRepository<Workload, Long> {

    @Query("select workload from Workload workload where workload.employee.boss.user.id =:user_id")
    Page<Workload> findAllByBoss(@Param("user_id") Long user_id, Pageable pageRequest);
}
