package com.sisw19.hotelmgnt.service;

import com.sisw19.hotelmgnt.domain.Employee;
import com.sisw19.hotelmgnt.domain.User;
import com.sisw19.hotelmgnt.domain.Workload;
import com.sisw19.hotelmgnt.repository.EmployeeRepository;
import com.sisw19.hotelmgnt.repository.UserRepository;
import com.sisw19.hotelmgnt.repository.WorkloadRepository;
import com.sisw19.hotelmgnt.service.dto.WorkloadDTO;
import com.sisw19.hotelmgnt.service.mapper.WorkloadMapper;
import com.sisw19.hotelmgnt.web.rest.errors.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;

/**
 * Service Implementation for managing {@link Workload}.
 */
@Service
@Transactional
public class WorkloadService {

    private final Logger log = LoggerFactory.getLogger(WorkloadService.class);

    private final WorkloadRepository workloadRepository;

    private final EmployeeRepository employeeRepository;

    private final WorkloadMapper workloadMapper;

    private final UserRepository userRepository;

    public WorkloadService(WorkloadRepository workloadRepository, WorkloadMapper workloadMapper, EmployeeRepository employeeRepository, UserRepository userRepository) {
        this.workloadRepository = workloadRepository;
        this.workloadMapper = workloadMapper;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    /**
     * An employee is sending a workload request, which will be validated by his/her boss
     *
     * @param workloadDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkloadDTO requestWorkload(WorkloadDTO workloadDTO) {
        log.debug("Employee Workload Request: {}", workloadDTO);
        Workload workload = workloadMapper.toEntity(workloadDTO);

        User user = this.getCurrentUser();

        if (workload.getStartDate().isBefore(ZonedDateTime.now())) {
            throw new ValidationException("The start date of the workload must be in the future.", "workload", "bad_date");
        }

        if (workload.getEndDate().isBefore(workload.getStartDate())) {
            throw new ValidationException("The end date of your workload must be after the begin of your workload.", "workload", "bad_date");
        }

        workload.setBreakIncluded(true);
        Employee employee = employeeRepository.findOneByUserId(user.getId()).orElse(null);
        if (employee == null) {
            throw new ValidationException("Cannot find employee for current user.", "workload", "no_such_employee");
        }
        workload.setEmployee(employee);

        workload = workloadRepository.save(workload);
        return workloadMapper.toDto(workload);
    }



    /**
     * Check if a user has permissions to accept or reject a workload request.
     * @param user
     * @param workload
     * @return
     */
    private boolean isValidBoss(User user, Workload workload){
        if(workload.getEmployee().getBoss().getUser().getId() == user.getId()) {
            return true;
        }else{
            throw new ValidationException("You are not allowed to manage this workload.", "workload", "unauthorized");
        }
    }

    /**
     * Save a workload.
     *
     * @param workloadDTO the entity to save.
     * @return the persisted entity.
     */
    public WorkloadDTO save(WorkloadDTO workloadDTO) {
        log.debug("Request to save Workload : {}", workloadDTO);
        Workload workload = workloadMapper.toEntity(workloadDTO);
        log.debug(workload.toString());
        workload = workloadRepository.save(workload);
        return workloadMapper.toDto(workload);
    }

    /**
     * Get all the workloads.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WorkloadDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Workloads");
        return workloadRepository.findAll(pageable)
            .map(workloadMapper::toDto);
    }

    /**
     * Get all by Boss.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<WorkloadDTO> findAllByBoss(Pageable pageable) {
        log.debug("Request to get all Workloads by Boss");
        User user = this.getCurrentUser();
        log.debug("user id {}", user.getId());

        return workloadRepository.findAllByBoss(user.getId(), pageable)
            .map(workloadMapper::toDto);
    }


    /**
     * Get one workload by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<WorkloadDTO> findOne(Long id) {
        log.debug("Request to get Workload : {}", id);
        return workloadRepository.findById(id)
            .map(workloadMapper::toDto);
    }

    /**
     * Delete the workload by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Workload : {}", id);
        workloadRepository.deleteById(id);
    }

    private User getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findOneByLogin(authentication.getName()).orElse(null);

        if (user == null) {
            throw new ValidationException("Cannot find the user for current request", "workload", "no_user");
        }
        return user;
    }
}
