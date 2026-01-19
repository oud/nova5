package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.EcheancierMoisCreanceRepository;
import com.mycompany.nova5.repository.search.EcheancierMoisCreanceSearchRepository;
import com.mycompany.nova5.service.EcheancierMoisCreanceService;
import com.mycompany.nova5.service.dto.EcheancierMoisCreanceDTO;
import com.mycompany.nova5.service.mapper.EcheancierMoisCreanceMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.EcheancierMoisCreance}.
 */
@Service
@Transactional
public class EcheancierMoisCreanceServiceImpl implements EcheancierMoisCreanceService {

    private static final Logger LOG = LoggerFactory.getLogger(EcheancierMoisCreanceServiceImpl.class);

    private final EcheancierMoisCreanceRepository echeancierMoisCreanceRepository;

    private final EcheancierMoisCreanceMapper echeancierMoisCreanceMapper;

    private final EcheancierMoisCreanceSearchRepository echeancierMoisCreanceSearchRepository;

    public EcheancierMoisCreanceServiceImpl(
        EcheancierMoisCreanceRepository echeancierMoisCreanceRepository,
        EcheancierMoisCreanceMapper echeancierMoisCreanceMapper,
        EcheancierMoisCreanceSearchRepository echeancierMoisCreanceSearchRepository
    ) {
        this.echeancierMoisCreanceRepository = echeancierMoisCreanceRepository;
        this.echeancierMoisCreanceMapper = echeancierMoisCreanceMapper;
        this.echeancierMoisCreanceSearchRepository = echeancierMoisCreanceSearchRepository;
    }

    @Override
    public Mono<EcheancierMoisCreanceDTO> save(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO) {
        LOG.debug("Request to save EcheancierMoisCreance : {}", echeancierMoisCreanceDTO);
        return echeancierMoisCreanceRepository
            .save(echeancierMoisCreanceMapper.toEntity(echeancierMoisCreanceDTO))
            .flatMap(echeancierMoisCreanceSearchRepository::save)
            .map(echeancierMoisCreanceMapper::toDto);
    }

    @Override
    public Mono<EcheancierMoisCreanceDTO> update(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO) {
        LOG.debug("Request to update EcheancierMoisCreance : {}", echeancierMoisCreanceDTO);
        return echeancierMoisCreanceRepository
            .save(echeancierMoisCreanceMapper.toEntity(echeancierMoisCreanceDTO))
            .flatMap(echeancierMoisCreanceSearchRepository::save)
            .map(echeancierMoisCreanceMapper::toDto);
    }

    @Override
    public Mono<EcheancierMoisCreanceDTO> partialUpdate(EcheancierMoisCreanceDTO echeancierMoisCreanceDTO) {
        LOG.debug("Request to partially update EcheancierMoisCreance : {}", echeancierMoisCreanceDTO);

        return echeancierMoisCreanceRepository
            .findById(echeancierMoisCreanceDTO.getId())
            .map(existingEcheancierMoisCreance -> {
                echeancierMoisCreanceMapper.partialUpdate(existingEcheancierMoisCreance, echeancierMoisCreanceDTO);

                return existingEcheancierMoisCreance;
            })
            .flatMap(echeancierMoisCreanceRepository::save)
            .flatMap(savedEcheancierMoisCreance -> {
                echeancierMoisCreanceSearchRepository.save(savedEcheancierMoisCreance);
                return Mono.just(savedEcheancierMoisCreance);
            })
            .map(echeancierMoisCreanceMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierMoisCreanceDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all EcheancierMoisCreances");
        return echeancierMoisCreanceRepository.findAllBy(pageable).map(echeancierMoisCreanceMapper::toDto);
    }

    public Mono<Long> countAll() {
        return echeancierMoisCreanceRepository.count();
    }

    public Mono<Long> searchCount() {
        return echeancierMoisCreanceSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<EcheancierMoisCreanceDTO> findOne(Long id) {
        LOG.debug("Request to get EcheancierMoisCreance : {}", id);
        return echeancierMoisCreanceRepository.findById(id).map(echeancierMoisCreanceMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete EcheancierMoisCreance : {}", id);
        return echeancierMoisCreanceRepository.deleteById(id).then(echeancierMoisCreanceSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierMoisCreanceDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of EcheancierMoisCreances for query {}", query);
        return echeancierMoisCreanceSearchRepository.search(query, pageable).map(echeancierMoisCreanceMapper::toDto);
    }
}
