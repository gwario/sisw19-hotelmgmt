package com.sisw19.hotelmgnt.service;

import com.sisw19.hotelmgnt.domain.Vacation;
import com.sisw19.hotelmgnt.repository.VacationRepository;
import com.sisw19.hotelmgnt.service.dto.VacationDTO;
import com.sisw19.hotelmgnt.service.mapper.VacationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service Implementation for managing {@link Vacation}.
 */
@Service
@Transactional
public class VacationService {

    private final Logger log = LoggerFactory.getLogger(VacationService.class);

    private final VacationRepository vacationRepository;

    private final VacationMapper vacationMapper;

    public VacationService(VacationRepository vacationRepository, VacationMapper vacationMapper) {
        this.vacationRepository = vacationRepository;
        this.vacationMapper = vacationMapper;
    }

    /**
     * Save a vacation.
     *
     * @param vacationDTO the entity to save.
     * @return the persisted entity.
     */
    public VacationDTO save(VacationDTO vacationDTO) {
        log.debug("Request to save Vacation : {}", vacationDTO);
        Vacation vacation = vacationMapper.toEntity(vacationDTO);
        vacation = vacationRepository.save(vacation);
        return vacationMapper.toDto(vacation);
    }

    /**
     * Get all the vacations.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<VacationDTO> findAll(Pageable pageable) {
        log.debug("Request to get all Vacations");
        return vacationRepository.findAll(pageable)
            .map(vacationMapper::toDto);
    }


    /**
     * Get one vacation by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<VacationDTO> findOne(Long id) {
        log.debug("Request to get Vacation : {}", id);
        return vacationRepository.findById(id)
            .map(vacationMapper::toDto);
    }

    /**
     * Delete the vacation by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        log.debug("Request to delete Vacation : {}", id);
        vacationRepository.deleteById(id);
    }
}
