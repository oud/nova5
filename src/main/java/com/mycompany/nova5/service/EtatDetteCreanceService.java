package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.EtatDetteCreanceDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.EtatDetteCreance}.
 */
public interface EtatDetteCreanceService {
    /**
     * Save a etatDetteCreance.
     *
     * @param etatDetteCreanceDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<EtatDetteCreanceDTO> save(EtatDetteCreanceDTO etatDetteCreanceDTO);

    /**
     * Updates a etatDetteCreance.
     *
     * @param etatDetteCreanceDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<EtatDetteCreanceDTO> update(EtatDetteCreanceDTO etatDetteCreanceDTO);

    /**
     * Partially updates a etatDetteCreance.
     *
     * @param etatDetteCreanceDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<EtatDetteCreanceDTO> partialUpdate(EtatDetteCreanceDTO etatDetteCreanceDTO);

    /**
     * Get all the etatDetteCreances.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EtatDetteCreanceDTO> findAll(Pageable pageable);

    /**
     * Returns the number of etatDetteCreances available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of etatDetteCreances available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" etatDetteCreance.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<EtatDetteCreanceDTO> findOne(Long id);

    /**
     * Delete the "id" etatDetteCreance.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the etatDetteCreance corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EtatDetteCreanceDTO> search(String query, Pageable pageable);
}
