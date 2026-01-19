package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.StatutProcedure;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link StatutProcedure} entity.
 */
public interface StatutProcedureSearchRepository
    extends ReactiveElasticsearchRepository<StatutProcedure, Long>, StatutProcedureSearchRepositoryInternal {}

interface StatutProcedureSearchRepositoryInternal {
    Flux<StatutProcedure> search(String query, Pageable pageable);

    Flux<StatutProcedure> search(Query query);
}

class StatutProcedureSearchRepositoryInternalImpl implements StatutProcedureSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    StatutProcedureSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<StatutProcedure> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<StatutProcedure> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, StatutProcedure.class).map(SearchHit::getContent);
    }
}
