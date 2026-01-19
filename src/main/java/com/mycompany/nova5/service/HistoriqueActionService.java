package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.HistoriqueActionDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.HistoriqueAction}.
 */
public interface HistoriqueActionService {
    /**
     * Save a historiqueAction.
     *
     * @param historiqueActionDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<HistoriqueActionDTO> save(HistoriqueActionDTO historiqueActionDTO);

    /**
     * Updates a historiqueAction.
     *
     * @param historiqueActionDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<HistoriqueActionDTO> update(HistoriqueActionDTO historiqueActionDTO);

    /**
     * Partially updates a historiqueAction.
     *
     * @param historiqueActionDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<HistoriqueActionDTO> partialUpdate(HistoriqueActionDTO historiqueActionDTO);

    /**
     * Get all the historiqueActions.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<HistoriqueActionDTO> findAll(Pageable pageable);

    /**
     * Returns the number of historiqueActions available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of historiqueActions available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" historiqueAction.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<HistoriqueActionDTO> findOne(Long id);

    /**
     * Delete the "id" historiqueAction.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the historiqueAction corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<HistoriqueActionDTO> search(String query, Pageable pageable);
}
