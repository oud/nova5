package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.BeneficiaireDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.Beneficiaire}.
 */
public interface BeneficiaireService {
    /**
     * Save a beneficiaire.
     *
     * @param beneficiaireDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<BeneficiaireDTO> save(BeneficiaireDTO beneficiaireDTO);

    /**
     * Updates a beneficiaire.
     *
     * @param beneficiaireDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<BeneficiaireDTO> update(BeneficiaireDTO beneficiaireDTO);

    /**
     * Partially updates a beneficiaire.
     *
     * @param beneficiaireDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<BeneficiaireDTO> partialUpdate(BeneficiaireDTO beneficiaireDTO);

    /**
     * Get all the beneficiaires.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<BeneficiaireDTO> findAll(Pageable pageable);

    /**
     * Returns the number of beneficiaires available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of beneficiaires available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" beneficiaire.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<BeneficiaireDTO> findOne(Long id);

    /**
     * Delete the "id" beneficiaire.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the beneficiaire corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<BeneficiaireDTO> search(String query, Pageable pageable);
}
