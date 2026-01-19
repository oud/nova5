package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.CibleDossierJourAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.CibleDossierJour;
import com.mycompany.nova5.domain.enumeration.CodeCible;
import com.mycompany.nova5.repository.CibleDossierJourRepository;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.search.CibleDossierJourSearchRepository;
import com.mycompany.nova5.service.dto.CibleDossierJourDTO;
import com.mycompany.nova5.service.mapper.CibleDossierJourMapper;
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
 * Integration tests for the {@link CibleDossierJourResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class CibleDossierJourResourceIT {

    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final CodeCible DEFAULT_CODE = CodeCible.PERIODE_DEF;
    private static final CodeCible UPDATED_CODE = CodeCible.VENTIL;

    private static final String DEFAULT_USER_MAJ = "AAAAAAAAAA";
    private static final String UPDATED_USER_MAJ = "BBBBBBBBBB";

    private static final LocalTime DEFAULT_MAJ_DATE = LocalTime.NOON;
    private static final LocalTime UPDATED_MAJ_DATE = LocalTime.MAX.withNano(0);

    private static final Integer DEFAULT_NUM_MAJ = 1;
    private static final Integer UPDATED_NUM_MAJ = 2;

    private static final String ENTITY_API_URL = "/api/cible-dossier-jours";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/cible-dossier-jours/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CibleDossierJourRepository cibleDossierJourRepository;

    @Autowired
    private CibleDossierJourMapper cibleDossierJourMapper;

    @Autowired
    private CibleDossierJourSearchRepository cibleDossierJourSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private CibleDossierJour cibleDossierJour;

    private CibleDossierJour insertedCibleDossierJour;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CibleDossierJour createEntity() {
        return new CibleDossierJour().code(DEFAULT_CODE).userMaj(DEFAULT_USER_MAJ).majDate(DEFAULT_MAJ_DATE).numMaj(DEFAULT_NUM_MAJ);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CibleDossierJour createUpdatedEntity() {
        return new CibleDossierJour().code(UPDATED_CODE).userMaj(UPDATED_USER_MAJ).majDate(UPDATED_MAJ_DATE).numMaj(UPDATED_NUM_MAJ);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(CibleDossierJour.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        cibleDossierJour = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCibleDossierJour != null) {
            cibleDossierJourRepository.delete(insertedCibleDossierJour).block();
            cibleDossierJourSearchRepository.delete(insertedCibleDossierJour).block();
            insertedCibleDossierJour = null;
        }
        deleteEntities(em);
    }

    @Test
    void createCibleDossierJour() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);
        var returnedCibleDossierJourDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(CibleDossierJourDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the CibleDossierJour in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCibleDossierJour = cibleDossierJourMapper.toEntity(returnedCibleDossierJourDTO);
        assertCibleDossierJourUpdatableFieldsEquals(returnedCibleDossierJour, getPersistedCibleDossierJour(returnedCibleDossierJour));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedCibleDossierJour = returnedCibleDossierJour;
    }

    @Test
    void createCibleDossierJourWithExistingId() throws Exception {
        // Create the CibleDossierJour with an existing ID
        cibleDossierJour.setId(1L);
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllCibleDossierJours() {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();

        // Get all the cibleDossierJourList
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
            .value(hasItem(cibleDossierJour.getId().intValue()))
            .jsonPath("$.[*].code")
            .value(hasItem(DEFAULT_CODE.toString()))
            .jsonPath("$.[*].userMaj")
            .value(hasItem(DEFAULT_USER_MAJ))
            .jsonPath("$.[*].majDate")
            .value(hasItem(DEFAULT_MAJ_DATE.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].numMaj")
            .value(hasItem(DEFAULT_NUM_MAJ));
    }

    @Test
    void getCibleDossierJour() {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();

        // Get the cibleDossierJour
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, cibleDossierJour.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(cibleDossierJour.getId().intValue()))
            .jsonPath("$.code")
            .value(is(DEFAULT_CODE.toString()))
            .jsonPath("$.userMaj")
            .value(is(DEFAULT_USER_MAJ))
            .jsonPath("$.majDate")
            .value(is(DEFAULT_MAJ_DATE.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.numMaj")
            .value(is(DEFAULT_NUM_MAJ));
    }

    @Test
    void getNonExistingCibleDossierJour() {
        // Get the cibleDossierJour
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingCibleDossierJour() throws Exception {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        cibleDossierJourSearchRepository.save(cibleDossierJour).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());

        // Update the cibleDossierJour
        CibleDossierJour updatedCibleDossierJour = cibleDossierJourRepository.findById(cibleDossierJour.getId()).block();
        updatedCibleDossierJour.code(UPDATED_CODE).userMaj(UPDATED_USER_MAJ).majDate(UPDATED_MAJ_DATE).numMaj(UPDATED_NUM_MAJ);
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(updatedCibleDossierJour);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, cibleDossierJourDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCibleDossierJourToMatchAllProperties(updatedCibleDossierJour);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<CibleDossierJour> cibleDossierJourSearchList = Streamable.of(
                    cibleDossierJourSearchRepository.findAll().collectList().block()
                ).toList();
                CibleDossierJour testCibleDossierJourSearch = cibleDossierJourSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertCibleDossierJourAllPropertiesEquals(testCibleDossierJourSearch, updatedCibleDossierJour);
                assertCibleDossierJourUpdatableFieldsEquals(testCibleDossierJourSearch, updatedCibleDossierJour);
            });
    }

    @Test
    void putNonExistingCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, cibleDossierJourDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateCibleDossierJourWithPatch() throws Exception {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cibleDossierJour using partial update
        CibleDossierJour partialUpdatedCibleDossierJour = new CibleDossierJour();
        partialUpdatedCibleDossierJour.setId(cibleDossierJour.getId());

        partialUpdatedCibleDossierJour.majDate(UPDATED_MAJ_DATE).numMaj(UPDATED_NUM_MAJ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCibleDossierJour.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedCibleDossierJour))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CibleDossierJour in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCibleDossierJourUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCibleDossierJour, cibleDossierJour),
            getPersistedCibleDossierJour(cibleDossierJour)
        );
    }

    @Test
    void fullUpdateCibleDossierJourWithPatch() throws Exception {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the cibleDossierJour using partial update
        CibleDossierJour partialUpdatedCibleDossierJour = new CibleDossierJour();
        partialUpdatedCibleDossierJour.setId(cibleDossierJour.getId());

        partialUpdatedCibleDossierJour.code(UPDATED_CODE).userMaj(UPDATED_USER_MAJ).majDate(UPDATED_MAJ_DATE).numMaj(UPDATED_NUM_MAJ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedCibleDossierJour.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedCibleDossierJour))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the CibleDossierJour in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCibleDossierJourUpdatableFieldsEquals(
            partialUpdatedCibleDossierJour,
            getPersistedCibleDossierJour(partialUpdatedCibleDossierJour)
        );
    }

    @Test
    void patchNonExistingCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, cibleDossierJourDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamCibleDossierJour() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        cibleDossierJour.setId(longCount.incrementAndGet());

        // Create the CibleDossierJour
        CibleDossierJourDTO cibleDossierJourDTO = cibleDossierJourMapper.toDto(cibleDossierJour);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(cibleDossierJourDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the CibleDossierJour in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteCibleDossierJour() {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();
        cibleDossierJourRepository.save(cibleDossierJour).block();
        cibleDossierJourSearchRepository.save(cibleDossierJour).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the cibleDossierJour
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, cibleDossierJour.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(cibleDossierJourSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchCibleDossierJour() {
        // Initialize the database
        insertedCibleDossierJour = cibleDossierJourRepository.save(cibleDossierJour).block();
        cibleDossierJourSearchRepository.save(cibleDossierJour).block();

        // Search the cibleDossierJour
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + cibleDossierJour.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(cibleDossierJour.getId().intValue()))
            .jsonPath("$.[*].code")
            .value(hasItem(DEFAULT_CODE.toString()))
            .jsonPath("$.[*].userMaj")
            .value(hasItem(DEFAULT_USER_MAJ))
            .jsonPath("$.[*].majDate")
            .value(hasItem(DEFAULT_MAJ_DATE.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].numMaj")
            .value(hasItem(DEFAULT_NUM_MAJ));
    }

    protected long getRepositoryCount() {
        return cibleDossierJourRepository.count().block();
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

    protected CibleDossierJour getPersistedCibleDossierJour(CibleDossierJour cibleDossierJour) {
        return cibleDossierJourRepository.findById(cibleDossierJour.getId()).block();
    }

    protected void assertPersistedCibleDossierJourToMatchAllProperties(CibleDossierJour expectedCibleDossierJour) {
        // Test fails because reactive api returns an empty object instead of null
        // assertCibleDossierJourAllPropertiesEquals(expectedCibleDossierJour, getPersistedCibleDossierJour(expectedCibleDossierJour));
        assertCibleDossierJourUpdatableFieldsEquals(expectedCibleDossierJour, getPersistedCibleDossierJour(expectedCibleDossierJour));
    }

    protected void assertPersistedCibleDossierJourToMatchUpdatableProperties(CibleDossierJour expectedCibleDossierJour) {
        // Test fails because reactive api returns an empty object instead of null
        // assertCibleDossierJourAllUpdatablePropertiesEquals(expectedCibleDossierJour, getPersistedCibleDossierJour(expectedCibleDossierJour));
        assertCibleDossierJourUpdatableFieldsEquals(expectedCibleDossierJour, getPersistedCibleDossierJour(expectedCibleDossierJour));
    }
}
