package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.EcheancierMoisStatutHisto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link EcheancierMoisStatutHisto} entity.
 */
public interface EcheancierMoisStatutHistoSearchRepository
    extends ReactiveElasticsearchRepository<EcheancierMoisStatutHisto, Long>, EcheancierMoisStatutHistoSearchRepositoryInternal {}

interface EcheancierMoisStatutHistoSearchRepositoryInternal {
    Flux<EcheancierMoisStatutHisto> search(String query, Pageable pageable);

    Flux<EcheancierMoisStatutHisto> search(Query query);
}

class EcheancierMoisStatutHistoSearchRepositoryInternalImpl implements EcheancierMoisStatutHistoSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    EcheancierMoisStatutHistoSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<EcheancierMoisStatutHisto> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<EcheancierMoisStatutHisto> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, EcheancierMoisStatutHisto.class).map(SearchHit::getContent);
    }
}
