package com.lavacro.finances.domain.accounts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("navHelper")
@RequiredArgsConstructor
public class NavHelper {
	private final AccountsService accountsService;

	List<AccountDTO> getAccounts() {
		return accountsService.findAllOrderByDescriptionAsc();
	}
}
