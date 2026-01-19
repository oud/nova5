package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.EcheancierMoisCreanceDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.EcheancierMoisCreance}.
 */
public interface EcheancierMoisCreanceService {
    /**
     * Save a echeancierMoisCreance.
     *
     * @param echeancierMoisCreanceDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisCreanceDTO> save(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO);

    /**
     * Updates a echeancierMoisCreance.
     *
     * @param echeancierMoisCreanceDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisCreanceDTO> update(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO);

    /**
     * Partially updates a echeancierMoisCreance.
     *
     * @param echeancierMoisCreanceDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisCreanceDTO> partialUpdate(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO);

    /**
     * Get all the echeancierMoisCreances.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierMoisCreanceDTO> findAll(Pageable pageable);

    /**
     * Returns the number of echeancierMoisCreances available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of echeancierMoisCreances available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" echeancierMoisCreance.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<EcheancierMoisCreanceDTO> findOne(Long id);

    /**
     * Delete the "id" echeancierMoisCreance.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the echeancierMoisCreance corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierMoisCreanceDTO> search(String query, Pageable pageable);
}
