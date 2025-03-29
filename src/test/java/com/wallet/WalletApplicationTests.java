package com.wallet;

import com.wallet.config.SecurityConfig;
import com.wallet.controllers.WalletController;
import com.wallet.dto.*;
import com.wallet.services.WalletService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WalletController.class)
@Import(SecurityConfig.class)
class WalletApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private WalletService walletService;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	@WithMockUser(username = "admin")
	void testCreateUser() throws Exception {
		CreateUserRequest request = new CreateUserRequest("John Doe", "john@example.com");

		when(walletService.createUser(any())).thenReturn("User created with ID: 1");

		mockMvc.perform(post("/wallet/users/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(content().string("User created with ID: 1"));
	}

	@Test
	@WithMockUser(username = "admin")
	void testCreateWallet() throws Exception {
		CreateWalletRequest request = new CreateWalletRequest(1L);

		when(walletService.createWallet(any())).thenReturn("Wallet created for user ID 1");

		mockMvc.perform(post("/wallet/create")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(content().string("Wallet created for user ID 1"));
	}

	@Test
	@WithMockUser(username = "admin")
	void testDeposit() throws Exception {
		DepositRequest request = new DepositRequest(1L, BigDecimal.valueOf(100));

		when(walletService.deposit(any())).thenReturn("Deposit completed for user ID 1");

		mockMvc.perform(post("/wallet/deposit")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(content().string("Deposit completed for user ID 1"));
	}

	@Test
	@WithMockUser(username = "admin")
	void testWithdraw() throws Exception {
		WithdrawRequest request = new WithdrawRequest(1L, BigDecimal.valueOf(50));

		when(walletService.withdraw(any())).thenReturn("Withdraw completed for user ID 1");

		mockMvc.perform(post("/wallet/withdraw")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(content().string("Withdraw completed for user ID 1"));
	}

	@Test
	@WithMockUser(username = "admin")
	void testTransfer() throws Exception {
		TransferRequest request = new TransferRequest(1L, 2L, BigDecimal.valueOf(50));

		when(walletService.transfer(any())).thenReturn("Transfer of R$50 from user 1 to user 2 completed.");

		mockMvc.perform(post("/wallet/transfer")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(request)))
				.andExpect(status().isOk())
				.andExpect(content().string("Transfer of R$50 from user 1 to user 2 completed."));
	}

	@Test
	@WithMockUser(username = "admin")
	void testGetBalance() throws Exception {
		when(walletService.getBalance(1L)).thenReturn(BigDecimal.valueOf(120));

		mockMvc.perform(get("/wallet/1/balance"))
				.andExpect(status().isOk())
				.andExpect(content().string("Current balance for user ID 1: R$ 120"));
	}

	@Test
	@WithMockUser(username = "admin")
	void testGetBalanceForPeriod() throws Exception {
		LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
		LocalDateTime end = LocalDateTime.of(2024, 1, 10, 0, 0);

		Map<String, Object> mockResponse = Map.of(
				"userId", 1,
				"saldoInicial", 100,
				"movimentadoNoPeriodo", 30,
				"saldoFinal", 130
		);

		when(walletService.getBalanceForPeriod(1L, start, end)).thenReturn(mockResponse);

		mockMvc.perform(get("/wallet/1/balance/period")
						.param("start", start.toString())
						.param("end", end.toString()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.saldoFinal").value(130));
	}
}
