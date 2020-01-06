package com.sisw19.hotelmgnt.web.rest;

import com.sisw19.hotelmgnt.HotelManagementApp;
import com.sisw19.hotelmgnt.domain.Booking;
import com.sisw19.hotelmgnt.domain.Customer;
import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.domain.RoomOccupancy;
import com.sisw19.hotelmgnt.repository.RoomOccupancyRepository;
import com.sisw19.hotelmgnt.web.rest.errors.ExceptionTranslator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Validator;

import javax.persistence.EntityManager;
import java.util.List;

import static com.sisw19.hotelmgnt.web.rest.TestUtil.createFormattingConversionService;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the {@link RoomOccupancyResource} REST controller.
 */
@SpringBootTest(classes = HotelManagementApp.class)
public class RoomOccupancyResourceIT {

    private static final Integer DEFAULT_NUMBER_ADULTS = 1;
    private static final Integer UPDATED_NUMBER_ADULTS = 2;

    private static final Integer DEFAULT_NUMBER_CHILDREN = 0;
    private static final Integer UPDATED_NUMBER_CHILDREN = 1;

    @Autowired
    private RoomOccupancyRepository roomOccupancyRepository;

    @Autowired
    private MappingJackson2HttpMessageConverter jacksonMessageConverter;

    @Autowired
    private PageableHandlerMethodArgumentResolver pageableArgumentResolver;

    @Autowired
    private ExceptionTranslator exceptionTranslator;

    @Autowired
    private EntityManager em;

    @Autowired
    private Validator validator;

    private MockMvc restRoomOccupancyMockMvc;

