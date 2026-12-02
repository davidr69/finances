package com.lavacro.finances.domain.entities;

import com.lavacro.finances.dto.EntityDTO;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
interface EntityRepository extends ListCrudRepository<EntityDTO, Integer>, ListPagingAndSortingRepository<EntityDTO, Integer> {
	@Query("""
		SELECT id
		FROM entities
		WHERE rag_updated IS NOT NULL
		  AND (vector_sync IS NULL OR vector_sync < rag_updated)
		  AND rag_updated < NOW() - MAKE_INTERVAL(secs => :seconds)
	""")
	List<EntityDTO> getStaleVectors(@Param("seconds") int seconds);

	@Query("""
		SELECT id, acct AS account, description, address, bank_alias AS aliases,
			(embedding IS NOT NULL) AS validated
		FROM entities
		ORDER BY LOWER(description)
	""")
	List<EntityDTO> getAllEntities();

	@Query("""
		SELECT id, acct AS account, description, address, bank_alias AS aliases
		FROM entities
		WHERE embedding IS NOT NULL

		ORDER BY LOWER(description)
	""")
	List<EntityDTO> getValidatedEntities();

	@Query("""
		SELECT id, acct AS account, description, address, bank_alias AS aliases,
			(embedding IS NOT NULL) AS validated
		FROM entities
		WHERE id = :id
	""")
	EntityDTO getEntity(@Param("id") Integer id);
}
