package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.StatutDossier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link StatutDossier} entity.
 */
public interface StatutDossierSearchRepository
    extends ReactiveElasticsearchRepository<StatutDossier, Long>, StatutDossierSearchRepositoryInternal {}

interface StatutDossierSearchRepositoryInternal {
    Flux<StatutDossier> search(String query, Pageable pageable);

    Flux<StatutDossier> search(Query query);
}

class StatutDossierSearchRepositoryInternalImpl implements StatutDossierSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    StatutDossierSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<StatutDossier> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<StatutDossier> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, StatutDossier.class).map(SearchHit::getContent);
    }
}
