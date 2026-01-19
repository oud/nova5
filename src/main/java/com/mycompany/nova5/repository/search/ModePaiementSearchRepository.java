package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.ModePaiement;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link ModePaiement} entity.
 */
public interface ModePaiementSearchRepository
    extends ReactiveElasticsearchRepository<ModePaiement, Long>, ModePaiementSearchRepositoryInternal {}

interface ModePaiementSearchRepositoryInternal {
    Flux<ModePaiement> search(String query, Pageable pageable);

    Flux<ModePaiement> search(Query query);
}

class ModePaiementSearchRepositoryInternalImpl implements ModePaiementSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    ModePaiementSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<ModePaiement> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<ModePaiement> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, ModePaiement.class).map(SearchHit::getContent);
    }
}
