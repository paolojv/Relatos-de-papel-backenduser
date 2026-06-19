package com.relatosdepapel.catalogue_service.repository;

import java.util.List;

import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.relatosdepapel.catalogue_service.model.BookDocument;

public interface BookSearchRepository extends ElasticsearchRepository<BookDocument, String> {

    @Query("""
            {
              \"multi_match\": {
                \"query\": \"?0\",
                \"fields\": [\"title^3\", \"author^2\", \"description\"]
              }
            }
            """)
    List<BookDocument> searchByText(String query);
}
