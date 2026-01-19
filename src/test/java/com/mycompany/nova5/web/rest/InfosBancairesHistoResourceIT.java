package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.InfosBancairesHistoAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.InfosBancairesHisto;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.InfosBancairesHistoRepository;
import com.mycompany.nova5.repository.search.InfosBancairesHistoSearchRepository;
import com.mycompany.nova5.service.dto.InfosBancairesHistoDTO;
import com.mycompany.nova5.service.mapper.InfosBancairesHistoMapper;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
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
 * Integration tests for the {@link InfosBancairesHistoResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class InfosBancairesHistoResourceIT {

    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final String DEFAULT_TITULAIRE_COMPTE_DEBITE = "AAAAAAAAAA";
    private static final String UPDATED_TITULAIRE_COMPTE_DEBITE = "BBBBBBBBBB";

    private static final String DEFAULT_BIC = "AAAAAAAAAA";
    private static final String UPDATED_BIC = "BBBBBBBBBB";

    private static final String DEFAULT_IBAN = "AAAAAAAAAA";
    private static final String UPDATED_IBAN = "BBBBBBBBBB";

    private static final String DEFAULT_RUM_SEPA = "AAAAAAAAAA";
    private static final String UPDATED_RUM_SEPA = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DT_SIGNATURE_SEPA = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DT_SIGNATURE_SEPA = LocalDate.now(ZoneId.systemDefault());

    private static final String DEFAULT_USER_CREATION = "AAAAAAAAAA";
    private static final String UPDATED_USER_CREATION = "BBBBBBBBBB";

    private static final LocalTime DEFAULT_TIME_CREATION = LocalTime.NOON;
    private static final LocalTime UPDATED_TIME_CREATION = LocalTime.MAX.withNano(0);

    private static final String ENTITY_API_URL = "/api/infos-bancaires-histos";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/infos-bancaires-histos/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private InfosBancairesHistoRepository infosBancairesHistoRepository;

    @Autowired
    private InfosBancairesHistoMapper infosBancairesHistoMapper;

    @Autowired
    private InfosBancairesHistoSearchRepository infosBancairesHistoSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private InfosBancairesHisto infosBancairesHisto;

    private InfosBancairesHisto insertedInfosBancairesHisto;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InfosBancairesHisto createEntity() {
        return new InfosBancairesHisto()
            .titulaireCompteDebite(DEFAULT_TITULAIRE_COMPTE_DEBITE)
            .bic(DEFAULT_BIC)
            .iban(DEFAULT_IBAN)
            .rumSepa(DEFAULT_RUM_SEPA)
            .dtSignatureSepa(DEFAULT_DT_SIGNATURE_SEPA)
            .userCreation(DEFAULT_USER_CREATION)
            .timeCreation(DEFAULT_TIME_CREATION);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static InfosBancairesHisto createUpdatedEntity() {
        return new InfosBancairesHisto()
            .titulaireCompteDebite(UPDATED_TITULAIRE_COMPTE_DEBITE)
            .bic(UPDATED_BIC)
            .iban(UPDATED_IBAN)
            .rumSepa(UPDATED_RUM_SEPA)
            .dtSignatureSepa(UPDATED_DT_SIGNATURE_SEPA)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(InfosBancairesHisto.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        infosBancairesHisto = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedInfosBancairesHisto != null) {
            infosBancairesHistoRepository.delete(insertedInfosBancairesHisto).block();
            infosBancairesHistoSearchRepository.delete(insertedInfosBancairesHisto).block();
            insertedInfosBancairesHisto = null;
        }
        deleteEntities(em);
    }

    @Test
    void createInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);
        var returnedInfosBancairesHistoDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(InfosBancairesHistoDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the InfosBancairesHisto in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedInfosBancairesHisto = infosBancairesHistoMapper.toEntity(returnedInfosBancairesHistoDTO);
        assertInfosBancairesHistoUpdatableFieldsEquals(
            returnedInfosBancairesHisto,
            getPersistedInfosBancairesHisto(returnedInfosBancairesHisto)
        );

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedInfosBancairesHisto = returnedInfosBancairesHisto;
    }

    @Test
    void createInfosBancairesHistoWithExistingId() throws Exception {
        // Create the InfosBancairesHisto with an existing ID
        infosBancairesHisto.setId(1L);
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllInfosBancairesHistos() {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();

        // Get all the infosBancairesHistoList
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
            .value(hasItem(infosBancairesHisto.getId().intValue()))
            .jsonPath("$.[*].titulaireCompteDebite")
            .value(hasItem(DEFAULT_TITULAIRE_COMPTE_DEBITE))
            .jsonPath("$.[*].bic")
            .value(hasItem(DEFAULT_BIC))
            .jsonPath("$.[*].iban")
            .value(hasItem(DEFAULT_IBAN))
            .jsonPath("$.[*].rumSepa")
            .value(hasItem(DEFAULT_RUM_SEPA))
            .jsonPath("$.[*].dtSignatureSepa")
            .value(hasItem(DEFAULT_DT_SIGNATURE_SEPA.toString()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getInfosBancairesHisto() {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();

        // Get the infosBancairesHisto
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, infosBancairesHisto.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(infosBancairesHisto.getId().intValue()))
            .jsonPath("$.titulaireCompteDebite")
            .value(is(DEFAULT_TITULAIRE_COMPTE_DEBITE))
            .jsonPath("$.bic")
            .value(is(DEFAULT_BIC))
            .jsonPath("$.iban")
            .value(is(DEFAULT_IBAN))
            .jsonPath("$.rumSepa")
            .value(is(DEFAULT_RUM_SEPA))
            .jsonPath("$.dtSignatureSepa")
            .value(is(DEFAULT_DT_SIGNATURE_SEPA.toString()))
            .jsonPath("$.userCreation")
            .value(is(DEFAULT_USER_CREATION))
            .jsonPath("$.timeCreation")
            .value(is(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    @Test
    void getNonExistingInfosBancairesHisto() {
        // Get the infosBancairesHisto
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingInfosBancairesHisto() throws Exception {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        infosBancairesHistoSearchRepository.save(infosBancairesHisto).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());

        // Update the infosBancairesHisto
        InfosBancairesHisto updatedInfosBancairesHisto = infosBancairesHistoRepository.findById(infosBancairesHisto.getId()).block();
        updatedInfosBancairesHisto
            .titulaireCompteDebite(UPDATED_TITULAIRE_COMPTE_DEBITE)
            .bic(UPDATED_BIC)
            .iban(UPDATED_IBAN)
            .rumSepa(UPDATED_RUM_SEPA)
            .dtSignatureSepa(UPDATED_DT_SIGNATURE_SEPA)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(updatedInfosBancairesHisto);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, infosBancairesHistoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedInfosBancairesHistoToMatchAllProperties(updatedInfosBancairesHisto);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<InfosBancairesHisto> infosBancairesHistoSearchList = Streamable.of(
                    infosBancairesHistoSearchRepository.findAll().collectList().block()
                ).toList();
                InfosBancairesHisto testInfosBancairesHistoSearch = infosBancairesHistoSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertInfosBancairesHistoAllPropertiesEquals(testInfosBancairesHistoSearch, updatedInfosBancairesHisto);
                assertInfosBancairesHistoUpdatableFieldsEquals(testInfosBancairesHistoSearch, updatedInfosBancairesHisto);
            });
    }

    @Test
    void putNonExistingInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, infosBancairesHistoDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateInfosBancairesHistoWithPatch() throws Exception {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the infosBancairesHisto using partial update
        InfosBancairesHisto partialUpdatedInfosBancairesHisto = new InfosBancairesHisto();
        partialUpdatedInfosBancairesHisto.setId(infosBancairesHisto.getId());

        partialUpdatedInfosBancairesHisto.userCreation(UPDATED_USER_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedInfosBancairesHisto.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedInfosBancairesHisto))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the InfosBancairesHisto in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInfosBancairesHistoUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedInfosBancairesHisto, infosBancairesHisto),
            getPersistedInfosBancairesHisto(infosBancairesHisto)
        );
    }

    @Test
    void fullUpdateInfosBancairesHistoWithPatch() throws Exception {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the infosBancairesHisto using partial update
        InfosBancairesHisto partialUpdatedInfosBancairesHisto = new InfosBancairesHisto();
        partialUpdatedInfosBancairesHisto.setId(infosBancairesHisto.getId());

        partialUpdatedInfosBancairesHisto
            .titulaireCompteDebite(UPDATED_TITULAIRE_COMPTE_DEBITE)
            .bic(UPDATED_BIC)
            .iban(UPDATED_IBAN)
            .rumSepa(UPDATED_RUM_SEPA)
            .dtSignatureSepa(UPDATED_DT_SIGNATURE_SEPA)
            .userCreation(UPDATED_USER_CREATION)
            .timeCreation(UPDATED_TIME_CREATION);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedInfosBancairesHisto.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedInfosBancairesHisto))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the InfosBancairesHisto in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertInfosBancairesHistoUpdatableFieldsEquals(
            partialUpdatedInfosBancairesHisto,
            getPersistedInfosBancairesHisto(partialUpdatedInfosBancairesHisto)
        );
    }

    @Test
    void patchNonExistingInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, infosBancairesHistoDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamInfosBancairesHisto() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        infosBancairesHisto.setId(longCount.incrementAndGet());

        // Create the InfosBancairesHisto
        InfosBancairesHistoDTO infosBancairesHistoDTO = infosBancairesHistoMapper.toDto(infosBancairesHisto);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(infosBancairesHistoDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the InfosBancairesHisto in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteInfosBancairesHisto() {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();
        infosBancairesHistoRepository.save(infosBancairesHisto).block();
        infosBancairesHistoSearchRepository.save(infosBancairesHisto).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the infosBancairesHisto
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, infosBancairesHisto.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(infosBancairesHistoSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchInfosBancairesHisto() {
        // Initialize the database
        insertedInfosBancairesHisto = infosBancairesHistoRepository.save(infosBancairesHisto).block();
        infosBancairesHistoSearchRepository.save(infosBancairesHisto).block();

        // Search the infosBancairesHisto
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + infosBancairesHisto.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(infosBancairesHisto.getId().intValue()))
            .jsonPath("$.[*].titulaireCompteDebite")
            .value(hasItem(DEFAULT_TITULAIRE_COMPTE_DEBITE))
            .jsonPath("$.[*].bic")
            .value(hasItem(DEFAULT_BIC))
            .jsonPath("$.[*].iban")
            .value(hasItem(DEFAULT_IBAN))
            .jsonPath("$.[*].rumSepa")
            .value(hasItem(DEFAULT_RUM_SEPA))
            .jsonPath("$.[*].dtSignatureSepa")
            .value(hasItem(DEFAULT_DT_SIGNATURE_SEPA.toString()))
            .jsonPath("$.[*].userCreation")
            .value(hasItem(DEFAULT_USER_CREATION))
            .jsonPath("$.[*].timeCreation")
            .value(hasItem(DEFAULT_TIME_CREATION.format(LOCAL_DATE_TIME_FORMAT)));
    }

    protected long getRepositoryCount() {
        return infosBancairesHistoRepository.count().block();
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

    protected InfosBancairesHisto getPersistedInfosBancairesHisto(InfosBancairesHisto infosBancairesHisto) {
        return infosBancairesHistoRepository.findById(infosBancairesHisto.getId()).block();
    }

    protected void assertPersistedInfosBancairesHistoToMatchAllProperties(InfosBancairesHisto expectedInfosBancairesHisto) {
        // Test fails because reactive api returns an empty object instead of null
        // assertInfosBancairesHistoAllPropertiesEquals(expectedInfosBancairesHisto, getPersistedInfosBancairesHisto(expectedInfosBancairesHisto));
        assertInfosBancairesHistoUpdatableFieldsEquals(
            expectedInfosBancairesHisto,
            getPersistedInfosBancairesHisto(expectedInfosBancairesHisto)
        );
    }

    protected void assertPersistedInfosBancairesHistoToMatchUpdatableProperties(InfosBancairesHisto expectedInfosBancairesHisto) {
        // Test fails because reactive api returns an empty object instead of null
        // assertInfosBancairesHistoAllUpdatablePropertiesEquals(expectedInfosBancairesHisto, getPersistedInfosBancairesHisto(expectedInfosBancairesHisto));
        assertInfosBancairesHistoUpdatableFieldsEquals(
            expectedInfosBancairesHisto,
            getPersistedInfosBancairesHisto(expectedInfosBancairesHisto)
        );
    }
}
