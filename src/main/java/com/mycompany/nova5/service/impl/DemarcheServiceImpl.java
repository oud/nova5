package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.DemarcheRepository;
import com.mycompany.nova5.repository.search.DemarcheSearchRepository;
import com.mycompany.nova5.service.DemarcheService;
import com.mycompany.nova5.service.dto.DemarcheDTO;
import com.mycompany.nova5.service.mapper.DemarcheMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Demarche}.
 */
@Service
@Transactional
public class DemarcheServiceImpl implements DemarcheService {

    private static final Logger LOG = LoggerFactory.getLogger(DemarcheServiceImpl.class);

    private final DemarcheRepository demarcheRepository;

    private final DemarcheMapper demarcheMapper;

    private final DemarcheSearchRepository demarcheSearchRepository;

    public DemarcheServiceImpl(
        DemarcheRepository demarcheRepository,
        DemarcheMapper demarcheMapper,
        DemarcheSearchRepository demarcheSearchRepository
    ) {
        this.demarcheRepository = demarcheRepository;
        this.demarcheMapper = demarcheMapper;
        this.demarcheSearchRepository = demarcheSearchRepository;
    }

    @Override
    public Mono<DemarcheDTO> save(DemarcheDTO demarcheDTO) {
        LOG.debug("Request to save Demarche : {}", demarcheDTO);
        return demarcheRepository
            .save(demarcheMapper.toEntity(demarcheDTO))
            .flatMap(demarcheSearchRepository::save)
            .map(demarcheMapper::toDto);
    }

    @Override
    public Mono<DemarcheDTO> update(DemarcheDTO demarcheDTO) {
        LOG.debug("Request to update Demarche : {}", demarcheDTO);
        return demarcheRepository
            .save(demarcheMapper.toEntity(demarcheDTO))
            .flatMap(demarcheSearchRepository::save)
            .map(demarcheMapper::toDto);
    }

    @Override
    public Mono<DemarcheDTO> partialUpdate(DemarcheDTO demarcheDTO) {
        LOG.debug("Request to partially update Demarche : {}", demarcheDTO);

        return demarcheRepository
            .findById(demarcheDTO.getId())
            .map(existingDemarche -> {
                demarcheMapper.partialUpdate(existingDemarche, demarcheDTO);

                return existingDemarche;
            })
            .flatMap(demarcheRepository::save)
            .flatMap(savedDemarche -> {
                demarcheSearchRepository.save(savedDemarche);
                return Mono.just(savedDemarche);
            })
            .map(demarcheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<DemarcheDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Demarches");
        return demarcheRepository.findAllBy(pageable).map(demarcheMapper::toDto);
    }

    public Mono<Long> countAll() {
        return demarcheRepository.count();
    }

    public Mono<Long> searchCount() {
        return demarcheSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<DemarcheDTO> findOne(Long id) {
        LOG.debug("Request to get Demarche : {}", id);
        return demarcheRepository.findById(id).map(demarcheMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Demarche : {}", id);
        return demarcheRepository.deleteById(id).then(demarcheSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<DemarcheDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Demarches for query {}", query);
        return demarcheSearchRepository.search(query, pageable).map(demarcheMapper::toDto);
    }
}
