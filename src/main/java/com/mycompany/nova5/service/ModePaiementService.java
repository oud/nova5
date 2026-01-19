package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.ModePaiementDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.ModePaiement}.
 */
public interface ModePaiementService {
    /**
     * Save a modePaiement.
     *
     * @param modePaiementDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ModePaiementDTO> save(ModePaiementDTO modePaiementDTO);

    /**
     * Updates a modePaiement.
     *
     * @param modePaiementDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ModePaiementDTO> update(ModePaiementDTO modePaiementDTO);

    /**
     * Partially updates a modePaiement.
     *
     * @param modePaiementDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ModePaiementDTO> partialUpdate(ModePaiementDTO modePaiementDTO);

    /**
     * Get all the modePaiements.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ModePaiementDTO> findAll(Pageable pageable);

    /**
     * Returns the number of modePaiements available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of modePaiements available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" modePaiement.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ModePaiementDTO> findOne(Long id);

    /**
     * Delete the "id" modePaiement.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the modePaiement corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<ModePaiementDTO> search(String query, Pageable pageable);
}
