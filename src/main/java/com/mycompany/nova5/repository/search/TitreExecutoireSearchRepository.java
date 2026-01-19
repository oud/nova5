package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.TitreExecutoire;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link TitreExecutoire} entity.
 */
public interface TitreExecutoireSearchRepository
    extends ReactiveElasticsearchRepository<TitreExecutoire, Long>, TitreExecutoireSearchRepositoryInternal {}

interface TitreExecutoireSearchRepositoryInternal {
    Flux<TitreExecutoire> search(String query, Pageable pageable);

    Flux<TitreExecutoire> search(Query query);
}

class TitreExecutoireSearchRepositoryInternalImpl implements TitreExecutoireSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    TitreExecutoireSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<TitreExecutoire> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<TitreExecutoire> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, TitreExecutoire.class).map(SearchHit::getContent);
    }
}
