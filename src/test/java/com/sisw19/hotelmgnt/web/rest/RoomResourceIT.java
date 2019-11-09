package com.sisw19.hotelmgnt.web.rest;

import com.sisw19.hotelmgnt.HotelManagementApp;
import com.sisw19.hotelmgnt.domain.Room;
import com.sisw19.hotelmgnt.repository.RoomRepository;
import com.sisw19.hotelmgnt.service.RoomService;
import com.sisw19.hotelmgnt.service.dto.RoomDTO;
import com.sisw19.hotelmgnt.service.mapper.RoomMapper;
import com.sisw19.hotelmgnt.web.rest.errors.ExceptionTranslator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Validator;

import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.sisw19.hotelmgnt.web.rest.TestUtil.createFormattingConversionService;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the {@link RoomResource} REST controller.
 */
@SpringBootTest(classes = HotelManagementApp.class)
public class RoomResourceIT {

    private static final String DEFAULT_NUMBER = "01";
    private static final String UPDATED_NUMBER = "02";

    private static final Integer DEFAULT_MAX_CAPACITY = 1;
    private static final Integer UPDATED_MAX_CAPACITY = 2;

    private static final BigDecimal DEFAULT_PRICE_ONE_ADULT = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_ONE_ADULT = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE_TWO_ADULTS = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_TWO_ADULTS = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE_THREE_ADULTS = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_THREE_ADULTS = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE_ONE_ADULT_ONE_CHILD = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_ONE_ADULT_ONE_CHILD = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE_TWO_ADULTS_ONE_CHILD = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_TWO_ADULTS_ONE_CHILD = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE_ONE_ADULT_TWO_CHILDREN = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE_ONE_ADULT_TWO_CHILDREN = new BigDecimal(1);

    @Autowired
    private RoomRepository roomRepository;

    @Mock
    private RoomRepository roomRepositoryMock;

    @Autowired
    private RoomMapper roomMapper;

    @Mock
    private RoomService roomServiceMock;

    @Autowired
    private RoomService roomService;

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

    private MockMvc restRoomMockMvc;

    private Room room;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.initMocks(this);
        final RoomResource roomResource = new RoomResource(roomService);
        this.restRoomMockMvc = MockMvcBuilders.standaloneSetup(roomResource)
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
    public static Room createEntity(EntityManager em) {
        Room room = new Room()
            .number(DEFAULT_NUMBER)
            .maxCapacity(DEFAULT_MAX_CAPACITY)
            .priceOneAdult(DEFAULT_PRICE_ONE_ADULT)
            .priceTwoAdults(DEFAULT_PRICE_TWO_ADULTS)
            .priceThreeAdults(DEFAULT_PRICE_THREE_ADULTS)
            .priceOneAdultOneChild(DEFAULT_PRICE_ONE_ADULT_ONE_CHILD)
            .priceTwoAdultsOneChild(DEFAULT_PRICE_TWO_ADULTS_ONE_CHILD)
            .priceOneAdultTwoChildren(DEFAULT_PRICE_ONE_ADULT_TWO_CHILDREN);
        return room;
    }
    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Room createUpdatedEntity(EntityManager em) {
        Room room = new Room()
            .number(UPDATED_NUMBER)
            .maxCapacity(UPDATED_MAX_CAPACITY)
            .priceOneAdult(UPDATED_PRICE_ONE_ADULT)
            .priceTwoAdults(UPDATED_PRICE_TWO_ADULTS)
            .priceThreeAdults(UPDATED_PRICE_THREE_ADULTS)
            .priceOneAdultOneChild(UPDATED_PRICE_ONE_ADULT_ONE_CHILD)
            .priceTwoAdultsOneChild(UPDATED_PRICE_TWO_ADULTS_ONE_CHILD)
            .priceOneAdultTwoChildren(UPDATED_PRICE_ONE_ADULT_TWO_CHILDREN);
        return room;
    }

    @BeforeEach
    public void initTest() {
        room = createEntity(em);
    }

