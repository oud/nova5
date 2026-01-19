package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.EtatDetteCreance;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link EtatDetteCreance} entity.
 */
public interface EtatDetteCreanceSearchRepository
    extends ReactiveElasticsearchRepository<EtatDetteCreance, Long>, EtatDetteCreanceSearchRepositoryInternal {}

interface EtatDetteCreanceSearchRepositoryInternal {
    Flux<EtatDetteCreance> search(String query, Pageable pageable);

    Flux<EtatDetteCreance> search(Query query);
}

class EtatDetteCreanceSearchRepositoryInternalImpl implements EtatDetteCreanceSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    EtatDetteCreanceSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<EtatDetteCreance> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<EtatDetteCreance> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, EtatDetteCreance.class).map(SearchHit::getContent);
    }
}
