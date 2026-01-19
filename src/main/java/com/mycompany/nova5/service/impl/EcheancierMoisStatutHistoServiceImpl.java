package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.EcheancierMoisStatutHistoRepository;
import com.mycompany.nova5.repository.search.EcheancierMoisStatutHistoSearchRepository;
import com.mycompany.nova5.service.EcheancierMoisStatutHistoService;
import com.mycompany.nova5.service.dto.EcheancierMoisStatutHistoDTO;
import com.mycompany.nova5.service.mapper.EcheancierMoisStatutHistoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.EcheancierMoisStatutHisto}.
 */
@Service
@Transactional
public class EcheancierMoisStatutHistoServiceImpl implements EcheancierMoisStatutHistoService {

    private static final Logger LOG = LoggerFactory.getLogger(EcheancierMoisStatutHistoServiceImpl.class);

    private final EcheancierMoisStatutHistoRepository echeancierMoisStatutHistoRepository;

    private final EcheancierMoisStatutHistoMapper echeancierMoisStatutHistoMapper;

    private final EcheancierMoisStatutHistoSearchRepository echeancierMoisStatutHistoSearchRepository;

    public EcheancierMoisStatutHistoServiceImpl(
        EcheancierMoisStatutHistoRepository echeancierMoisStatutHistoRepository,
        EcheancierMoisStatutHistoMapper echeancierMoisStatutHistoMapper,
        EcheancierMoisStatutHistoSearchRepository echeancierMoisStatutHistoSearchRepository
    ) {
        this.echeancierMoisStatutHistoRepository = echeancierMoisStatutHistoRepository;
        this.echeancierMoisStatutHistoMapper = echeancierMoisStatutHistoMapper;
        this.echeancierMoisStatutHistoSearchRepository = echeancierMoisStatutHistoSearchRepository;
    }

    @Override
    public Mono<EcheancierMoisStatutHistoDTO> save(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO) {
        LOG.debug("Request to save EcheancierMoisStatutHisto : {}", echeancierMoisStatutHistoDTO);
        return echeancierMoisStatutHistoRepository
            .save(echeancierMoisStatutHistoMapper.toEntity(echeancierMoisStatutHistoDTO))
            .flatMap(echeancierMoisStatutHistoSearchRepository::save)
            .map(echeancierMoisStatutHistoMapper::toDto);
    }

    @Override
    public Mono<EcheancierMoisStatutHistoDTO> update(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO) {
        LOG.debug("Request to update EcheancierMoisStatutHisto : {}", echeancierMoisStatutHistoDTO);
        return echeancierMoisStatutHistoRepository
            .save(echeancierMoisStatutHistoMapper.toEntity(echeancierMoisStatutHistoDTO))
            .flatMap(echeancierMoisStatutHistoSearchRepository::save)
            .map(echeancierMoisStatutHistoMapper::toDto);
    }

    @Override
    public Mono<EcheancierMoisStatutHistoDTO> partialUpdate(EcheancierMoisStatutHistoDTO echeancierMoisStatutHistoDTO) {
        LOG.debug("Request to partially update EcheancierMoisStatutHisto : {}", echeancierMoisStatutHistoDTO);

        return echeancierMoisStatutHistoRepository
            .findById(echeancierMoisStatutHistoDTO.getId())
            .map(existingEcheancierMoisStatutHisto -> {
                echeancierMoisStatutHistoMapper.partialUpdate(existingEcheancierMoisStatutHisto, echeancierMoisStatutHistoDTO);

                return existingEcheancierMoisStatutHisto;
            })
            .flatMap(echeancierMoisStatutHistoRepository::save)
            .flatMap(savedEcheancierMoisStatutHisto -> {
                echeancierMoisStatutHistoSearchRepository.save(savedEcheancierMoisStatutHisto);
                return Mono.just(savedEcheancierMoisStatutHisto);
            })
            .map(echeancierMoisStatutHistoMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierMoisStatutHistoDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all EcheancierMoisStatutHistos");
        return echeancierMoisStatutHistoRepository.findAllBy(pageable).map(echeancierMoisStatutHistoMapper::toDto);
    }

    public Mono<Long> countAll() {
        return echeancierMoisStatutHistoRepository.count();
    }

    public Mono<Long> searchCount() {
        return echeancierMoisStatutHistoSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<EcheancierMoisStatutHistoDTO> findOne(Long id) {
        LOG.debug("Request to get EcheancierMoisStatutHisto : {}", id);
        return echeancierMoisStatutHistoRepository.findById(id).map(echeancierMoisStatutHistoMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete EcheancierMoisStatutHisto : {}", id);
        return echeancierMoisStatutHistoRepository.deleteById(id).then(echeancierMoisStatutHistoSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<EcheancierMoisStatutHistoDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of EcheancierMoisStatutHistos for query {}", query);
        return echeancierMoisStatutHistoSearchRepository.search(query, pageable).map(echeancierMoisStatutHistoMapper::toDto);
    }
}
