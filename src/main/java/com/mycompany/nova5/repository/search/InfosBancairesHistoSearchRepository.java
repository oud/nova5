package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.InfosBancairesHisto;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link InfosBancairesHisto} entity.
 */
public interface InfosBancairesHistoSearchRepository
    extends ReactiveElasticsearchRepository<InfosBancairesHisto, Long>, InfosBancairesHistoSearchRepositoryInternal {}

interface InfosBancairesHistoSearchRepositoryInternal {
    Flux<InfosBancairesHisto> search(String query, Pageable pageable);

    Flux<InfosBancairesHisto> search(Query query);
}

class InfosBancairesHistoSearchRepositoryInternalImpl implements InfosBancairesHistoSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    InfosBancairesHistoSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<InfosBancairesHisto> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<InfosBancairesHisto> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, InfosBancairesHisto.class).map(SearchHit::getContent);
    }
}