    private RoomOccupancy roomOccupancy;
    private Room room;
    private Booking booking;
    private Customer customer;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
        final RoomOccupancyResource roomOccupancyResource = new RoomOccupancyResource(roomOccupancyRepository);
        this.restRoomOccupancyMockMvc = MockMvcBuilders.standaloneSetup(roomOccupancyResource)
            .setCustomArgumentResolvers(pageableArgumentResolver)
            .setControllerAdvice(exceptionTranslator)
            .setConversionService(createFormattingConversionService())
            .setMessageConverters(jacksonMessageConverter)
            .setValidator(validator).build();
    }

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RoomOccupancy createEntity(EntityManager em) {
        RoomOccupancy roomOccupancy = new RoomOccupancy()
            .numberAdults(DEFAULT_NUMBER_ADULTS)
            .numberChildren(DEFAULT_NUMBER_CHILDREN);
        return roomOccupancy;
    }
    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RoomOccupancy createUpdatedEntity(EntityManager em) {
        RoomOccupancy roomOccupancy = new RoomOccupancy()
            .numberAdults(UPDATED_NUMBER_ADULTS)
            .numberChildren(UPDATED_NUMBER_CHILDREN);
        return roomOccupancy;
    }

    @BeforeEach
    public void initTest() {
        roomOccupancy = createEntity(em);
        room = RoomResourceIT.createEntity(em);
        customer = CustomerResourceIT.createEntity(em);

        em.persist(room);
        em.persist(customer);
    }

    @Test
    @Transactional
    public void createRoomOccupancy() throws Exception {
        int databaseSizeBeforeCreate = roomOccupancyRepository.findAll().size();

        roomOccupancy.room(room);

        // Create the RoomOccupancy
        restRoomOccupancyMockMvc.perform(post("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomOccupancy)))
            .andExpect(status().isCreated());

        // Validate the RoomOccupancy in the database
        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeCreate + 1);
        RoomOccupancy testRoomOccupancy = roomOccupancyList.get(roomOccupancyList.size() - 1);
        assertThat(testRoomOccupancy.getNumberAdults()).isEqualTo(DEFAULT_NUMBER_ADULTS);
        assertThat(testRoomOccupancy.getNumberChildren()).isEqualTo(DEFAULT_NUMBER_CHILDREN);
    }

    @Test
    @Transactional
    public void createRoomOccupancyWithExistingId() throws Exception {
        int databaseSizeBeforeCreate = roomOccupancyRepository.findAll().size();

        // Create the RoomOccupancy with an existing ID
        roomOccupancy.setId(1L);

        // An entity with an existing ID cannot be created, so this API call must fail
        restRoomOccupancyMockMvc.perform(post("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomOccupancy)))
            .andExpect(status().isBadRequest());

        // Validate the RoomOccupancy in the database
        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeCreate);
    }


    @Test
    @Transactional
    public void checkNumberAdultsIsRequired() throws Exception {
        int databaseSizeBeforeTest = roomOccupancyRepository.findAll().size();
        // set the field null
        roomOccupancy.setNumberAdults(null);

        // Create the RoomOccupancy, which fails.

        restRoomOccupancyMockMvc.perform(post("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomOccupancy)))
            .andExpect(status().isBadRequest());

        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    public void checkNumberChildrenIsRequired() throws Exception {
        int databaseSizeBeforeTest = roomOccupancyRepository.findAll().size();
        // set the field null
        roomOccupancy.setNumberChildren(null);

        // Create the RoomOccupancy, which fails.

        restRoomOccupancyMockMvc.perform(post("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomOccupancy)))
            .andExpect(status().isBadRequest());

        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    public void getAllRoomOccupancies() throws Exception {
        // Initialize the database
        roomOccupancy.room(room);
        roomOccupancyRepository.saveAndFlush(roomOccupancy);

        // Get all the roomOccupancyList
        restRoomOccupancyMockMvc.perform(get("/api/room-occupancies?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(roomOccupancy.getId().intValue())))
            .andExpect(jsonPath("$.[*].numberAdults").value(hasItem(DEFAULT_NUMBER_ADULTS)))
            .andExpect(jsonPath("$.[*].numberChildren").value(hasItem(DEFAULT_NUMBER_CHILDREN)));
    }

    @Test
    @Transactional
    public void getRoomOccupancy() throws Exception {
        // Initialize the database
        roomOccupancy.room(room);
        roomOccupancyRepository.saveAndFlush(roomOccupancy);

        // Get the roomOccupancy
        restRoomOccupancyMockMvc.perform(get("/api/room-occupancies/{id}", roomOccupancy.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8_VALUE))
            .andExpect(jsonPath("$.id").value(roomOccupancy.getId().intValue()))
            .andExpect(jsonPath("$.numberAdults").value(DEFAULT_NUMBER_ADULTS))
            .andExpect(jsonPath("$.numberChildren").value(DEFAULT_NUMBER_CHILDREN));
    }

    @Test
    @Transactional
    public void getNonExistingRoomOccupancy() throws Exception {
        // Get the roomOccupancy
        restRoomOccupancyMockMvc.perform(get("/api/room-occupancies/{id}", Long.MAX_VALUE))
            .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    public void updateRoomOccupancy() throws Exception {
        // Initialize the database
        roomOccupancy.setRoom(room);
        roomOccupancyRepository.saveAndFlush(roomOccupancy);

        int databaseSizeBeforeUpdate = roomOccupancyRepository.findAll().size();

        // Update the roomOccupancy
        RoomOccupancy updatedRoomOccupancy = roomOccupancyRepository.findById(roomOccupancy.getId()).get();
        // Disconnect from session so that the updates on updatedRoomOccupancy are not directly saved in db
        em.detach(updatedRoomOccupancy);
        updatedRoomOccupancy
            .numberAdults(UPDATED_NUMBER_ADULTS)
            .numberChildren(UPDATED_NUMBER_CHILDREN);

        restRoomOccupancyMockMvc.perform(put("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(updatedRoomOccupancy)))
            .andExpect(status().isOk());

        // Validate the RoomOccupancy in the database
        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeUpdate);
        RoomOccupancy testRoomOccupancy = roomOccupancyList.get(roomOccupancyList.size() - 1);
        assertThat(testRoomOccupancy.getNumberAdults()).isEqualTo(UPDATED_NUMBER_ADULTS);
        assertThat(testRoomOccupancy.getNumberChildren()).isEqualTo(UPDATED_NUMBER_CHILDREN);
    }

    @Test
    @Transactional
    public void updateNonExistingRoomOccupancy() throws Exception {
        int databaseSizeBeforeUpdate = roomOccupancyRepository.findAll().size();

        // Create the RoomOccupancy
        roomOccupancy.setNumberChildren(1);
        roomOccupancy.setNumberAdults(1);
        roomOccupancy.booking(booking);
        roomOccupancy.room(room);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRoomOccupancyMockMvc.perform(put("/api/room-occupancies")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomOccupancy)))
            .andExpect(status().isBadRequest());

        // Validate the RoomOccupancy in the database
        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    public void deleteRoomOccupancy() throws Exception {
        // Initialize the database
        roomOccupancy.room(room);
        roomOccupancyRepository.saveAndFlush(roomOccupancy);

        int databaseSizeBeforeDelete = roomOccupancyRepository.findAll().size();

        // Delete the roomOccupancy
        restRoomOccupancyMockMvc.perform(delete("/api/room-occupancies/{id}", roomOccupancy.getId())
            .accept(TestUtil.APPLICATION_JSON_UTF8))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<RoomOccupancy> roomOccupancyList = roomOccupancyRepository.findAll();
        assertThat(roomOccupancyList).hasSize(databaseSizeBeforeDelete - 1);
    }

    @Test
    @Transactional
    public void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(RoomOccupancy.class);
        RoomOccupancy roomOccupancy1 = new RoomOccupancy();
        roomOccupancy1.setId(1L);
        RoomOccupancy roomOccupancy2 = new RoomOccupancy();
        roomOccupancy2.setId(roomOccupancy1.getId());
        assertThat(roomOccupancy1).isEqualTo(roomOccupancy2);
        roomOccupancy2.setId(2L);
        assertThat(roomOccupancy1).isNotEqualTo(roomOccupancy2);
        roomOccupancy1.setId(null);
        assertThat(roomOccupancy1).isNotEqualTo(roomOccupancy2);
    }
}
