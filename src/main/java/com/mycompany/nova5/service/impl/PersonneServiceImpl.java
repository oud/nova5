package com.mycompany.nova5.service.impl;

import com.mycompany.nova5.repository.PersonneRepository;
import com.mycompany.nova5.repository.search.PersonneSearchRepository;
import com.mycompany.nova5.service.PersonneService;
import com.mycompany.nova5.service.dto.PersonneDTO;
import com.mycompany.nova5.service.mapper.PersonneMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link com.mycompany.nova5.domain.Personne}.
 */
@Service
@Transactional
public class PersonneServiceImpl implements PersonneService {

    private static final Logger LOG = LoggerFactory.getLogger(PersonneServiceImpl.class);

    private final PersonneRepository personneRepository;

    private final PersonneMapper personneMapper;

    private final PersonneSearchRepository personneSearchRepository;

    public PersonneServiceImpl(
        PersonneRepository personneRepository,
        PersonneMapper personneMapper,
        PersonneSearchRepository personneSearchRepository
    ) {
        this.personneRepository = personneRepository;
        this.personneMapper = personneMapper;
        this.personneSearchRepository = personneSearchRepository;
    }

    @Override
    public Mono<PersonneDTO> save(PersonneDTO personneDTO) {
        LOG.debug("Request to save Personne : {}", personneDTO);
        return personneRepository
            .save(personneMapper.toEntity(personneDTO))
            .flatMap(personneSearchRepository::save)
            .map(personneMapper::toDto);
    }

    @Override
    public Mono<PersonneDTO> update(PersonneDTO personneDTO) {
        LOG.debug("Request to update Personne : {}", personneDTO);
        return personneRepository
            .save(personneMapper.toEntity(personneDTO))
            .flatMap(personneSearchRepository::save)
            .map(personneMapper::toDto);
    }

    @Override
    public Mono<PersonneDTO> partialUpdate(PersonneDTO personneDTO) {
        LOG.debug("Request to partially update Personne : {}", personneDTO);

        return personneRepository
            .findById(personneDTO.getId())
            .map(existingPersonne -> {
                personneMapper.partialUpdate(existingPersonne, personneDTO);

                return existingPersonne;
            })
            .flatMap(personneRepository::save)
            .flatMap(savedPersonne -> {
                personneSearchRepository.save(savedPersonne);
                return Mono.just(savedPersonne);
            })
            .map(personneMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<PersonneDTO> findAll(Pageable pageable) {
        LOG.debug("Request to get all Personnes");
        return personneRepository.findAllBy(pageable).map(personneMapper::toDto);
    }

    public Mono<Long> countAll() {
        return personneRepository.count();
    }

    public Mono<Long> searchCount() {
        return personneSearchRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<PersonneDTO> findOne(Long id) {
        LOG.debug("Request to get Personne : {}", id);
        return personneRepository.findById(id).map(personneMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Personne : {}", id);
        return personneRepository.deleteById(id).then(personneSearchRepository.deleteById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<PersonneDTO> search(String query, Pageable pageable) {
        LOG.debug("Request to search for a page of Personnes for query {}", query);
        return personneSearchRepository.search(query, pageable).map(personneMapper::toDto);
    }
}
