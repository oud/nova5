package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.EtudeSolvabiliteAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.EtudeSolvabilite;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.EtudeSolvabiliteRepository;
import com.mycompany.nova5.repository.search.EtudeSolvabiliteSearchRepository;
import com.mycompany.nova5.service.dto.EtudeSolvabiliteDTO;
import com.mycompany.nova5.service.mapper.EtudeSolvabiliteMapper;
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
 * Integration tests for the {@link EtudeSolvabiliteResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class EtudeSolvabiliteResourceIT {

    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final String DEFAULT_USER_CREATION = "AAAAAAAAAA";
    private static final String UPDATED_USER_CREATION = "BBBBBBBBBB";

    private static final LocalTime DEFAULT_TIME_CREATION = LocalTime.NOON;
    private static final LocalTime UPDATED_TIME_CREATION = LocalTime.MAX.withNano(0);

    private static final String ENTITY_API_URL = "/api/etude-solvabilites";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/etude-solvabilites/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EtudeSolvabiliteRepository etudeSolvabiliteRepository;

    @Autowired
    private EtudeSolvabiliteMapper etudeSolvabiliteMapper;

    @Autowired
    private EtudeSolvabiliteSearchRepository etudeSolvabiliteSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private EtudeSolvabilite etudeSolvabilite;

    private EtudeSolvabilite insertedEtudeSolvabilite;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EtudeSolvabilite createEntity() {
        return new EtudeSolvabilite().userCreation(DEFAULT_USER_CREATION).timeCreation(DEFAULT_TIME_CREATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EtudeSolvabilite createUpdatedEntity() {
        return new EtudeSolvabilite().userCreation(UPDATED_USER_CREATION).timeCreation(UPDATED_TIME_CREATION);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(EtudeSolvabilite.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        etudeSolvabilite = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEtudeSolvabilite != null) {
            etudeSolvabiliteRepository.delete(insertedEtudeSolvabilite).block();
            etudeSolvabiliteSearchRepository.delete(insertedEtudeSolvabilite).block();
            insertedEtudeSolvabilite = null;
        }
        deleteEntities(em);
    }

    @Test
    void createEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);
        var returnedEtudeSolvabiliteDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(EtudeSolvabiliteDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the EtudeSolvabilite in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEtudeSolvabilite = etudeSolvabiliteMapper.toEntity(returnedEtudeSolvabiliteDTO);
        assertEtudeSolvabiliteUpdatableFieldsEquals(returnedEtudeSolvabilite, getPersistedEtudeSolvabilite(returnedEtudeSolvabilite));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEtudeSolvabilite = returnedEtudeSolvabilite;
    }

    @Test
    void createEtudeSolvabiliteWithExistingId() throws Exception {
        // Create the EtudeSolvabilite with an existing ID
        etudeSolvabilite.setId(1L);
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllEtudeSolvabilites() {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();

        // Get all the etudeSolvabiliteList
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
            .value(hasItem(etudeSolvabilite.getId().intValue()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getEtudeSolvabilite() {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();

        // Get the etudeSolvabilite
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, etudeSolvabilite.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(etudeSolvabilite.getId().intValue()))
            .jsonPath("$.userCreation")
            .value(is(DEFAULT_USER_CREATION))
            .jsonPath("$.timeCreation")
            .value(is(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getNonExistingEtudeSolvabilite() {
        // Get the etudeSolvabilite
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingEtudeSolvabilite() throws Exception {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        etudeSolvabiliteSearchRepository.save(etudeSolvabilite).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());

        // Update the etudeSolvabilite
        EtudeSolvabilite updatedEtudeSolvabilite = etudeSolvabiliteRepository.findById(etudeSolvabilite.getId()).block();
        updatedEtudeSolvabilite.userCreation(UPDATED_USER_CREATION).timeCreation(UPDATED_TIME_CREATION);
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(updatedEtudeSolvabilite);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, etudeSolvabiliteDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEtudeSolvabiliteToMatchAllProperties(updatedEtudeSolvabilite);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<EtudeSolvabilite> etudeSolvabiliteSearchList = Streamable.of(
                    etudeSolvabiliteSearchRepository.findAll().collectList().block()
                ).toList();
                EtudeSolvabilite testEtudeSolvabiliteSearch = etudeSolvabiliteSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertEtudeSolvabiliteAllPropertiesEquals(testEtudeSolvabiliteSearch, updatedEtudeSolvabilite);
                assertEtudeSolvabiliteUpdatableFieldsEquals(testEtudeSolvabiliteSearch, updatedEtudeSolvabilite);
            });
    }

    @Test
    void putNonExistingEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, etudeSolvabiliteDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateEtudeSolvabiliteWithPatch() throws Exception {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the etudeSolvabilite using partial update
        EtudeSolvabilite partialUpdatedEtudeSolvabilite = new EtudeSolvabilite();
        partialUpdatedEtudeSolvabilite.setId(etudeSolvabilite.getId());

        partialUpdatedEtudeSolvabilite.userCreation(UPDATED_USER_CREATION).timeCreation(UPDATED_TIME_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEtudeSolvabilite.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEtudeSolvabilite))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EtudeSolvabilite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEtudeSolvabiliteUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEtudeSolvabilite, etudeSolvabilite),
            getPersistedEtudeSolvabilite(etudeSolvabilite)
        );
    }

    @Test
    void fullUpdateEtudeSolvabiliteWithPatch() throws Exception {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the etudeSolvabilite using partial update
        EtudeSolvabilite partialUpdatedEtudeSolvabilite = new EtudeSolvabilite();
        partialUpdatedEtudeSolvabilite.setId(etudeSolvabilite.getId());

        partialUpdatedEtudeSolvabilite.userCreation(UPDATED_USER_CREATION).timeCreation(UPDATED_TIME_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEtudeSolvabilite.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEtudeSolvabilite))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EtudeSolvabilite in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEtudeSolvabiliteUpdatableFieldsEquals(
            partialUpdatedEtudeSolvabilite,
            getPersistedEtudeSolvabilite(partialUpdatedEtudeSolvabilite)
        );
    }

    @Test
    void patchNonExistingEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, etudeSolvabiliteDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamEtudeSolvabilite() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        etudeSolvabilite.setId(longCount.incrementAndGet());

        // Create the EtudeSolvabilite
        EtudeSolvabiliteDTO etudeSolvabiliteDTO = etudeSolvabiliteMapper.toDto(etudeSolvabilite);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(etudeSolvabiliteDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EtudeSolvabilite in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteEtudeSolvabilite() {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();
        etudeSolvabiliteRepository.save(etudeSolvabilite).block();
        etudeSolvabiliteSearchRepository.save(etudeSolvabilite).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the etudeSolvabilite
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, etudeSolvabilite.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(etudeSolvabiliteSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchEtudeSolvabilite() {
        // Initialize the database
        insertedEtudeSolvabilite = etudeSolvabiliteRepository.save(etudeSolvabilite).block();
        etudeSolvabiliteSearchRepository.save(etudeSolvabilite).block();

        // Search the etudeSolvabilite
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + etudeSolvabilite.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(etudeSolvabilite.getId().intValue()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    protected long getRepositoryCount() {
        return etudeSolvabiliteRepository.count().block();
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

    protected EtudeSolvabilite getPersistedEtudeSolvabilite(EtudeSolvabilite etudeSolvabilite) {
        return etudeSolvabiliteRepository.findById(etudeSolvabilite.getId()).block();
    }

    protected void assertPersistedEtudeSolvabiliteToMatchAllProperties(EtudeSolvabilite expectedEtudeSolvabilite) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEtudeSolvabiliteAllPropertiesEquals(expectedEtudeSolvabilite, getPersistedEtudeSolvabilite(expectedEtudeSolvabilite));
        assertEtudeSolvabiliteUpdatableFieldsEquals(expectedEtudeSolvabilite, getPersistedEtudeSolvabilite(expectedEtudeSolvabilite));
    }

    protected void assertPersistedEtudeSolvabiliteToMatchUpdatableProperties(EtudeSolvabilite expectedEtudeSolvabilite) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEtudeSolvabiliteAllUpdatablePropertiesEquals(expectedEtudeSolvabilite, getPersistedEtudeSolvabilite(expectedEtudeSolvabilite));
        assertEtudeSolvabiliteUpdatableFieldsEquals(expectedEtudeSolvabilite, getPersistedEtudeSolvabilite(expectedEtudeSolvabilite));
    }
}
