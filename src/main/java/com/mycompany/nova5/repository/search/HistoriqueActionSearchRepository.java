package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.HistoriqueAction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link HistoriqueAction} entity.
 */
public interface HistoriqueActionSearchRepository
    extends ReactiveElasticsearchRepository<HistoriqueAction, Long>, HistoriqueActionSearchRepositoryInternal {}

interface HistoriqueActionSearchRepositoryInternal {
    Flux<HistoriqueAction> search(String query, Pageable pageable);

    Flux<HistoriqueAction> search(Query query);
}

class HistoriqueActionSearchRepositoryInternalImpl implements HistoriqueActionSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    HistoriqueActionSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<HistoriqueAction> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<HistoriqueAction> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, HistoriqueAction.class).map(SearchHit::getContent);
    }
}
