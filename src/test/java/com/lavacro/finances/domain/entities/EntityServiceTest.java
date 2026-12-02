package com.lavacro.finances.domain.entities;

import com.lavacro.finances.dto.EntityDTO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EntityServiceTest {
	@Mock
	EntityRepository entityRepository;

	@Mock
	JdbcClient jdbcClient;

	@Test
	public void findEntitiesNeedingVectorSyncTest() {
		EntityService entityService = new EntityService(entityRepository, jdbcClient);
		List<EntityDTO> entityDTOs = new ArrayList<>();
		EntityDTO entityDTO = new EntityDTO();
		entityDTO.setId(1);
		entityDTOs.add(entityDTO);

		when(entityRepository.getStaleVectors(anyInt())).thenReturn(entityDTOs);
		List<Integer> result = entityService.findEntitiesNeedingVectorSync();

		Assertions.assertEquals(1, result.size());
	}
}