    @Test
    @Transactional
    public void createRoom() throws Exception {
        int databaseSizeBeforeCreate = roomRepository.findAll().size();

        // Create the Room
        RoomDTO roomDTO = roomMapper.toDto(room);
        restRoomMockMvc.perform(post("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isCreated());

        // Validate the Room in the database
        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeCreate + 1);
        Room testRoom = roomList.get(roomList.size() - 1);
        assertThat(testRoom.getNumber()).isEqualTo(DEFAULT_NUMBER);
        assertThat(testRoom.getMaxCapacity()).isEqualTo(DEFAULT_MAX_CAPACITY);
        assertThat(testRoom.getPriceOneAdult()).isEqualTo(DEFAULT_PRICE_ONE_ADULT);
        assertThat(testRoom.getPriceTwoAdults()).isEqualTo(DEFAULT_PRICE_TWO_ADULTS);
        assertThat(testRoom.getPriceThreeAdults()).isEqualTo(DEFAULT_PRICE_THREE_ADULTS);
        assertThat(testRoom.getPriceOneAdultOneChild()).isEqualTo(DEFAULT_PRICE_ONE_ADULT_ONE_CHILD);
        assertThat(testRoom.getPriceTwoAdultsOneChild()).isEqualTo(DEFAULT_PRICE_TWO_ADULTS_ONE_CHILD);
        assertThat(testRoom.getPriceOneAdultTwoChildren()).isEqualTo(DEFAULT_PRICE_ONE_ADULT_TWO_CHILDREN);
    }

    @Test
    @Transactional
    public void createRoomWithExistingId() throws Exception {
        int databaseSizeBeforeCreate = roomRepository.findAll().size();

        // Create the Room with an existing ID
        room.setId(1L);
        RoomDTO roomDTO = roomMapper.toDto(room);

        // An entity with an existing ID cannot be created, so this API call must fail
        restRoomMockMvc.perform(post("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Room in the database
        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeCreate);
    }


    @Test
    @Transactional
    public void checkNumberIsRequired() throws Exception {
        int databaseSizeBeforeTest = roomRepository.findAll().size();
        // set the field null
        room.setNumber(null);

        // Create the Room, which fails.
        RoomDTO roomDTO = roomMapper.toDto(room);

        restRoomMockMvc.perform(post("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isBadRequest());

        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    public void checkMaxCapacityIsRequired() throws Exception {
        int databaseSizeBeforeTest = roomRepository.findAll().size();
        // set the field null
        room.setMaxCapacity(null);

        // Create the Room, which fails.
        RoomDTO roomDTO = roomMapper.toDto(room);

        restRoomMockMvc.perform(post("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isBadRequest());

        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    public void checkPriceOneAdultIsRequired() throws Exception {
        int databaseSizeBeforeTest = roomRepository.findAll().size();
        // set the field null
        room.setPriceOneAdult(null);

        // Create the Room, which fails.
        RoomDTO roomDTO = roomMapper.toDto(room);

        restRoomMockMvc.perform(post("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isBadRequest());

        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    public void getAllRooms() throws Exception {
        // Initialize the database
        roomRepository.saveAndFlush(room);

        // Get all the roomList
        restRoomMockMvc.perform(get("/api/rooms?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(room.getId().intValue())))
            .andExpect(jsonPath("$.[*].number").value(hasItem(DEFAULT_NUMBER)))
            .andExpect(jsonPath("$.[*].maxCapacity").value(hasItem(DEFAULT_MAX_CAPACITY)))
            .andExpect(jsonPath("$.[*].priceOneAdult").value(hasItem(DEFAULT_PRICE_ONE_ADULT.intValue())))
            .andExpect(jsonPath("$.[*].priceTwoAdults").value(hasItem(DEFAULT_PRICE_TWO_ADULTS.intValue())))
            .andExpect(jsonPath("$.[*].priceThreeAdults").value(hasItem(DEFAULT_PRICE_THREE_ADULTS.intValue())))
            .andExpect(jsonPath("$.[*].priceOneAdultOneChild").value(hasItem(DEFAULT_PRICE_ONE_ADULT_ONE_CHILD.intValue())))
            .andExpect(jsonPath("$.[*].priceTwoAdultsOneChild").value(hasItem(DEFAULT_PRICE_TWO_ADULTS_ONE_CHILD.intValue())))
            .andExpect(jsonPath("$.[*].priceOneAdultTwoChildren").value(hasItem(DEFAULT_PRICE_ONE_ADULT_TWO_CHILDREN.intValue())));
    }
    
    @SuppressWarnings({"unchecked"})
    public void getAllRoomsWithEagerRelationshipsIsEnabled() throws Exception {
        RoomResource roomResource = new RoomResource(roomServiceMock);
        when(roomServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        MockMvc restRoomMockMvc = MockMvcBuilders.standaloneSetup(roomResource)
            .setCustomArgumentResolvers(pageableArgumentResolver)
            .setControllerAdvice(exceptionTranslator)
            .setConversionService(createFormattingConversionService())
            .setMessageConverters(jacksonMessageConverter).build();

        restRoomMockMvc.perform(get("/api/rooms?eagerload=true"))
        .andExpect(status().isOk());

        verify(roomServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({"unchecked"})
    public void getAllRoomsWithEagerRelationshipsIsNotEnabled() throws Exception {
        RoomResource roomResource = new RoomResource(roomServiceMock);
            when(roomServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));
            MockMvc restRoomMockMvc = MockMvcBuilders.standaloneSetup(roomResource)
            .setCustomArgumentResolvers(pageableArgumentResolver)
            .setControllerAdvice(exceptionTranslator)
            .setConversionService(createFormattingConversionService())
            .setMessageConverters(jacksonMessageConverter).build();

        restRoomMockMvc.perform(get("/api/rooms?eagerload=true"))
        .andExpect(status().isOk());

            verify(roomServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @Test
    @Transactional
    public void getRoom() throws Exception {
        // Initialize the database
        roomRepository.saveAndFlush(room);

        // Get the room
        restRoomMockMvc.perform(get("/api/rooms/{id}", room.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_UTF8_VALUE))
            .andExpect(jsonPath("$.id").value(room.getId().intValue()))
            .andExpect(jsonPath("$.number").value(DEFAULT_NUMBER))
            .andExpect(jsonPath("$.maxCapacity").value(DEFAULT_MAX_CAPACITY))
            .andExpect(jsonPath("$.priceOneAdult").value(DEFAULT_PRICE_ONE_ADULT.intValue()))
            .andExpect(jsonPath("$.priceTwoAdults").value(DEFAULT_PRICE_TWO_ADULTS.intValue()))
            .andExpect(jsonPath("$.priceThreeAdults").value(DEFAULT_PRICE_THREE_ADULTS.intValue()))
            .andExpect(jsonPath("$.priceOneAdultOneChild").value(DEFAULT_PRICE_ONE_ADULT_ONE_CHILD.intValue()))
            .andExpect(jsonPath("$.priceTwoAdultsOneChild").value(DEFAULT_PRICE_TWO_ADULTS_ONE_CHILD.intValue()))
            .andExpect(jsonPath("$.priceOneAdultTwoChildren").value(DEFAULT_PRICE_ONE_ADULT_TWO_CHILDREN.intValue()));
    }

    @Test
    @Transactional
    public void getNonExistingRoom() throws Exception {
        // Get the room
        restRoomMockMvc.perform(get("/api/rooms/{id}", Long.MAX_VALUE))
            .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    public void updateRoom() throws Exception {
        // Initialize the database
        roomRepository.saveAndFlush(room);

        int databaseSizeBeforeUpdate = roomRepository.findAll().size();

        // Update the room
        Room updatedRoom = roomRepository.findById(room.getId()).get();
        // Disconnect from session so that the updates on updatedRoom are not directly saved in db
        em.detach(updatedRoom);
        updatedRoom
            .number(UPDATED_NUMBER)
            .maxCapacity(UPDATED_MAX_CAPACITY)
            .priceOneAdult(UPDATED_PRICE_ONE_ADULT)
            .priceTwoAdults(UPDATED_PRICE_TWO_ADULTS)
            .priceThreeAdults(UPDATED_PRICE_THREE_ADULTS)
            .priceOneAdultOneChild(UPDATED_PRICE_ONE_ADULT_ONE_CHILD)
            .priceTwoAdultsOneChild(UPDATED_PRICE_TWO_ADULTS_ONE_CHILD)
            .priceOneAdultTwoChildren(UPDATED_PRICE_ONE_ADULT_TWO_CHILDREN);
        RoomDTO roomDTO = roomMapper.toDto(updatedRoom);

        restRoomMockMvc.perform(put("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isOk());

        // Validate the Room in the database
        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeUpdate);
        Room testRoom = roomList.get(roomList.size() - 1);
        assertThat(testRoom.getNumber()).isEqualTo(UPDATED_NUMBER);
        assertThat(testRoom.getMaxCapacity()).isEqualTo(UPDATED_MAX_CAPACITY);
        assertThat(testRoom.getPriceOneAdult()).isEqualTo(UPDATED_PRICE_ONE_ADULT);
        assertThat(testRoom.getPriceTwoAdults()).isEqualTo(UPDATED_PRICE_TWO_ADULTS);
        assertThat(testRoom.getPriceThreeAdults()).isEqualTo(UPDATED_PRICE_THREE_ADULTS);
        assertThat(testRoom.getPriceOneAdultOneChild()).isEqualTo(UPDATED_PRICE_ONE_ADULT_ONE_CHILD);
        assertThat(testRoom.getPriceTwoAdultsOneChild()).isEqualTo(UPDATED_PRICE_TWO_ADULTS_ONE_CHILD);
        assertThat(testRoom.getPriceOneAdultTwoChildren()).isEqualTo(UPDATED_PRICE_ONE_ADULT_TWO_CHILDREN);
    }

    @Test
    @Transactional
    public void updateNonExistingRoom() throws Exception {
        int databaseSizeBeforeUpdate = roomRepository.findAll().size();

        // Create the Room
        RoomDTO roomDTO = roomMapper.toDto(room);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRoomMockMvc.perform(put("/api/rooms")
            .contentType(TestUtil.APPLICATION_JSON_UTF8)
            .content(TestUtil.convertObjectToJsonBytes(roomDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Room in the database
        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    public void deleteRoom() throws Exception {
        // Initialize the database
        roomRepository.saveAndFlush(room);

        int databaseSizeBeforeDelete = roomRepository.findAll().size();

        // Delete the room
        restRoomMockMvc.perform(delete("/api/rooms/{id}", room.getId())
            .accept(TestUtil.APPLICATION_JSON_UTF8))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        List<Room> roomList = roomRepository.findAll();
        assertThat(roomList).hasSize(databaseSizeBeforeDelete - 1);
    }

    @Test
    @Transactional
    public void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Room.class);
        Room room1 = new Room();
        room1.setId(1L);
        Room room2 = new Room();
        room2.setId(room1.getId());
        assertThat(room1).isEqualTo(room2);
        room2.setId(2L);
        assertThat(room1).isNotEqualTo(room2);
        room1.setId(null);
        assertThat(room1).isNotEqualTo(room2);
    }

    @Test
    @Transactional
    public void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(RoomDTO.class);
        RoomDTO roomDTO1 = new RoomDTO();
        roomDTO1.setId(1L);
        RoomDTO roomDTO2 = new RoomDTO();
        assertThat(roomDTO1).isNotEqualTo(roomDTO2);
        roomDTO2.setId(roomDTO1.getId());
        assertThat(roomDTO1).isEqualTo(roomDTO2);
        roomDTO2.setId(2L);
        assertThat(roomDTO1).isNotEqualTo(roomDTO2);
        roomDTO1.setId(null);
        assertThat(roomDTO1).isNotEqualTo(roomDTO2);
    }

    @Test
    @Transactional
    public void testEntityFromId() {
        assertThat(roomMapper.fromId(42L).getId()).isEqualTo(42);
        assertThat(roomMapper.fromId(null)).isNull();
    }
}
