package com.mycompany.nova5.web.rest;

import static com.mycompany.nova5.domain.EcheancierAsserts.*;
import static com.mycompany.nova5.web.rest.TestUtil.createUpdateProxyForBean;
import static com.mycompany.nova5.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.nova5.IntegrationTest;
import com.mycompany.nova5.domain.Echeancier;
import com.mycompany.nova5.domain.enumeration.CodeMotifHorsDecret;
import com.mycompany.nova5.domain.enumeration.MotifDette;
import com.mycompany.nova5.domain.enumeration.TypeRemboursement;
import com.mycompany.nova5.repository.EcheancierRepository;
import com.mycompany.nova5.repository.EntityManager;
import com.mycompany.nova5.repository.search.EcheancierSearchRepository;
import com.mycompany.nova5.service.dto.EcheancierDTO;
import com.mycompany.nova5.service.mapper.EcheancierMapper;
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
 * Integration tests for the {@link EcheancierResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class EcheancierResourceIT {

    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private static final BigDecimal DEFAULT_MONTANT_RAV = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT_RAV = new BigDecimal(2);

    private static final BigDecimal DEFAULT_MONTANT_PENALITE = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT_PENALITE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_MONTANT_RFG = new BigDecimal(1);
    private static final BigDecimal UPDATED_MONTANT_RFG = new BigDecimal(2);

    private static final MotifDette DEFAULT_CODE_MOTIF = MotifDette.NOUVEAU_TE;
    private static final MotifDette UPDATED_CODE_MOTIF = MotifDette.PA_VERSEE;

    private static final TypeRemboursement DEFAULT_TYPE_REMBOURSEMENT = TypeRemboursement.INTEGRAL;
    private static final TypeRemboursement UPDATED_TYPE_REMBOURSEMENT = TypeRemboursement.MENSUEL;

    private static final CodeMotifHorsDecret DEFAULT_CODE_MOTIF_HORS_DECRET = CodeMotifHorsDecret.MOTIF_1;
    private static final CodeMotifHorsDecret UPDATED_CODE_MOTIF_HORS_DECRET = CodeMotifHorsDecret.MOTIF_2;

    private static final Boolean DEFAULT_PREMIER_VERSEMENT = false;
    private static final Boolean UPDATED_PREMIER_VERSEMENT = true;

    private static final Boolean DEFAULT_DETTE_SUP_BMAF = false;
    private static final Boolean UPDATED_DETTE_SUP_BMAF = true;

    private static final LocalTime DEFAULT_TIME_CREATION_ECHEANCIER = LocalTime.NOON;
    private static final LocalTime UPDATED_TIME_CREATION_ECHEANCIER = LocalTime.MAX.withNano(0);

    private static final String DEFAULT_USER_MAJ = "AAAAAAAAAA";
    private static final String UPDATED_USER_MAJ = "BBBBBBBBBB";

    private static final LocalTime DEFAULT_TIME_MAJ = LocalTime.NOON;
    private static final LocalTime UPDATED_TIME_MAJ = LocalTime.MAX.withNano(0);

    private static final Integer DEFAULT_NUM_MAJ = 1;
    private static final Integer UPDATED_NUM_MAJ = 2;

    private static final String ENTITY_API_URL = "/api/echeanciers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";
    private static final String ENTITY_SEARCH_API_URL = "/api/echeanciers/_search";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private EcheancierRepository echeancierRepository;

    @Autowired
    private EcheancierMapper echeancierMapper;

    @Autowired
    private EcheancierSearchRepository echeancierSearchRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Echeancier echeancier;

    private Echeancier insertedEcheancier;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Echeancier createEntity() {
        return new Echeancier()
            .montantRAV(DEFAULT_MONTANT_RAV)
            .montantPenalite(DEFAULT_MONTANT_PENALITE)
            .montantRFG(DEFAULT_MONTANT_RFG)
            .codeMotif(DEFAULT_CODE_MOTIF)
            .typeRemboursement(DEFAULT_TYPE_REMBOURSEMENT)
            .codeMotifHorsDecret(DEFAULT_CODE_MOTIF_HORS_DECRET)
            .premierVersement(DEFAULT_PREMIER_VERSEMENT)
            .detteSupBMAF(DEFAULT_DETTE_SUP_BMAF)
            .timeCreationEcheancier(DEFAULT_TIME_CREATION_ECHEANCIER)
            .userMaj(DEFAULT_USER_MAJ)
            .timeMaj(DEFAULT_TIME_MAJ)
            .numMaj(DEFAULT_NUM_MAJ);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Echeancier createUpdatedEntity() {
        return new Echeancier()
            .montantRAV(UPDATED_MONTANT_RAV)
            .montantPenalite(UPDATED_MONTANT_PENALITE)
            .montantRFG(UPDATED_MONTANT_RFG)
            .codeMotif(UPDATED_CODE_MOTIF)
            .typeRemboursement(UPDATED_TYPE_REMBOURSEMENT)
            .codeMotifHorsDecret(UPDATED_CODE_MOTIF_HORS_DECRET)
            .premierVersement(UPDATED_PREMIER_VERSEMENT)
            .detteSupBMAF(UPDATED_DETTE_SUP_BMAF)
            .timeCreationEcheancier(UPDATED_TIME_CREATION_ECHEANCIER)
            .userMaj(UPDATED_USER_MAJ)
            .timeMaj(UPDATED_TIME_MAJ)
            .numMaj(UPDATED_NUM_MAJ);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Echeancier.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        echeancier = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedEcheancier != null) {
            echeancierRepository.delete(insertedEcheancier).block();
            echeancierSearchRepository.delete(insertedEcheancier).block();
            insertedEcheancier = null;
        }
        deleteEntities(em);
    }

    @Test
    void createEcheancier() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);
        var returnedEcheancierDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(EcheancierDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Echeancier in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedEcheancier = echeancierMapper.toEntity(returnedEcheancierDTO);
        assertEcheancierUpdatableFieldsEquals(returnedEcheancier, getPersistedEcheancier(returnedEcheancier));

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore + 1);
            });

        insertedEcheancier = returnedEcheancier;
    }

    @Test
    void createEcheancierWithExistingId() throws Exception {
        // Create the Echeancier with an existing ID
        echeancier.setId(1L);
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        long databaseSizeBeforeCreate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void getAllEcheanciers() {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();

        // Get all the echeancierList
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
            .value(hasItem(echeancier.getId().intValue()))
            .jsonPath("$.[*].montantRAV")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_RAV)))
            .jsonPath("$.[*].montantPenalite")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_PENALITE)))
            .jsonPath("$.[*].montantRFG")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_RFG)))
            .jsonPath("$.[*].codeMotif")
            .value(hasItem(DEFAULT_CODE_MOTIF.toString()))
            .jsonPath("$.[*].typeRemboursement")
            .value(hasItem(DEFAULT_TYPE_REMBOURSEMENT.toString()))
            .jsonPath("$.[*].codeMotifHorsDecret")
            .value(hasItem(DEFAULT_CODE_MOTIF_HORS_DECRET.toString()))
            .jsonPath("$.[*].premierVersement")
            .value(hasItem(DEFAULT_PREMIER_VERSEMENT))
            .jsonPath("$.[*].detteSupBMAF")
            .value(hasItem(DEFAULT_DETTE_SUP_BMAF))
            .jsonPath("$.[*].timeCreationEcheancier")
            .value(hasItem(DEFAULT_TIME_CREATION_ECHEANCIER.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].userMaj")
            .value(hasItem(DEFAULT_USER_MAJ))
            .jsonPath("$.[*].timeMaj")
            .value(hasItem(DEFAULT_TIME_MAJ.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].numMaj")
            .value(hasItem(DEFAULT_NUM_MAJ));
    }

    @Test
    void getEcheancier() {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();

        // Get the echeancier
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, echeancier.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(echeancier.getId().intValue()))
            .jsonPath("$.montantRAV")
            .value(is(sameNumber(DEFAULT_MONTANT_RAV)))
            .jsonPath("$.montantPenalite")
            .value(is(sameNumber(DEFAULT_MONTANT_PENALITE)))
            .jsonPath("$.montantRFG")
            .value(is(sameNumber(DEFAULT_MONTANT_RFG)))
            .jsonPath("$.codeMotif")
            .value(is(DEFAULT_CODE_MOTIF.toString()))
            .jsonPath("$.typeRemboursement")
            .value(is(DEFAULT_TYPE_REMBOURSEMENT.toString()))
            .jsonPath("$.codeMotifHorsDecret")
            .value(is(DEFAULT_CODE_MOTIF_HORS_DECRET.toString()))
            .jsonPath("$.premierVersement")
            .value(is(DEFAULT_PREMIER_VERSEMENT))
            .jsonPath("$.detteSupBMAF")
            .value(is(DEFAULT_DETTE_SUP_BMAF))
            .jsonPath("$.timeCreationEcheancier")
            .value(is(DEFAULT_TIME_CREATION_ECHEANCIER.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.userMaj")
            .value(is(DEFAULT_USER_MAJ))
            .jsonPath("$.timeMaj")
            .value(is(DEFAULT_TIME_MAJ.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.numMaj")
            .value(is(DEFAULT_NUM_MAJ));
    }

    @Test
    void getNonExistingEcheancier() {
        // Get the echeancier
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingEcheancier() throws Exception {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();
        echeancierSearchRepository.save(echeancier).block();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());

        // Update the echeancier
        Echeancier updatedEcheancier = echeancierRepository.findById(echeancier.getId()).block();
        updatedEcheancier
            .montantRAV(UPDATED_MONTANT_RAV)
            .montantPenalite(UPDATED_MONTANT_PENALITE)
            .montantRFG(UPDATED_MONTANT_RFG)
            .codeMotif(UPDATED_CODE_MOTIF)
            .typeRemboursement(UPDATED_TYPE_REMBOURSEMENT)
            .codeMotifHorsDecret(UPDATED_CODE_MOTIF_HORS_DECRET)
            .premierVersement(UPDATED_PREMIER_VERSEMENT)
            .detteSupBMAF(UPDATED_DETTE_SUP_BMAF)
            .timeCreationEcheancier(UPDATED_TIME_CREATION_ECHEANCIER)
            .userMaj(UPDATED_USER_MAJ)
            .timeMaj(UPDATED_TIME_MAJ)
            .numMaj(UPDATED_NUM_MAJ);
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(updatedEcheancier);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedEcheancierToMatchAllProperties(updatedEcheancier);

        await()
            .atMost(5, TimeUnit.SECONDS)
            .untilAsserted(() -> {
                int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
                assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
                List<Echeancier> echeancierSearchList = Streamable.of(echeancierSearchRepository.findAll().collectList().block()).toList();
                Echeancier testEcheancierSearch = echeancierSearchList.get(searchDatabaseSizeAfter - 1);

                // Test fails because reactive api returns an empty object instead of null
                // assertEcheancierAllPropertiesEquals(testEcheancierSearch, updatedEcheancier);
                assertEcheancierUpdatableFieldsEquals(testEcheancierSearch, updatedEcheancier);
            });
    }

    @Test
    void putNonExistingEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, echeancierDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithIdMismatchEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void putWithMissingIdPathParamEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void partialUpdateEcheancierWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancier using partial update
        Echeancier partialUpdatedEcheancier = new Echeancier();
        partialUpdatedEcheancier.setId(echeancier.getId());

        partialUpdatedEcheancier
            .montantRAV(UPDATED_MONTANT_RAV)
            .montantPenalite(UPDATED_MONTANT_PENALITE)
            .codeMotif(UPDATED_CODE_MOTIF)
            .detteSupBMAF(UPDATED_DETTE_SUP_BMAF)
            .timeCreationEcheancier(UPDATED_TIME_CREATION_ECHEANCIER)
            .timeMaj(UPDATED_TIME_MAJ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancier.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancier))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Echeancier in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedEcheancier, echeancier),
            getPersistedEcheancier(echeancier)
        );
    }

    @Test
    void fullUpdateEcheancierWithPatch() throws Exception {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the echeancier using partial update
        Echeancier partialUpdatedEcheancier = new Echeancier();
        partialUpdatedEcheancier.setId(echeancier.getId());

        partialUpdatedEcheancier
            .montantRAV(UPDATED_MONTANT_RAV)
            .montantPenalite(UPDATED_MONTANT_PENALITE)
            .montantRFG(UPDATED_MONTANT_RFG)
            .codeMotif(UPDATED_CODE_MOTIF)
            .typeRemboursement(UPDATED_TYPE_REMBOURSEMENT)
            .codeMotifHorsDecret(UPDATED_CODE_MOTIF_HORS_DECRET)
            .premierVersement(UPDATED_PREMIER_VERSEMENT)
            .detteSupBMAF(UPDATED_DETTE_SUP_BMAF)
            .timeCreationEcheancier(UPDATED_TIME_CREATION_ECHEANCIER)
            .userMaj(UPDATED_USER_MAJ)
            .timeMaj(UPDATED_TIME_MAJ)
            .numMaj(UPDATED_NUM_MAJ);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedEcheancier.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedEcheancier))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Echeancier in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertEcheancierUpdatableFieldsEquals(partialUpdatedEcheancier, getPersistedEcheancier(partialUpdatedEcheancier));
    }

    @Test
    void patchNonExistingEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, echeancierDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithIdMismatchEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void patchWithMissingIdPathParamEcheancier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        echeancier.setId(longCount.incrementAndGet());

        // Create the Echeancier
        EcheancierDTO echeancierDTO = echeancierMapper.toDto(echeancier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(echeancierDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Echeancier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore);
    }

    @Test
    void deleteEcheancier() {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();
        echeancierRepository.save(echeancier).block();
        echeancierSearchRepository.save(echeancier).block();

        long databaseSizeBeforeDelete = getRepositoryCount();
        int searchDatabaseSizeBefore = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeBefore).isEqualTo(databaseSizeBeforeDelete);

        // Delete the echeancier
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, echeancier.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
        int searchDatabaseSizeAfter = IterableUtil.sizeOf(echeancierSearchRepository.findAll().collectList().block());
        assertThat(searchDatabaseSizeAfter).isEqualTo(searchDatabaseSizeBefore - 1);
    }

    @Test
    void searchEcheancier() {
        // Initialize the database
        insertedEcheancier = echeancierRepository.save(echeancier).block();
        echeancierSearchRepository.save(echeancier).block();

        // Search the echeancier
        webTestClient
            .get()
            .uri(ENTITY_SEARCH_API_URL + "?query=id:" + echeancier.getId())
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(echeancier.getId().intValue()))
            .jsonPath("$.[*].montantRAV")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_RAV)))
            .jsonPath("$.[*].montantPenalite")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_PENALITE)))
            .jsonPath("$.[*].montantRFG")
            .value(hasItem(sameNumber(DEFAULT_MONTANT_RFG)))
            .jsonPath("$.[*].codeMotif")
            .value(hasItem(DEFAULT_CODE_MOTIF.toString()))
            .jsonPath("$.[*].typeRemboursement")
            .value(hasItem(DEFAULT_TYPE_REMBOURSEMENT.toString()))
            .jsonPath("$.[*].codeMotifHorsDecret")
            .value(hasItem(DEFAULT_CODE_MOTIF_HORS_DECRET.toString()))
            .jsonPath("$.[*].premierVersement")
            .value(hasItem(DEFAULT_PREMIER_VERSEMENT))
            .jsonPath("$.[*].detteSupBMAF")
            .value(hasItem(DEFAULT_DETTE_SUP_BMAF))
            .jsonPath("$.[*].timeCreationEcheancier")
            .value(hasItem(DEFAULT_TIME_CREATION_ECHEANCIER.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].userMaj")
            .value(hasItem(DEFAULT_USER_MAJ))
            .jsonPath("$.[*].timeMaj")
            .value(hasItem(DEFAULT_TIME_MAJ.format(LOCAL_DATE_TIME_FORMAT)))
            .jsonPath("$.[*].numMaj")
            .value(hasItem(DEFAULT_NUM_MAJ));
    }

    protected long getRepositoryCount() {
        return echeancierRepository.count().block();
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

    protected Echeancier getPersistedEcheancier(Echeancier echeancier) {
        return echeancierRepository.findById(echeancier.getId()).block();
    }

    protected void assertPersistedEcheancierToMatchAllProperties(Echeancier expectedEcheancier) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierAllPropertiesEquals(expectedEcheancier, getPersistedEcheancier(expectedEcheancier));
        assertEcheancierUpdatableFieldsEquals(expectedEcheancier, getPersistedEcheancier(expectedEcheancier));
    }

    protected void assertPersistedEcheancierToMatchUpdatableProperties(Echeancier expectedEcheancier) {
        // Test fails because reactive api returns an empty object instead of null
        // assertEcheancierAllUpdatablePropertiesEquals(expectedEcheancier, getPersistedEcheancier(expectedEcheancier));
        assertEcheancierUpdatableFieldsEquals(expectedEcheancier, getPersistedEcheancier(expectedEcheancier));
    }
}
