package com.mycompany.nova5.repository.search;

import co.elastic.clients.elasticsearch._types.query_dsl.QueryStringQuery;
import com.mycompany.nova5.domain.Dossier;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.client.elc.ReactiveElasticsearchTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.data.elasticsearch.repository.ReactiveElasticsearchRepository;
import reactor.core.publisher.Flux;

/**
 * Spring Data Elasticsearch repository for the {@link Dossier} entity.
 */
public interface DossierSearchRepository extends ReactiveElasticsearchRepository<Dossier, Long>, DossierSearchRepositoryInternal {}

interface DossierSearchRepositoryInternal {
    Flux<Dossier> search(String query, Pageable pageable);

    Flux<Dossier> search(Query query);
}

class DossierSearchRepositoryInternalImpl implements DossierSearchRepositoryInternal {

    private final ReactiveElasticsearchTemplate reactiveElasticsearchTemplate;

    DossierSearchRepositoryInternalImpl(ReactiveElasticsearchTemplate reactiveElasticsearchTemplate) {
        this.reactiveElasticsearchTemplate = reactiveElasticsearchTemplate;
    }

    @Override
    public Flux<Dossier> search(String query, Pageable pageable) {
        NativeQuery nativeQuery = new NativeQuery(QueryStringQuery.of(qs -> qs.query(query))._toQuery());
        nativeQuery.setPageable(pageable);
        return search(nativeQuery);
    }

    @Override
    public Flux<Dossier> search(Query query) {
        return reactiveElasticsearchTemplate.search(query, Dossier.class).map(SearchHit::getContent);
    }
}
