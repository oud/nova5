package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.EcheancierDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.Echeancier}.
 */
public interface EcheancierService {
    /**
     * Save a echeancier.
     *
     * @param echeancierDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<EcheancierDTO> save(EcheancierDTO echeancierDTO);

    /**
     * Updates a echeancier.
     *
     * @param echeancierDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<EcheancierDTO> update(EcheancierDTO echeancierDTO);

    /**
     * Partially updates a echeancier.
     *
     * @param echeancierDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<EcheancierDTO> partialUpdate(EcheancierDTO echeancierDTO);

    /**
     * Get all the echeanciers.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierDTO> findAll(Pageable pageable);

    /**
     * Returns the number of echeanciers available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of echeanciers available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" echeancier.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<EcheancierDTO> findOne(Long id);

    /**
     * Delete the "id" echeancier.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the echeancier corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierDTO> search(String query, Pageable pageable);
}
