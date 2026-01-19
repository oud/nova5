package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.Echeancier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link Echeancier} entity.
 */
public interface EcheancierSearchRepository extends ReactiveElasticsearchRepository<Echeancier, Long>, EcheancierSearchRepositoryInternal {}

interface EcheancierSearchRepositoryInternal {
    Flux<Echeancier> search(String query, Pageable pageable);

    Flux<Echeancier> search(Query query);
}

class EcheancierSearchRepositoryInternalImpl implements EcheancierSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    EcheancierSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<Echeancier> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<Echeancier> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, Echeancier.class).map(SearchHit::getContent);
    }
}
