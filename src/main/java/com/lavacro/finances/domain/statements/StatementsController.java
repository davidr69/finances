package com.lavacro.finances.domain.statements;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.ui.Model;

@Controller
@Slf4j
@RequiredArgsConstructor
public class StatementsController {
	private final StatementsService statementsService;

	@GetMapping(value = "/merge_statement")
	@PreAuthorize("hasAuthority('PERMISSION_MERGE_STATEMENT')")
	String mergeStatement(
			Model model,
			@RequestParam("year") Integer year,
			@RequestParam("account") Integer account
	) {
		log.info("Merge statement: year={}, account={}", year, account);
		model.addAttribute("statementData", statementsService.getStatement(account));
		return "merge_statement";
	}
}
