package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.ProcedureDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.Procedure}.
 */
public interface ProcedureService {
    /**
     * Save a procedure.
     *
     * @param procedureDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ProcedureDTO> save(ProcedureDTO procedureDTO);

    /**
     * Updates a procedure.
     *
     * @param procedureDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ProcedureDTO> update(ProcedureDTO procedureDTO);

    /**
     * Partially updates a procedure.
     *
     * @param procedureDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ProcedureDTO> partialUpdate(ProcedureDTO procedureDTO);

    /**
     * Get all the procedures.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ProcedureDTO> findAll(Pageable pageable);

    /**
     * Returns the number of procedures available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of procedures available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" procedure.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ProcedureDTO> findOne(Long id);

    /**
     * Delete the "id" procedure.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the procedure corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ProcedureDTO> search(String query, Pageable pageable);
}
