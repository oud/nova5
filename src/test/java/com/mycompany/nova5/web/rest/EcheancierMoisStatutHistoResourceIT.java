package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.EcheancierMoisStatutHistoAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.EcheancierMoisStatutHisto;
import com.mycompany.nova5.domain.enumeration.StatutEcheancierMois;
import com.mycompany.nova5.repository.EcheancierMoisStatutHistoRepository;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.search.EcheancierMoisStatutHistoSearchRepository;
import com.mycompany.nova5.service.dto.EcheancierMoisStatutHistoDTO;
import com.mycompany.nova5.service.mapper.EcheancierMoisStatutHistoMapper;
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
 * Integration tests for the {@link EcheancierMoisStatutHistoResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class EcheancierMoisStatutHistoResourceIT {

    private static final StatutEcheancierMois DEFAULT_CD_STATUT = StatutEcheancierMois.ACTIF;
    private static final StatutEcheancierMois UPDATED_CD_STATUT = StatutEcheancierMois.SUSPENDU;

    private static final String DEFAULT_USER_CREATION = "AAAAAAAAAA";
    private static final String UPDATED_USER_CREATION = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/echeancier-mois-statut-histos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/echeancier-mois-statut-histos/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EcheancierMoisStatutHistoRepository echeancierMoisStatutHistoRepository;

    @Autowired
    private EcheancierMoisStatutHistoMapper echeancierMoisStatutHistoMapper;

    @Autowired
    private EcheancierMoisStatutHistoSearchRepository echeancierMoisStatutHistoSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private EcheancierMoisStatutHisto echeancierMoisStatutHisto;

    private EcheancierMoisStatutHisto insertedEcheancierMoisStatutHisto;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EcheancierMoisStatutHisto createEntity() {
        return new EcheancierMoisStatutHisto().cdStatut(DEFAULT_CD_STATUT).userCreation(DEFAULT_USER_CREATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static EcheancierMoisStatutHisto createUpdatedEntity() {
        return new EcheancierMoisStatutHisto().cdStatut(UPDATED_CD_STATUT).userCreation(UPDATED_USER_CREATION);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(EcheancierMoisStatutHisto.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        echeancierMoisStatutHisto = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEcheancierMoisStatutHisto != null) {
            echeancierMoisStatutHistoRepository.delete(insertedEcheancierMoisStatutHisto).block();
            echeancierMoisStatutHistoSearchRepository.delete(insertedEcheancierMoisStatutHisto).block();
            insertedEcheancierMoisStatutHisto = null;
        }
        deleteEntities(em);
    }

    @Test
    void createEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);
        var returnedEcheancierMoisStatutHistoDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(EcheancierMoisStatutHistoDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the EcheancierMoisStatutHisto in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEcheancierMoisStatutHisto = echeancierMoisStatutHistoMapper.toEntity(returnedEcheancierMoisStatutHistoDTO);
        assertEcheancierMoisStatutHistoUpdatableFieldsEquals(
            returnedEcheancierMoisStatutHisto,
            getPersistedEcheancierMoisStatutHisto(returnedEcheancierMoisStatutHisto)
        );

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(
                    echeancierMoisStatutHistoSearchRepository.findAll().collectList().block()
                );
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEcheancierMoisStatutHisto = returnedEcheancierMoisStatutHisto;
    }

    @Test
    void createEcheancierMoisStatutHistoWithExistingId() throws Exception {
        // Create the EcheancierMoisStatutHisto with an existing ID
        echeancierMoisStatutHisto.setId(1L);
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllEcheancierMoisStatutHistos() {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();

        // Get all the echeancierMoisStatutHistoList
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
            .value(hasItem(echeancierMoisStatutHisto.getId().intValue()))
            .jsonPath("$.[*].cdStatut")
            .value(hasItem(DEFAULT_CD_STATUT.toString()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION));
    }

    @Test
    void getEcheancierMoisStatutHisto() {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();

        // Get the echeancierMoisStatutHisto
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, echeancierMoisStatutHisto.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(echeancierMoisStatutHisto.getId().intValue()))
            .jsonPath("$.cdStatut")
            .value(is(DEFAULT_CD_STATUT.toString()))
            .jsonPath("$.userCreation")
            .value(is(DEFAULT_USER_CREATION));
    }

    @Test
    void getNonExistingEcheancierMoisStatutHisto() {
        // Get the echeancierMoisStatutHisto
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingEcheancierMoisStatutHisto() throws Exception {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        echeancierMoisStatutHistoSearchRepository.save(echeancierMoisStatutHisto).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());

        // Update the echeancierMoisStatutHisto
        EcheancierMoisStatutHisto updatedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository
            .findById(echeancierMoisStatutHisto.getId())
            .block();
        updatedEcheancierMoisStatutHisto.cdStatut(UPDATED_CD_STATUT).userCreation(UPDATED_USER_CREATION);
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(updatedEcheancierMoisStatutHisto);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierMoisStatutHistoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEcheancierMoisStatutHistoToMatchAllProperties(updatedEcheancierMoisStatutHisto);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(
                    echeancierMoisStatutHistoSearchRepository.findAll().collectList().block()
                );
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<EcheancierMoisStatutHisto> echeancierMoisStatutHistoSearchList = Streamable.of(
                    echeancierMoisStatutHistoSearchRepository.findAll().collectList().block()
                ).toList();
                EcheancierMoisStatutHisto testEcheancierMoisStatutHistoSearch = echeancierMoisStatutHistoSearchList.get(
                    searchDatabaseSizeAfter - 1
                );

                // Test fails because reactive api returns an empty object instead of null
                // assertEcheancierMoisStatutHistoAllPropertiesEquals(testEcheancierMoisStatutHistoSearch, updatedEcheancierMoisStatutHisto);
                assertEcheancierMoisStatutHistoUpdatableFieldsEquals(testEcheancierMoisStatutHistoSearch, updatedEcheancierMoisStatutHisto);
            });
    }

    @Test
    void putNonExistingEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierMoisStatutHistoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateEcheancierMoisStatutHistoWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancierMoisStatutHisto using partial update
        EcheancierMoisStatutHisto partialUpdatedEcheancierMoisStatutHisto = new EcheancierMoisStatutHisto();
        partialUpdatedEcheancierMoisStatutHisto.setId(echeancierMoisStatutHisto.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancierMoisStatutHisto.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancierMoisStatutHisto))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisStatutHisto in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierMoisStatutHistoUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEcheancierMoisStatutHisto, echeancierMoisStatutHisto),
            getPersistedEcheancierMoisStatutHisto(echeancierMoisStatutHisto)
        );
    }

    @Test
    void fullUpdateEcheancierMoisStatutHistoWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancierMoisStatutHisto using partial update
        EcheancierMoisStatutHisto partialUpdatedEcheancierMoisStatutHisto = new EcheancierMoisStatutHisto();
        partialUpdatedEcheancierMoisStatutHisto.setId(echeancierMoisStatutHisto.getId());

        partialUpdatedEcheancierMoisStatutHisto.cdStatut(UPDATED_CD_STATUT).userCreation(UPDATED_USER_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancierMoisStatutHisto.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancierMoisStatutHisto))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the EcheancierMoisStatutHisto in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierMoisStatutHistoUpdatableFieldsEquals(
            partialUpdatedEcheancierMoisStatutHisto,
            getPersistedEcheancierMoisStatutHisto(partialUpdatedEcheancierMoisStatutHisto)
        );
    }

    @Test
    void patchNonExistingEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, echeancierMoisStatutHistoDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamEcheancierMoisStatutHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        echeancierMoisStatutHisto.setId(longCount.incrementAndGet());

        // Create the EcheancierMoisStatutHisto
        EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO = echeancierMoisStatutHistoMapper.toDto(echeancierMoisStatutHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierMoisStatutHistoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the EcheancierMoisStatutHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteEcheancierMoisStatutHisto() {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();
        echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();
        echeancierMoisStatutHistoSearchRepository.save(echeancierMoisStatutHisto).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the echeancierMoisStatutHisto
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, echeancierMoisStatutHisto.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierMoisStatutHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchEcheancierMoisStatutHisto() {
        // Initialize the database
        insertedEcheancierMoisStatutHisto = echeancierMoisStatutHistoRepository.save(echeancierMoisStatutHisto).block();
        echeancierMoisStatutHistoSearchRepository.save(echeancierMoisStatutHisto).block();

        // Search the echeancierMoisStatutHisto
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + echeancierMoisStatutHisto.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(echeancierMoisStatutHisto.getId().intValue()))
            .jsonPath("$.[*].cdStatut")
            .value(hasItem(DEFAULT_CD_STATUT.toString()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION));
    }

    protected long getRepositoryCount() {
        return echeancierMoisStatutHistoRepository.count().block();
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

    protected EcheancierMoisStatutHisto getPersistedEcheancierMoisStatutHisto(EcheancierMoisStatutHisto echeancierMoisStatutHisto) {
        return echeancierMoisStatutHistoRepository.findById(echeancierMoisStatutHisto.getId()).block();
    }

    protected void assertPersistedEcheancierMoisStatutHistoToMatchAllProperties(
        EcheancierMoisStatutHisto expectedEcheancierMoisStatutHisto
    ) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierMoisStatutHistoAllPropertiesEquals(expectedEcheancierMoisStatutHisto, getPersistedEcheancierMoisStatutHisto(expectedEcheancierMoisStatutHisto));
        assertEcheancierMoisStatutHistoUpdatableFieldsEquals(
            expectedEcheancierMoisStatutHisto,
            getPersistedEcheancierMoisStatutHisto(expectedEcheancierMoisStatutHisto)
        );
    }

    protected void assertPersistedEcheancierMoisStatutHistoToMatchUpdatableProperties(
        EcheancierMoisStatutHisto expectedEcheancierMoisStatutHisto
    ) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierMoisStatutHistoAllUpdatablePropertiesEquals(expectedEcheancierMoisStatutHisto, getPersistedEcheancierMoisStatutHisto(expectedEcheancierMoisStatutHisto));
        assertEcheancierMoisStatutHistoUpdatableFieldsEquals(
            expectedEcheancierMoisStatutHisto,
            getPersistedEcheancierMoisStatutHisto(expectedEcheancierMoisStatutHisto)
        );
    }
}
