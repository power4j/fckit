package com.power4j.fist.boot.mybaits.crud;

import com.power4j.fist.boot.mybaits.crud.repository.People;
import com.power4j.fist.boot.mybaits.crud.repository.PeopleRepository;
import com.power4j.fist.data.domain.PageRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@SpringBootTest
@AutoConfigureTestDatabase
class RepositoryTransactionTest {

	@Autowired
	private PeopleRepository repository;

	@MockitoSpyBean
	private DataSource dataSource;

	@MockitoSpyBean
	private PlatformTransactionManager transactions;

	@Test
	void wrappersDoNotBorrowConnections() throws SQLException {
		clearInvocations(dataSource);
		repository.lambdaWrapper();
		repository.querying();
		repository.updating();
		verify(dataSource, never()).getConnection();
		verify(transactions, never()).getTransaction(any());
	}

	@Test
	void readsDoNotStartTransactions() {
		People person = People.of(-201L);
		repository.saveOne(person);
		verify(transactions).commit(any());
		clearInvocations(transactions);
		var filter = repository.lambdaWrapper().eq(People::getId, person.getId());
		assertEquals(person, repository.findOneById(person.getId()).orElseThrow());
		assertEquals(List.of(person), repository.findAllBy(PageRequest.of(1, 10), filter).getContent());
		assertEquals(1, repository.countBy(filter));
		verify(transactions, never()).getTransaction(any());
	}

	@Test
	void failedBatchRollsBackFlushedRows() {
		People person = People.of(-202L);
		assertThrows(DuplicateKeyException.class, () -> repository.saveAll(List.of(person, person), 1));
		assertTrue(repository.findOneById(person.getId()).isEmpty());
	}

	@Test
	void readsAndWritesJoinOuterTransaction() throws SQLException {
		People person = People.of(-203L);
		clearInvocations(dataSource);
		new TransactionTemplate(transactions).executeWithoutResult(status -> {
			repository.saveOne(person);
			assertTrue(repository.existsById(person.getId()));
			status.setRollbackOnly();
		});
		verify(dataSource).getConnection();
		assertTrue(repository.findOneById(person.getId()).isEmpty());
	}

}
