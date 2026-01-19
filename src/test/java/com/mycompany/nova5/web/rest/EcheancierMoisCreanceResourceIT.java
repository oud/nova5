package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.EcheancierMoisCreanceAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.nova5.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.EcheancierMoisCreance;
import com.mycompany.nova5.repository.EcheancierMoisCreanceRepository;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.search.EcheancierMoisCreanceSearchRepository;
import com.mycompany.nova5.service.dto.EcheancierMoisCreanceDTO;
import com.mycompany.nova5.service.mapper.EcheancierMoisCreanceMapper;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.assertj.core.util.IterableUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.data.util.Streamable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Integration tests for the {@link EcheancierMoisCreanceResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class EcheancierMoisCreanceResourceIT {

    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final BigDecimal DEFAULT_MONTANT_ATTENDU = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT_ATTENDU = new BigDecimal(2);

    private static final String DEFAULT_USER_CREATION = "AAAAAAAAAA";
    private static final String UPDATED_USER_CREATION = "BBBBBBBBBB";

    private static final LocalTime DEFAULT_TIME_CREATION = LocalTime.NOON;
    private static final LocalTime UPDATED_TIME_CREATION = LocalTime.MAX.withNano(0);

    private static final String ENTITY_API_URL = "/api/echeancier-mois-creances";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/echeancier-mois-creances/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EcheancierMoisCreanceRepository echeancierMoisCreanceRepository;

    @Autowired
    private EcheancierMoisCreanceMapper echeancierMoisCreanceMapper;

    @Autowired
    private EcheancierMoisCreanceSearchRepository echeancierMoisCreanceSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private EcheancierMoisCreance echeancierMoisCreance;

    private EcheancierMoisCreance insertedEcheancierMoisCreance;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EcheancierMoisCreance createEntity() {
        return new EcheancierMoisCreance()
            .montantAttendu(DEFAULT_MONTANT_ATTENDU)
            .userCreation(DEFAULT_USER_CREATION)
            .timeCreation(DEFAULT_TIME_CREATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EcheancierMoisCreance createUpdatedEntity() {
        return new EcheancierMoisCreance()
            .montantAttendu(UPDATED_MONTANT_ATTENDU)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(EcheancierMoisCreance.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        echeancierMoisCreance = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEcheancierMoisCreance != null) {
            echeancierMoisCreanceRepository.delete(insertedEcheancierMoisCreance).block();
            echeancierMoisCreanceSearchRepository.delete(insertedEcheancierMoisCreance).block();
            insertedEcheancierMoisCreance = null;
        }
        deleteEntities(em);
    }

    @Test
    void createEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);
        var returnedEcheancierMoisCreanceDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(EcheancierMoisCreanceDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the EcheancierMoisCreance in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEcheancierMoisCreance = echeancierMoisCreanceMapper.toEntity(returnedEcheancierMoisCreanceDTO);
        assertEcheancierMoisCreanceUpdatableFieldsEquals(
            returnedEcheancierMoisCreance,
            getPersistedEcheancierMoisCreance(returnedEcheancierMoisCreance)
        );

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEcheancierMoisCreance = returnedEcheancierMoisCreance;
    }

    @Test
    void createEcheancierMoisCreanceWithExistingId() throws Exception {
        // Create the EcheancierMoisCreance with an existing ID
        echeancierMoisCreance.setId(1L);
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllEcheancierMoisCreances() {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();

        // Get all the echeancierMoisCreanceList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(echeancierMoisCreance.getId().intValue()))
            .jsonPath("$.[*].montantAttendu")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_ATTENDU)))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getEcheancierMoisCreance() {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();

        // Get the echeancierMoisCreance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, echeancierMoisCreance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(echeancierMoisCreance.getId().intValue()))
            .jsonPath("$.montantAttendu")
            .value(is(sameNumber(DEFAULT_MONTANT_ATTENDU)))
            .jsonPath("$.userCreation")
            .value(is(DEFAULT_USER_CREATION))
            .jsonPath("$.timeCreation")
            .value(is(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getNonExistingEcheancierMoisCreance() {
        // Get the echeancierMoisCreance
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingEcheancierMoisCreance() throws Exception {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        echeancierMoisCreanceSearchRepository.save(echeancierMoisCreance).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());

        // Update the echeancierMoisCreance
        EcheancierMoisCreance updatedEcheancierMoisCreance = echeancierMoisCreanceRepository
            .findById(echeancierMoisCreance.getId())
            .block();
        updatedEcheancierMoisCreance
            .montantAttendu(UPDATED_MONTANT_ATTENDU)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(updatedEcheancierMoisCreance);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierMoisCreanceDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEcheancierMoisCreanceToMatchAllProperties(updatedEcheancierMoisCreance);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<EcheancierMoisCreance> echeancierMoisCreanceSearchList = Streamable.of(
                    echeancierMoisCreanceSearchRepository.findAll().collectList().block()
                ).toList();
                EcheancierMoisCreance testEcheancierMoisCreanceSearch = echeancierMoisCreanceSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertEcheancierMoisCreanceAllPropertiesEquals(testEcheancierMoisCreanceSearch, updatedEcheancierMoisCreance);
                assertEcheancierMoisCreanceUpdatableFieldsEquals(testEcheancierMoisCreanceSearch, updatedEcheancierMoisCreance);
            });
    }

    @Test
    void putNonExistingEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierMoisCreanceDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateEcheancierMoisCreanceWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancierMoisCreance using partial update
        EcheancierMoisCreance partialUpdatedEcheancierMoisCreance = new EcheancierMoisCreance();
        partialUpdatedEcheancierMoisCreance.setId(echeancierMoisCreance.getId());

        partialUpdatedEcheancierMoisCreance
            .montantAttendu(UPDATED_MONTANT_ATTENDU)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancierMoisCreance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancierMoisCreance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisCreance in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierMoisCreanceUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEcheancierMoisCreance, echeancierMoisCreance),
            getPersistedEcheancierMoisCreance(echeancierMoisCreance)
        );
    }

    @Test
    void fullUpdateEcheancierMoisCreanceWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancierMoisCreance using partial update
        EcheancierMoisCreance partialUpdatedEcheancierMoisCreance = new EcheancierMoisCreance();
        partialUpdatedEcheancierMoisCreance.setId(echeancierMoisCreance.getId());

        partialUpdatedEcheancierMoisCreance
            .montantAttendu(UPDATED_MONTANT_ATTENDU)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancierMoisCreance.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancierMoisCreance))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisCreance in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierMoisCreanceUpdatableFieldsEquals(
            partialUpdatedEcheancierMoisCreance,
            getPersistedEcheancierMoisCreance(partialUpdatedEcheancierMoisCreance)
        );
    }

    @Test
    void patchNonExistingEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, echeancierMoisCreanceDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamEcheancierMoisCreance() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        echeancierMoisCreance.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisCreance
        EcheancierMoisCreanceDTO echeancierMoisCreanceDTO = echeancierMoisCreanceMapper.toDto(echeancierMoisCreance);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisCreanceDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EcheancierMoisCreance in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteEcheancierMoisCreance() {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();
        echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();
        echeancierMoisCreanceSearchRepository.save(echeancierMoisCreance).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the echeancierMoisCreance
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, echeancierMoisCreance.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisCreanceSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchEcheancierMoisCreance() {
        // Initialize the database
        insertedEcheancierMoisCreance = echeancierMoisCreanceRepository.save(echeancierMoisCreance).block();
        echeancierMoisCreanceSearchRepository.save(echeancierMoisCreance).block();

        // Search the echeancierMoisCreance
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + echeancierMoisCreance.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(echeancierMoisCreance.getId().intValue()))
            .jsonPath("$.[*].montantAttendu")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_ATTENDU)))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    protected long getRepositoryCount() {
        return echeancierMoisCreanceRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected EcheancierMoisCreance getPersistedEcheancierMoisCreance(EcheancierMoisCreance echeancierMoisCreance) {
        return echeancierMoisCreanceRepository.findById(echeancierMoisCreance.getId()).block();
    }

    protected void assertPersistedEcheancierMoisCreanceToMatchAllProperties(EcheancierMoisCreance expectedEcheancierMoisCreance) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierMoisCreanceAllPropertiesEquals(expectedEcheancierMoisCreance, getPersistedEcheancierMoisCreance(expectedEcheancierMoisCreance));
        assertEcheancierMoisCreanceUpdatableFieldsEquals(
            expectedEcheancierMoisCreance,
            getPersistedEcheancierMoisCreance(expectedEcheancierMoisCreance)
        );
    }

    protected void assertPersistedEcheancierMoisCreanceToMatchUpdatableProperties(EcheancierMoisCreance expectedEcheancierMoisCreance) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierMoisCreanceAllUpdatablePropertiesEquals(expectedEcheancierMoisCreance, getPersistedEcheancierMoisCreance(expectedEcheancierMoisCreance));
        assertEcheancierMoisCreanceUpdatableFieldsEquals(
            expectedEcheancierMoisCreance,
            getPersistedEcheancierMoisCreance(expectedEcheancierMoisCreance)
        );
    }
}
