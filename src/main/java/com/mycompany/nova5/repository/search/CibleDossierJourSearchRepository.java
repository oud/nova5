package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.CibleDossierJour;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link CibleDossierJour} entity.
 */
public interface CibleDossierJourSearchRepository
    extends ReactiveElasticsearchRepository<CibleDossierJour, Long>, CibleDossierJourSearchRepositoryInternal {}

interface CibleDossierJourSearchRepositoryInternal {
    Flux<CibleDossierJour> search(String query, Pageable pageable);

    Flux<CibleDossierJour> search(Query query);
}

class CibleDossierJourSearchRepositoryInternalImpl implements CibleDossierJourSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    CibleDossierJourSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<CibleDossierJour> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<CibleDossierJour> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, CibleDossierJour.class).map(SearchHit::getContent);
    }
}
