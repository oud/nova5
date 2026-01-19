package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.VerificationRepository;
import com.mycompany.nova5.repository.search.VerificationSearchRepository;
import com.mycompany.nova5.service.VerificationService;
import com.mycompany.nova5.service.dto.VerificationDTO;
import com.mycompany.nova5.service.mapper.VerificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Verification}.
 */
@Service
@Transactional
public class VerificationServiceImpl implements VerificationService {

    private static final Logger LOG = LoggerFactory.getLogger(VerificationServiceImpl.class);

    private final VerificationRepository verificationRepository;

    private final VerificationMapper verificationMapper;

    private final VerificationSearchRepository verificationSearchRepository;

    public VerificationServiceImpl(
        VerificationRepository verificationRepository,
        VerificationMapper verificationMapper,
        VerificationSearchRepository verificationSearchRepository
    ) {
        this.verificationRepository = verificationRepository;
        this.verificationMapper = verificationMapper;
        this.verificationSearchRepository = verificationSearchRepository;
    }

    @Override
    public Mono<VerificationDTO> save(VerificationDTO verificationDTO) {
        LOG.debug("Request to save Verification : {}", verificationDTO);
        return verificationRepository
            .save(verificationMapper.toEntity(verificationDTO))
            .flatMap(verificationSearchRepository::save)
            .map(verificationMapper::toDto);
    }

    @Override
    public Mono<VerificationDTO> update(VerificationDTO verificationDTO) {
        LOG.debug("Request to update Verification : {}", verificationDTO);
        return verificationRepository
            .save(verificationMapper.toEntity(verificationDTO))
            .flatMap(verificationSearchRepository::save)
            .map(verificationMapper::toDto);
    }

    @Override
    public Mono<VerificationDTO> partialUpdate(VerificationDTO verificationDTO) {
        LOG.debug("Request to partially update Verification : {}", verificationDTO);

        return verificationRepository
            .findById(verificationDTO.getId())
            .map(existingVerification -> {
                verificationMapper.partialUpdate(existingVerification, verificationDTO);

                return existingVerification;
            })
            .flatMap(verificationRepository::save)
            .flatMap(savedVerification -> {
                verificationSearchRepository.save(savedVerification);
                return Mono.just(savedVerification);
            })
            .map(verificationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<VerificationDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Verifications");
        return verificationRepository.findAllBy(pageable).map(verificationMapper::toDto);
    }

    /**
     *  Get all the verifications where Dossier is {@code null}.
     *  @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Flux<VerificationDTO> findAllWhereDossierIsNull() {
        LOG.debug("Request to get all verifications where Dossier is null");
        return verificationRepository.findAllWhereDossierIsNull().map(verificationMapper::toDto);
    }

    public Mono<Long> countAll() {
        return verificationRepository.count();
    }

    public Mono<Long> searchCount() {
        return verificationSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<VerificationDTO> findOne(Long id) {
        LOG.debug("Request to get Verification : {}", id);
        return verificationRepository.findById(id).map(verificationMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Verification : {}", id);
        return verificationRepository.deleteById(id).then(verificationSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<VerificationDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Verifications for query {}", query);
        return verificationSearchRepository.search(query, pageable).map(verificationMapper::toDto);
    }
}
