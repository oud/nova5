package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.DossierRepository;
import com.mycompany.nova5.repository.search.DossierSearchRepository;
import com.mycompany.nova5.service.DossierService;
import com.mycompany.nova5.service.dto.DossierDTO;
import com.mycompany.nova5.service.mapper.DossierMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Dossier}.
 */
@Service
@Transactional
public class DossierServiceImpl implements DossierService {

    private static final Logger LOG = LoggerFactory.getLogger(DossierServiceImpl.class);

    private final DossierRepository dossierRepository;

    private final DossierMapper dossierMapper;

    private final DossierSearchRepository dossierSearchRepository;

    public DossierServiceImpl(
        DossierRepository dossierRepository,
        DossierMapper dossierMapper,
        DossierSearchRepository dossierSearchRepository
    ) {
        this.dossierRepository = dossierRepository;
        this.dossierMapper = dossierMapper;
        this.dossierSearchRepository = dossierSearchRepository;
    }

    @Override
    public Mono<DossierDTO> save(DossierDTO dossierDTO) {
        LOG.debug("Request to save Dossier : {}", dossierDTO);
        return dossierRepository.save(dossierMapper.toEntity(dossierDTO)).flatMap(dossierSearchRepository::save).map(dossierMapper::toDto);
    }

    @Override
    public Mono<DossierDTO> update(DossierDTO dossierDTO) {
        LOG.debug("Request to update Dossier : {}", dossierDTO);
        return dossierRepository.save(dossierMapper.toEntity(dossierDTO)).flatMap(dossierSearchRepository::save).map(dossierMapper::toDto);
    }

    @Override
    public Mono<DossierDTO> partialUpdate(DossierDTO dossierDTO) {
        LOG.debug("Request to partially update Dossier : {}", dossierDTO);

        return dossierRepository
            .findById(dossierDTO.getId())
            .map(existingDossier -> {
                dossierMapper.partialUpdate(existingDossier, dossierDTO);

                return existingDossier;
            })
            .flatMap(dossierRepository::save)
            .flatMap(savedDossier -> {
                dossierSearchRepository.save(savedDossier);
                return Mono.just(savedDossier);
            })
            .map(dossierMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<DossierDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Dossiers");
        return dossierRepository.findAllBy(pageable).map(dossierMapper::toDto);
    }

    public Mono<Long> countAll() {
        return dossierRepository.count();
    }

    public Mono<Long> searchCount() {
        return dossierSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<DossierDTO> findOne(Long id) {
        LOG.debug("Request to get Dossier : {}", id);
        return dossierRepository.findById(id).map(dossierMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Dossier : {}", id);
        return dossierRepository.deleteById(id).then(dossierSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<DossierDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Dossiers for query {}", query);
        return dossierSearchRepository.search(query, pageable).map(dossierMapper::toDto);
    }
}
