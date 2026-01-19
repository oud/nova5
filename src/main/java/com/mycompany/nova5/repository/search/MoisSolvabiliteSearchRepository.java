package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.MoisSolvabilite;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link MoisSolvabilite} entity.
 */
public interface MoisSolvabiliteSearchRepository
    extends ReactiveElasticsearchRepository<MoisSolvabilite, Long>, MoisSolvabiliteSearchRepositoryInternal {}

interface MoisSolvabiliteSearchRepositoryInternal {
    Flux<MoisSolvabilite> search(String query, Pageable pageable);

    Flux<MoisSolvabilite> search(Query query);
}

class MoisSolvabiliteSearchRepositoryInternalImpl implements MoisSolvabiliteSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    MoisSolvabiliteSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<MoisSolvabilite> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<MoisSolvabilite> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, MoisSolvabilite.class).map(SearchHit::getContent);
    }
}
