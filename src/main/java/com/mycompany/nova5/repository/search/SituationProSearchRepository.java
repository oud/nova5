package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.SituationPro;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link SituationPro} entity.
 */
public interface SituationProSearchRepository
    extends ReactiveElasticsearchRepository<SituationPro, Long>, SituationProSearchRepositoryInternal {}

interface SituationProSearchRepositoryInternal {
    Flux<SituationPro> search(String query, Pageable pageable);

    Flux<SituationPro> search(Query query);
}

class SituationProSearchRepositoryInternalImpl implements SituationProSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    SituationProSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<SituationPro> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<SituationPro> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, SituationPro.class).map(SearchHit::getContent);
    }
}
