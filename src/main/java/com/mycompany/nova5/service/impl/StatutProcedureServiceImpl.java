package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.StatutProcedureRepository;
import com.mycompany.nova5.repository.search.StatutProcedureSearchRepository;
import com.mycompany.nova5.service.StatutProcedureService;
import com.mycompany.nova5.service.dto.StatutProcedureDTO;
import com.mycompany.nova5.service.mapper.StatutProcedureMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.StatutProcedure}.
 */
@Service
@Transactional
public class StatutProcedureServiceImpl implements StatutProcedureService {

    private static final Logger LOG = LoggerFactory.getLogger(StatutProcedureServiceImpl.class);

    private final StatutProcedureRepository statutProcedureRepository;

    private final StatutProcedureMapper statutProcedureMapper;

    private final StatutProcedureSearchRepository statutProcedureSearchRepository;

    public StatutProcedureServiceImpl(
        StatutProcedureRepository statutProcedureRepository,
        StatutProcedureMapper statutProcedureMapper,
        StatutProcedureSearchRepository statutProcedureSearchRepository
    ) {
        this.statutProcedureRepository = statutProcedureRepository;
        this.statutProcedureMapper = statutProcedureMapper;
        this.statutProcedureSearchRepository = statutProcedureSearchRepository;
    }

    @Override
    public Mono<StatutProcedureDTO> save(StatutProcedureDTO statutProcedureDTO) {
        LOG.debug("Request to save StatutProcedure : {}", statutProcedureDTO);
        return statutProcedureRepository
            .save(statutProcedureMapper.toEntity(statutProcedureDTO))
            .flatMap(statutProcedureSearchRepository::save)
            .map(statutProcedureMapper::toDto);
    }

    @Override
    public Mono<StatutProcedureDTO> update(StatutProcedureDTO statutProcedureDTO) {
        LOG.debug("Request to update StatutProcedure : {}", statutProcedureDTO);
        return statutProcedureRepository
            .save(statutProcedureMapper.toEntity(statutProcedureDTO))
            .flatMap(statutProcedureSearchRepository::save)
            .map(statutProcedureMapper::toDto);
    }

    @Override
    public Mono<StatutProcedureDTO> partialUpdate(StatutProcedureDTO statutProcedureDTO) {
        LOG.debug("Request to partially update StatutProcedure : {}", statutProcedureDTO);

        return statutProcedureRepository
            .findById(statutProcedureDTO.getId())
            .map(existingStatutProcedure -> {
                statutProcedureMapper.partialUpdate(existingStatutProcedure, statutProcedureDTO);

                return existingStatutProcedure;
            })
            .flatMap(statutProcedureRepository::save)
            .flatMap(savedStatutProcedure -> {
                statutProcedureSearchRepository.save(savedStatutProcedure);
                return Mono.just(savedStatutProcedure);
            })
            .map(statutProcedureMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<StatutProcedureDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all StatutProcedures");
        return statutProcedureRepository.findAllBy(pageable).map(statutProcedureMapper::toDto);
    }

    public Mono<Long> countAll() {
        return statutProcedureRepository.count();
    }

    public Mono<Long> searchCount() {
        return statutProcedureSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<StatutProcedureDTO> findOne(Long id) {
        LOG.debug("Request to get StatutProcedure : {}", id);
        return statutProcedureRepository.findById(id).map(statutProcedureMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete StatutProcedure : {}", id);
        return statutProcedureRepository.deleteById(id).then(statutProcedureSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<StatutProcedureDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of StatutProcedures for query {}", query);
        return statutProcedureSearchRepository.search(query, pageable).map(statutProcedureMapper::toDto);
    }
}
