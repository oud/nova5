package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.EtatDetteMois;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link EtatDetteMois} entity.
 */
public interface EtatDetteMoisSearchRepository
    extends ReactiveElasticsearchRepository<EtatDetteMois, Long>, EtatDetteMoisSearchRepositoryInternal {}

interface EtatDetteMoisSearchRepositoryInternal {
    Flux<EtatDetteMois> search(String query, Pageable pageable);

    Flux<EtatDetteMois> search(Query query);
}

class EtatDetteMoisSearchRepositoryInternalImpl implements EtatDetteMoisSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    EtatDetteMoisSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<EtatDetteMois> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<EtatDetteMois> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, EtatDetteMois.class).map(SearchHit::getContent);
    }
}
