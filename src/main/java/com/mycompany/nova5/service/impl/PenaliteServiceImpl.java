package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.PenaliteRepository;
import com.mycompany.nova5.repository.search.PenaliteSearchRepository;
import com.mycompany.nova5.service.PenaliteService;
import com.mycompany.nova5.service.dto.PenaliteDTO;
import com.mycompany.nova5.service.mapper.PenaliteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Penalite}.
 */
@Service
@Transactional
public class PenaliteServiceImpl implements PenaliteService {

    private static final Logger LOG = LoggerFactory.getLogger(PenaliteServiceImpl.class);

    private final PenaliteRepository penaliteRepository;

    private final PenaliteMapper penaliteMapper;

    private final PenaliteSearchRepository penaliteSearchRepository;

    public PenaliteServiceImpl(
        PenaliteRepository penaliteRepository,
        PenaliteMapper penaliteMapper,
        PenaliteSearchRepository penaliteSearchRepository
    ) {
        this.penaliteRepository = penaliteRepository;
        this.penaliteMapper = penaliteMapper;
        this.penaliteSearchRepository = penaliteSearchRepository;
    }

    @Override
    public Mono<PenaliteDTO> save(PenaliteDTO penaliteDTO) {
        LOG.debug("Request to save Penalite : {}", penaliteDTO);
        return penaliteRepository
            .save(penaliteMapper.toEntity(penaliteDTO))
            .flatMap(penaliteSearchRepository::save)
            .map(penaliteMapper::toDto);
    }

    @Override
    public Mono<PenaliteDTO> update(PenaliteDTO penaliteDTO) {
        LOG.debug("Request to update Penalite : {}", penaliteDTO);
        return penaliteRepository
            .save(penaliteMapper.toEntity(penaliteDTO))
            .flatMap(penaliteSearchRepository::save)
            .map(penaliteMapper::toDto);
    }

    @Override
    public Mono<PenaliteDTO> partialUpdate(PenaliteDTO penaliteDTO) {
        LOG.debug("Request to partially update Penalite : {}", penaliteDTO);

        return penaliteRepository
            .findById(penaliteDTO.getId())
            .map(existingPenalite -> {
                penaliteMapper.partialUpdate(existingPenalite, penaliteDTO);

                return existingPenalite;
            })
            .flatMap(penaliteRepository::save)
            .flatMap(savedPenalite -> {
                penaliteSearchRepository.save(savedPenalite);
                return Mono.just(savedPenalite);
            })
            .map(penaliteMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<PenaliteDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Penalites");
        return penaliteRepository.findAllBy(pageable).map(penaliteMapper::toDto);
    }

    public Mono<Long> countAll() {
        return penaliteRepository.count();
    }

    public Mono<Long> searchCount() {
        return penaliteSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<PenaliteDTO> findOne(Long id) {
        LOG.debug("Request to get Penalite : {}", id);
        return penaliteRepository.findById(id).map(penaliteMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Penalite : {}", id);
        return penaliteRepository.deleteById(id).then(penaliteSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<PenaliteDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Penalites for query {}", query);
        return penaliteSearchRepository.search(query, pageable).map(penaliteMapper::toDto);
    }
}
