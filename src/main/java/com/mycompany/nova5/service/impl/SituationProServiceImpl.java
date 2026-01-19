package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.SituationProRepository;
import com.mycompany.nova5.repository.search.SituationProSearchRepository;
import com.mycompany.nova5.service.SituationProService;
import com.mycompany.nova5.service.dto.SituationProDTO;
import com.mycompany.nova5.service.mapper.SituationProMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.SituationPro}.
 */
@Service
@Transactional
public class SituationProServiceImpl implements SituationProService {

    private static final Logger LOG = LoggerFactory.getLogger(SituationProServiceImpl.class);

    private final SituationProRepository situationProRepository;

    private final SituationProMapper situationProMapper;

    private final SituationProSearchRepository situationProSearchRepository;

    public SituationProServiceImpl(
        SituationProRepository situationProRepository,
        SituationProMapper situationProMapper,
        SituationProSearchRepository situationProSearchRepository
    ) {
        this.situationProRepository = situationProRepository;
        this.situationProMapper = situationProMapper;
        this.situationProSearchRepository = situationProSearchRepository;
    }

    @Override
    public Mono<SituationProDTO> save(SituationProDTO situationProDTO) {
        LOG.debug("Request to save SituationPro : {}", situationProDTO);
        return situationProRepository
            .save(situationProMapper.toEntity(situationProDTO))
            .flatMap(situationProSearchRepository::save)
            .map(situationProMapper::toDto);
    }

    @Override
    public Mono<SituationProDTO> update(SituationProDTO situationProDTO) {
        LOG.debug("Request to update SituationPro : {}", situationProDTO);
        return situationProRepository
            .save(situationProMapper.toEntity(situationProDTO))
            .flatMap(situationProSearchRepository::save)
            .map(situationProMapper::toDto);
    }

    @Override
    public Mono<SituationProDTO> partialUpdate(SituationProDTO situationProDTO) {
        LOG.debug("Request to partially update SituationPro : {}", situationProDTO);

        return situationProRepository
            .findById(situationProDTO.getId())
            .map(existingSituationPro -> {
                situationProMapper.partialUpdate(existingSituationPro, situationProDTO);

                return existingSituationPro;
            })
            .flatMap(situationProRepository::save)
            .flatMap(savedSituationPro -> {
                situationProSearchRepository.save(savedSituationPro);
                return Mono.just(savedSituationPro);
            })
            .map(situationProMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<SituationProDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all SituationPros");
        return situationProRepository.findAllBy(pageable).map(situationProMapper::toDto);
    }

    public Mono<Long> countAll() {
        return situationProRepository.count();
    }

    public Mono<Long> searchCount() {
        return situationProSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<SituationProDTO> findOne(Long id) {
        LOG.debug("Request to get SituationPro : {}", id);
        return situationProRepository.findById(id).map(situationProMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete SituationPro : {}", id);
        return situationProRepository.deleteById(id).then(situationProSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<SituationProDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of SituationPros for query {}", query);
        return situationProSearchRepository.search(query, pageable).map(situationProMapper::toDto);
    }
}
