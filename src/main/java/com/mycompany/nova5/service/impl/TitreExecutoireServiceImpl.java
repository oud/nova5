package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.TitreExecutoireRepository;
import com.mycompany.nova5.repository.search.TitreExecutoireSearchRepository;
import com.mycompany.nova5.service.TitreExecutoireService;
import com.mycompany.nova5.service.dto.TitreExecutoireDTO;
import com.mycompany.nova5.service.mapper.TitreExecutoireMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.TitreExecutoire}.
 */
@Service
@Transactional
public class TitreExecutoireServiceImpl implements TitreExecutoireService {

    private static final Logger LOG = LoggerFactory.getLogger(TitreExecutoireServiceImpl.class);

    private final TitreExecutoireRepository titreExecutoireRepository;

    private final TitreExecutoireMapper titreExecutoireMapper;

    private final TitreExecutoireSearchRepository titreExecutoireSearchRepository;

    public TitreExecutoireServiceImpl(
        TitreExecutoireRepository titreExecutoireRepository,
        TitreExecutoireMapper titreExecutoireMapper,
        TitreExecutoireSearchRepository titreExecutoireSearchRepository
    ) {
        this.titreExecutoireRepository = titreExecutoireRepository;
        this.titreExecutoireMapper = titreExecutoireMapper;
        this.titreExecutoireSearchRepository = titreExecutoireSearchRepository;
    }

    @Override
    public Mono<TitreExecutoireDTO> save(TitreExecutoireDTO titreExecutoireDTO) {
        LOG.debug("Request to save TitreExecutoire : {}", titreExecutoireDTO);
        return titreExecutoireRepository
            .save(titreExecutoireMapper.toEntity(titreExecutoireDTO))
            .flatMap(titreExecutoireSearchRepository::save)
            .map(titreExecutoireMapper::toDto);
    }

    @Override
    public Mono<TitreExecutoireDTO> update(TitreExecutoireDTO titreExecutoireDTO) {
        LOG.debug("Request to update TitreExecutoire : {}", titreExecutoireDTO);
        return titreExecutoireRepository
            .save(titreExecutoireMapper.toEntity(titreExecutoireDTO))
            .flatMap(titreExecutoireSearchRepository::save)
            .map(titreExecutoireMapper::toDto);
    }

    @Override
    public Mono<TitreExecutoireDTO> partialUpdate(TitreExecutoireDTO titreExecutoireDTO) {
        LOG.debug("Request to partially update TitreExecutoire : {}", titreExecutoireDTO);

        return titreExecutoireRepository
            .findById(titreExecutoireDTO.getId())
            .map(existingTitreExecutoire -> {
                titreExecutoireMapper.partialUpdate(existingTitreExecutoire, titreExecutoireDTO);

                return existingTitreExecutoire;
            })
            .flatMap(titreExecutoireRepository::save)
            .flatMap(savedTitreExecutoire -> {
                titreExecutoireSearchRepository.save(savedTitreExecutoire);
                return Mono.just(savedTitreExecutoire);
            })
            .map(titreExecutoireMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<TitreExecutoireDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all TitreExecutoires");
        return titreExecutoireRepository.findAllBy(pageable).map(titreExecutoireMapper::toDto);
    }

    public Mono<Long> countAll() {
        return titreExecutoireRepository.count();
    }

    public Mono<Long> searchCount() {
        return titreExecutoireSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<TitreExecutoireDTO> findOne(Long id) {
        LOG.debug("Request to get TitreExecutoire : {}", id);
        return titreExecutoireRepository.findById(id).map(titreExecutoireMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete TitreExecutoire : {}", id);
        return titreExecutoireRepository.deleteById(id).then(titreExecutoireSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<TitreExecutoireDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of TitreExecutoires for query {}", query);
        return titreExecutoireSearchRepository.search(query, pageable).map(titreExecutoireMapper::toDto);
    }
}
