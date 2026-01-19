package com.mycompany.nova5.service;

import com.mycompany.nova5.service.dto.EcheancierMoisStatutHistoDTO;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link com.mycompany.nova5.domain.EcheancierMoisStatutHisto}.
 */
public interface EcheancierMoisStatutHistoService {
    /**
     * Save a echeancierMoisStatutHisto.
     *
     * @param echeancierMoisStatutHistoDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisStatutHistoDTO> save(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO);

    /**
     * Updates a echeancierMoisStatutHisto.
     *
     * @param echeancierMoisStatutHistoDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisStatutHistoDTO> update(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO);

    /**
     * Partially updates a echeancierMoisStatutHisto.
     *
     * @param echeancierMoisStatutHistoDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<EcheancierMoisStatutHistoDTO> partialUpdate(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO);

    /**
     * Get all the echeancierMoisStatutHistos.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierMoisStatutHistoDTO> findAll(Pageable pageable);

    /**
     * Returns the number of echeancierMoisStatutHistos available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Returns the number of echeancierMoisStatutHistos available in search repository.
     *
     */
    Mono<Long> searchCount();

    /**
     * Get the "id" echeancierMoisStatutHisto.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<EcheancierMoisStatutHistoDTO> findOne(Long id);

    /**
     * Delete the "id" echeancierMoisStatutHisto.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);

    /**
     * Search for the echeancierMoisStatutHisto corresponding to the query.
     *
     * @param query the query of the search.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    Flux<EcheancierMoisStatutHistoDTO> search(String query, Pageable pageable);
}
