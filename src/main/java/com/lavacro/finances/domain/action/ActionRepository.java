package com.lavacro.finances.domain.action;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.ListPagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.Date;
import java.util.List;

@Repository
interface ActionRepository extends ListCrudRepository<ActionDTO, Integer>, ListPagingAndSortingRepository<ActionDTO, Integer> {
	@Query("""
		SELECT COALESCE(SUM(amount), 0)
		FROM action
		WHERE account = :account AND visible = 't' AND mydate < :date
	""")
	BigDecimal sumUpToDate(@Param("account") int account, @Param("date") LocalDate date);

	@Query("""
		SELECT COALESCE(SUM(amount), 0)
		FROM action
		WHERE account = :account AND reconciled='t'
	""")
	BigDecimal sumForAccount(@Param("account") int account);

	@Query("""
		SELECT act.sequence, act.amount, act.mydate, act.reference,
			COALESCE(act.reconciled, false) AS reconciled, COALESCE(act.visible, false) AS visible,
			e.description AS entity, trn.description AS method
		FROM action act
		JOIN entities e ON act.entity = e.id
		JOIN trans_type trn on act.method = trn.id
		WHERE act.account = :account AND act.mydate BETWEEN :fromDate AND :toDate
		ORDER BY mydate, amount DESC, e.description
	""")
	List<RowsForDates> oneAccountWithinDate(@Param("account") int account, @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
}

record RowsForDates(
	int sequence,
	BigDecimal amount,
	LocalDate mydate,
	String reference,
	boolean reconciled,
	boolean visible,
	String entity,
	String method
) { }
