package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.ProcedureRepository;
import com.mycompany.nova5.repository.search.ProcedureSearchRepository;
import com.mycompany.nova5.service.ProcedureService;
import com.mycompany.nova5.service.dto.ProcedureDTO;
import com.mycompany.nova5.service.mapper.ProcedureMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Procedure}.
 */
@Service
@Transactional
public class ProcedureServiceImpl implements ProcedureService {

    private static final Logger LOG = LoggerFactory.getLogger(ProcedureServiceImpl.class);

    private final ProcedureRepository procedureRepository;

    private final ProcedureMapper procedureMapper;

    private final ProcedureSearchRepository procedureSearchRepository;

    public ProcedureServiceImpl(
        ProcedureRepository procedureRepository,
        ProcedureMapper procedureMapper,
        ProcedureSearchRepository procedureSearchRepository
    ) {
        this.procedureRepository = procedureRepository;
        this.procedureMapper = procedureMapper;
        this.procedureSearchRepository = procedureSearchRepository;
    }

    @Override
    public Mono<ProcedureDTO> save(ProcedureDTO procedureDTO) {
        LOG.debug("Request to save Procedure : {}", procedureDTO);
        return procedureRepository
            .save(procedureMapper.toEntity(procedureDTO))
            .flatMap(procedureSearchRepository::save)
            .map(procedureMapper::toDto);
    }

    @Override
    public Mono<ProcedureDTO> update(ProcedureDTO procedureDTO) {
        LOG.debug("Request to update Procedure : {}", procedureDTO);
        return procedureRepository
            .save(procedureMapper.toEntity(procedureDTO))
            .flatMap(procedureSearchRepository::save)
            .map(procedureMapper::toDto);
    }

    @Override
    public Mono<ProcedureDTO> partialUpdate(ProcedureDTO procedureDTO) {
        LOG.debug("Request to partially update Procedure : {}", procedureDTO);

        return procedureRepository
            .findById(procedureDTO.getId())
            .map(existingProcedure -> {
                procedureMapper.partialUpdate(existingProcedure, procedureDTO);

                return existingProcedure;
            })
            .flatMap(procedureRepository::save)
            .flatMap(savedProcedure -> {
                procedureSearchRepository.save(savedProcedure);
                return Mono.just(savedProcedure);
            })
            .map(procedureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ProcedureDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Procedures");
        return procedureRepository.findAllBy(pageable).map(procedureMapper::toDto);
    }

    public Mono<Long> countAll() {
        return procedureRepository.count();
    }

    public Mono<Long> searchCount() {
        return procedureSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ProcedureDTO> findOne(Long id) {
        LOG.debug("Request to get Procedure : {}", id);
        return procedureRepository.findById(id).map(procedureMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Procedure : {}", id);
        return procedureRepository.deleteById(id).then(procedureSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ProcedureDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Procedures for query {}", query);
        return procedureSearchRepository.search(query, pageable).map(procedureMapper::toDto);
    }
}
