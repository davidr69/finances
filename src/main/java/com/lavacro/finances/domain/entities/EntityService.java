package com.lavacro.finances.domain.entities;

import com.lavacro.finances.dto.EntityDTO;
import com.lavacro.finances.model.GenericResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.intellij.lang.annotations.Language;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class EntityService {
	private final EntityRepository entityRepository;
	private final JdbcClient jdbcClient;

	@Value("${finances.vector-reconcile.grace-seconds:60}")
	private int vectorReconcileGraceSeconds;

	@Language("SQL")
	private static final String INSERT_ENTITY_SQL = """
		INSERT INTO entities (acct, description, address, default_type)
		VALUES (?, ?, ?, 0)
	""";

	@Language("SQL")
	private static final String GET_ALL_ENTITIES = """
		SELECT id, acct AS account, description, address, bank_alias AS aliases,
			(embedding IS NOT NULL) AS validated
		FROM entities
		ORDER BY LOWER(description)
	""";

	@Language("SQL")
	private static final String GET_ENTITY_SQL = """
		SELECT id, acct AS account, description, address, bank_alias AS aliases,
			(embedding IS NOT NULL) AS validated
		FROM entities
		WHERE id = ?
	""";

	@Language("SQL")
	private static final String UPDATE_RAG_SQL = """
		UPDATE entities
		SET bank_alias = ?
		WHERE id = ?
	""";

	@Language("SQL")
	private static final String STALE_VECTOR_IDS_SQL = """
		SELECT id
		FROM entities
		WHERE rag_updated IS NOT NULL
		  AND (vector_sync IS NULL OR vector_sync < rag_updated)
		  AND rag_updated < NOW() - MAKE_INTERVAL(secs => ?)
	""";

	GenericResponse deleteEntity(Integer id) {
		GenericResponse resp = new GenericResponse();
		try {
			entityRepository.deleteById(id);
			resp.setCode(0);
			log.info("Entity deleted successfully");
		} catch (Exception e) {
			log.error("Error occurred while deleting entity: {}", e.getMessage());
			resp.setCode(1);
			resp.setMessage("Unable to delete entity");
		}
		return resp;
	}

	void createEntity(String description, String account, String address) {
		jdbcClient.sql(INSERT_ENTITY_SQL)
			.params(account, description, address)
			.update();
	}

	EntityDTO getEntity(Integer id) {
		EntityDTO entity = jdbcClient.sql(GET_ENTITY_SQL)
			.param(id)
			.query(EntityDTO.class)
			.optional()
			.orElse(null);
		if(entity == null) {
			log.error("Entity not found with id: {}", id);
		} else {
			log.info("Returning: {}", entity);
		}
		return entity;
	}

	List<EntityDTO> getAllEntities() {
		return jdbcClient.sql(GET_ALL_ENTITIES).query(EntityDTO.class).list();
	}

	public List<Integer> findEntitiesNeedingVectorSync() {
		return entityRepository.getStaleVectors(vectorReconcileGraceSeconds)
			.stream()
			.map(EntityDTO::getId)
			.collect(Collectors.toList());
	}

	public boolean updateRag(Integer id, String rag) {
		String cleanRag = rag.trim();
		try {
			jdbcClient.sql(UPDATE_RAG_SQL).params(cleanRag.isEmpty() ? null : cleanRag, id).update();
			return true;
		} catch(Exception e) {
			log.error("Error occurred while updating entity: {}", e.getMessage());
			return false;
		}
	}
}
