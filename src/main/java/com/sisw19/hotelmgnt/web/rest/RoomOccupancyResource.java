package com.sisw19.hotelmgnt.web.rest;

import com.sisw19.hotelmgnt.domain.RoomOccupancy;
import com.sisw19.hotelmgnt.repository.RoomOccupancyRepository;
import com.sisw19.hotelmgnt.web.rest.errors.BadRequestAlertException;

import io.github.jhipster.web.util.HeaderUtil;
import io.github.jhipster.web.util.PaginationUtil;
import io.github.jhipster.web.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URI;
import java.net.URISyntaxException;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing {@link com.sisw19.hotelmgnt.domain.RoomOccupancy}.
 */
@RestController
@RequestMapping("/api")
public class RoomOccupancyResource {

    private final Logger log = LoggerFactory.getLogger(RoomOccupancyResource.class);

    private static final String ENTITY_NAME = "roomOccupancy";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RoomOccupancyRepository roomOccupancyRepository;

    public RoomOccupancyResource(RoomOccupancyRepository roomOccupancyRepository) {
        this.roomOccupancyRepository = roomOccupancyRepository;
    }

    /**
     * {@code POST  /room-occupancies} : Create a new roomOccupancy.
     *
     * @param roomOccupancy the roomOccupancy to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new roomOccupancy, or with status {@code 400 (Bad Request)} if the roomOccupancy has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("/room-occupancies")
    public ResponseEntity<RoomOccupancy> createRoomOccupancy(@Valid @RequestBody RoomOccupancy roomOccupancy) throws URISyntaxException {
        log.debug("REST request to save RoomOccupancy : {}", roomOccupancy);
        if (roomOccupancy.getId() != null) {
            throw new BadRequestAlertException("A new roomOccupancy cannot already have an ID", ENTITY_NAME, "idexists");
        }
        RoomOccupancy result = roomOccupancyRepository.save(roomOccupancy);
        return ResponseEntity.created(new URI("/api/room-occupancies/" + result.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, result.getId().toString()))
            .body(result);
    }

    /**
     * {@code PUT  /room-occupancies} : Updates an existing roomOccupancy.
     *
     * @param roomOccupancy the roomOccupancy to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated roomOccupancy,
     * or with status {@code 400 (Bad Request)} if the roomOccupancy is not valid,
     * or with status {@code 500 (Internal Server Error)} if the roomOccupancy couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/room-occupancies")
    public ResponseEntity<RoomOccupancy> updateRoomOccupancy(@Valid @RequestBody RoomOccupancy roomOccupancy) throws URISyntaxException {
        log.debug("REST request to update RoomOccupancy : {}", roomOccupancy);
        if (roomOccupancy.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        RoomOccupancy result = roomOccupancyRepository.save(roomOccupancy);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, roomOccupancy.getId().toString()))
            .body(result);
    }

    /**
     * {@code GET  /room-occupancies} : get all the roomOccupancies.
     *

     * @param pageable the pagination information.

     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of roomOccupancies in body.
     */
    @GetMapping("/room-occupancies")
    public ResponseEntity<List<RoomOccupancy>> getAllRoomOccupancies(Pageable pageable) {
        log.debug("REST request to get a page of RoomOccupancies");
        Page<RoomOccupancy> page = roomOccupancyRepository.findAll(pageable);
        HttpHeaders headers = PaginationUtil.generatePaginationHttpHeaders(ServletUriComponentsBuilder.fromCurrentRequest(), page);
        return ResponseEntity.ok().headers(headers).body(page.getContent());
    }

    /**
     * {@code GET  /room-occupancies/:id} : get the "id" roomOccupancy.
     *
     * @param id the id of the roomOccupancy to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the roomOccupancy, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/room-occupancies/{id}")
    public ResponseEntity<RoomOccupancy> getRoomOccupancy(@PathVariable Long id) {
        log.debug("REST request to get RoomOccupancy : {}", id);
        Optional<RoomOccupancy> roomOccupancy = roomOccupancyRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(roomOccupancy);
    }

    /**
     * {@code DELETE  /room-occupancies/:id} : delete the "id" roomOccupancy.
     *
     * @param id the id of the roomOccupancy to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/room-occupancies/{id}")
    public ResponseEntity<Void> deleteRoomOccupancy(@PathVariable Long id) {
        log.debug("REST request to delete RoomOccupancy : {}", id);
        roomOccupancyRepository.deleteById(id);
        return ResponseEntity.noContent().headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString())).build();
    }
}
