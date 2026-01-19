package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.MoisSolvabiliteRepository;
import com.mycompany.nova5.repository.search.MoisSolvabiliteSearchRepository;
import com.mycompany.nova5.service.MoisSolvabiliteService;
import com.mycompany.nova5.service.dto.MoisSolvabiliteDTO;
import com.mycompany.nova5.service.mapper.MoisSolvabiliteMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.MoisSolvabilite}.
 */
@Service
@Transactional
public class MoisSolvabiliteServiceImpl implements MoisSolvabiliteService {

    private static final Logger LOG = LoggerFactory.getLogger(MoisSolvabiliteServiceImpl.class);

    private final MoisSolvabiliteRepository moisSolvabiliteRepository;

    private final MoisSolvabiliteMapper moisSolvabiliteMapper;

    private final MoisSolvabiliteSearchRepository moisSolvabiliteSearchRepository;

    public MoisSolvabiliteServiceImpl(
        MoisSolvabiliteRepository moisSolvabiliteRepository,
        MoisSolvabiliteMapper moisSolvabiliteMapper,
        MoisSolvabiliteSearchRepository moisSolvabiliteSearchRepository
    ) {
        this.moisSolvabiliteRepository = moisSolvabiliteRepository;
        this.moisSolvabiliteMapper = moisSolvabiliteMapper;
        this.moisSolvabiliteSearchRepository = moisSolvabiliteSearchRepository;
    }

    @Override
    public Mono<MoisSolvabiliteDTO> save(MoisSolvabiliteDTO moisSolvabiliteDTO) {
        LOG.debug("Request to save MoisSolvabilite : {}", moisSolvabiliteDTO);
        return moisSolvabiliteRepository
            .save(moisSolvabiliteMapper.toEntity(moisSolvabiliteDTO))
            .flatMap(moisSolvabiliteSearchRepository::save)
            .map(moisSolvabiliteMapper::toDto);
    }

    @Override
    public Mono<MoisSolvabiliteDTO> update(MoisSolvabiliteDTO moisSolvabiliteDTO) {
        LOG.debug("Request to update MoisSolvabilite : {}", moisSolvabiliteDTO);
        return moisSolvabiliteRepository
            .save(moisSolvabiliteMapper.toEntity(moisSolvabiliteDTO))
            .flatMap(moisSolvabiliteSearchRepository::save)
            .map(moisSolvabiliteMapper::toDto);
    }

    @Override
    public Mono<MoisSolvabiliteDTO> partialUpdate(MoisSolvabiliteDTO moisSolvabiliteDTO) {
        LOG.debug("Request to partially update MoisSolvabilite : {}", moisSolvabiliteDTO);

        return moisSolvabiliteRepository
            .findById(moisSolvabiliteDTO.getId())
            .map(existingMoisSolvabilite -> {
                moisSolvabiliteMapper.partialUpdate(existingMoisSolvabilite, moisSolvabiliteDTO);

                return existingMoisSolvabilite;
            })
            .flatMap(moisSolvabiliteRepository::save)
            .flatMap(savedMoisSolvabilite -> {
                moisSolvabiliteSearchRepository.save(savedMoisSolvabilite);
                return Mono.just(savedMoisSolvabilite);
            })
            .map(moisSolvabiliteMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<MoisSolvabiliteDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all MoisSolvabilites");
        return moisSolvabiliteRepository.findAllBy(pageable).map(moisSolvabiliteMapper::toDto);
    }

    public Mono<Long> countAll() {
        return moisSolvabiliteRepository.count();
    }

    public Mono<Long> searchCount() {
        return moisSolvabiliteSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<MoisSolvabiliteDTO> findOne(Long id) {
        LOG.debug("Request to get MoisSolvabilite : {}", id);
        return moisSolvabiliteRepository.findById(id).map(moisSolvabiliteMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete MoisSolvabilite : {}", id);
        return moisSolvabiliteRepository.deleteById(id).then(moisSolvabiliteSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<MoisSolvabiliteDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of MoisSolvabilites for query {}", query);
        return moisSolvabiliteSearchRepository.search(query, pageable).map(moisSolvabiliteMapper::toDto);
    }
}
