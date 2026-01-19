package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.EcheancierRepository;
import com.mycompany.nova5.repository.search.EcheancierSearchRepository;
import com.mycompany.nova5.service.EcheancierService;
import com.mycompany.nova5.service.dto.EcheancierDTO;
import com.mycompany.nova5.service.mapper.EcheancierMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Echeancier}.
 */
@Service
@Transactional
public class EcheancierServiceImpl implements EcheancierService {

    private static final Logger LOG = LoggerFactory.getLogger(EcheancierServiceImpl.class);

    private final EcheancierRepository echeancierRepository;

    private final EcheancierMapper echeancierMapper;

    private final EcheancierSearchRepository echeancierSearchRepository;

    public EcheancierServiceImpl(
        EcheancierRepository echeancierRepository,
        EcheancierMapper echeancierMapper,
        EcheancierSearchRepository echeancierSearchRepository
    ) {
        this.echeancierRepository = echeancierRepository;
        this.echeancierMapper = echeancierMapper;
        this.echeancierSearchRepository = echeancierSearchRepository;
    }

    @Override
    public Mono<EcheancierDTO> save(EcheancierDTO echeancierDTO) {
        LOG.debug("Request to save Echeancier : {}", echeancierDTO);
        return echeancierRepository
            .save(echeancierMapper.toEntity(echeancierDTO))
            .flatMap(echeancierSearchRepository::save)
            .map(echeancierMapper::toDto);
    }

    @Override
    public Mono<EcheancierDTO> update(EcheancierDTO echeancierDTO) {
        LOG.debug("Request to update Echeancier : {}", echeancierDTO);
        return echeancierRepository
            .save(echeancierMapper.toEntity(echeancierDTO))
            .flatMap(echeancierSearchRepository::save)
            .map(echeancierMapper::toDto);
    }

    @Override
    public Mono<EcheancierDTO> partialUpdate(EcheancierDTO echeancierDTO) {
        LOG.debug("Request to partially update Echeancier : {}", echeancierDTO);

        return echeancierRepository
            .findById(echeancierDTO.getId())
            .map(existingEcheancier -> {
                echeancierMapper.partialUpdate(existingEcheancier, echeancierDTO);

                return existingEcheancier;
            })
            .flatMap(echeancierRepository::save)
            .flatMap(savedEcheancier -> {
                echeancierSearchRepository.save(savedEcheancier);
                return Mono.just(savedEcheancier);
            })
            .map(echeancierMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Echeanciers");
        return echeancierRepository.findAllBy(pageable).map(echeancierMapper::toDto);
    }

    public Mono<Long> countAll() {
        return echeancierRepository.count();
    }

    public Mono<Long> searchCount() {
        return echeancierSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<EcheancierDTO> findOne(Long id) {
        LOG.debug("Request to get Echeancier : {}", id);
        return echeancierRepository.findById(id).map(echeancierMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Echeancier : {}", id);
        return echeancierRepository.deleteById(id).then(echeancierSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Echeanciers for query {}", query);
        return echeancierSearchRepository.search(query, pageable).map(echeancierMapper::toDto);
    }
}
