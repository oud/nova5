package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.MoisSolvabiliteDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.MoisSolvabilite}.
 */
public interface MoisSolvabiliteService {
    /**
     * Save a moisSolvabilite.
     *
     * @param moisSolvabiliteDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<MoisSolvabiliteDTO> save(MoisSolvabiliteDTO moisSolvabiliteDTO);

    /**
     * Updates a moisSolvabilite.
     *
     * @param moisSolvabiliteDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<MoisSolvabiliteDTO> update(MoisSolvabiliteDTO moisSolvabiliteDTO);

    /**
     * Partially updates a moisSolvabilite.
     *
     * @param moisSolvabiliteDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<MoisSolvabiliteDTO> partialUpdate(MoisSolvabiliteDTO moisSolvabiliteDTO);

    /**
     * Get all the moisSolvabilites.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<MoisSolvabiliteDTO> findAll(Pageable pageable);

    /**
     * Returns the number of moisSolvabilites available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of moisSolvabilites available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" moisSolvabilite.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<MoisSolvabiliteDTO> findOne(Long id);

    /**
     * Delete the "id" moisSolvabilite.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the moisSolvabilite corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<MoisSolvabiliteDTO> search(String query, Pageable pageable);
}
