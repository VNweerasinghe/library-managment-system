package com.library.repository;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceException;
import org.hibernate.cfg.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class HibernateLibraryRepository implements LibraryRepository {
    private final EntityManagerFactory entityManagerFactory;

    public HibernateLibraryRepository(Path databasePath) throws SQLException {
        try {
            Path absolutePath = databasePath.toAbsolutePath();
            Files.createDirectories(absolutePath.getParent());

            Configuration configuration = new Configuration();
            configuration.setProperty("jakarta.persistence.jdbc.driver", "org.sqlite.JDBC");
            configuration.setProperty("jakarta.persistence.jdbc.url", "jdbc:sqlite:" + absolutePath);
            configuration.setProperty("jakarta.persistence.jdbc.user", "");
            configuration.setProperty("jakarta.persistence.jdbc.password", "");
            configuration.setProperty("hibernate.dialect", "org.hibernate.community.dialect.SQLiteDialect");
            configuration.setProperty("hibernate.hbm2ddl.auto", "update");
            configuration.setProperty("hibernate.show_sql", "false");
            configuration.setProperty("hibernate.format_sql", "true");
            configuration.setProperty("hibernate.connection.foreign_keys", "true");
            configuration.addAnnotatedClass(Book.class);
            configuration.addAnnotatedClass(Member.class);
            configuration.addAnnotatedClass(Loan.class);
            entityManagerFactory = configuration.buildSessionFactory();
        } catch (RuntimeException | IOException exception) {
            throw new SQLException("Could not prepare the Hibernate library database.", exception);
        }
    }

    private EntityManager createEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    public List<Book> findBooks() throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(
                    "select b from Book b order by lower(b.title)", Book.class).getResultList();
        } catch (PersistenceException exception) {
            throw new SQLException("Could not load books.", exception);
        }
    }

    public void createBook(Book book) throws SQLException {
        inTransaction(entityManager -> entityManager.persist(new Book(
                        book.bookId(), book.title(), book.author(), book.category(),
                        book.publishedYear(), book.quantity(), book.quantity())),
                "The book could not be saved.");
    }

    public void updateBook(Book book) throws SQLException {
        inTransaction(entityManager -> {
            Book managed = entityManager.find(Book.class, book.bookId(), LockModeType.PESSIMISTIC_WRITE);
            if (managed == null) {
                throw new IllegalArgumentException("The book no longer exists.");
            }
            managed.update(book.title(), book.author(), book.category(),
                    book.publishedYear(), book.quantity());
        }, "The book could not be updated.");
    }

    public void deleteBook(String bookId) throws SQLException {
        inTransaction(entityManager -> {
            Book book = entityManager.find(Book.class, bookId);
            if (book == null) {
                throw new IllegalArgumentException("The book no longer exists.");
            }
            long references = entityManager.createQuery(
                            "select count(l) from Loan l where l.book.bookId = :bookId", Long.class)
                    .setParameter("bookId", bookId)
                    .getSingleResult();
            if (references > 0) {
                throw new SQLException(
                        "This book has borrowing history and cannot be deleted.");
            }
            entityManager.remove(book);
        }, "The book could not be deleted.");
    }

    public List<Member> findMembers() throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(
                    "select m from Member m order by lower(m.fullName)", Member.class).getResultList();
        } catch (PersistenceException exception) {
            throw new SQLException("Could not load members.", exception);
        }
    }

    public void createMember(Member member) throws SQLException {
        inTransaction(entityManager -> entityManager.persist(member),
                "The member could not be saved.");
    }

    public void updateMember(Member member) throws SQLException {
        inTransaction(entityManager -> {
            Member managed = entityManager.find(Member.class, member.memberId(), LockModeType.PESSIMISTIC_WRITE);
            if (managed == null) {
                throw new IllegalArgumentException("The member no longer exists.");
            }
            managed.update(member.fullName(), member.email(), member.phone(), member.address());
        }, "The member could not be updated.");
    }

    public void deleteMember(String memberId) throws SQLException {
        inTransaction(entityManager -> {
            Member member = entityManager.find(Member.class, memberId);
            if (member == null) {
                throw new IllegalArgumentException("The member no longer exists.");
            }
            long references = entityManager.createQuery(
                            "select count(l) from Loan l where l.member.memberId = :memberId", Long.class)
                    .setParameter("memberId", memberId)
                    .getSingleResult();
            if (references > 0) {
                throw new SQLException(
                        "This member has borrowing history and cannot be deleted.");
            }
            entityManager.remove(member);
        }, "The member could not be deleted.");
    }

    public List<Loan> findLoans() throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(
                    "select l from Loan l order by l.issueDate desc, l.loanId desc", Loan.class).getResultList();
        } catch (PersistenceException exception) {
            throw new SQLException("Could not load borrowing history.", exception);
        }
    }

    public List<Loan> findActiveLoans() throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(
                    "select l from Loan l where l.returnDate is null "
                            + "order by l.issueDate desc, l.loanId desc",
                    Loan.class).getResultList();
        } catch (PersistenceException exception) {
            throw new SQLException("Could not load active loans.", exception);
        }
    }

    public void issueBook(String memberId, String bookId, LocalDate issueDate, LocalDate dueDate)
            throws SQLException {
        inTransaction(entityManager -> {
            Member member = entityManager.find(Member.class, memberId);
            if (member == null) {
                throw new IllegalArgumentException("The selected member no longer exists.");
            }
            Book book = entityManager.find(Book.class, bookId, LockModeType.PESSIMISTIC_WRITE);
            if (book == null) {
                throw new IllegalArgumentException("The selected book no longer exists.");
            }
            if (book.availableQuantity() < 1) {
                throw new IllegalArgumentException("The selected book is unavailable.");
            }

            Loan loan = new Loan(member, book, issueDate, dueDate);
            entityManager.persist(loan);
            book.issueCopy();
        }, "The book could not be issued.");
    }

    public void returnBook(long loanId, LocalDate returnDate) throws SQLException {
        inTransaction(entityManager -> {
            Loan loan = entityManager.find(Loan.class, loanId, LockModeType.PESSIMISTIC_WRITE);
            if (loan == null || loan.returnDate() != null) {
                throw new IllegalArgumentException("The selected loan is already returned or no longer exists.");
            }
            if (returnDate.isBefore(loan.issueDate())) {
                throw new IllegalArgumentException("The return date cannot be before the issue date.");
            }

            loan.markReturned(returnDate);
            loan.book().receiveCopy();
        }, "The return could not be recorded.");
    }

    public long countBooks() throws SQLException {
        return count("select count(b) from Book b", "Could not count books.");
    }

    public long countMembers() throws SQLException {
        return count("select count(m) from Member m", "Could not count members.");
    }

    public long countActiveLoans() throws SQLException {
        return count("select count(l) from Loan l where l.returnDate is null",
                "Could not count active loans.");
    }

    public long countOverdueLoans() throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(
                            "select count(l) from Loan l "
                                    + "where l.returnDate is null and l.dueDate < :today",
                            Long.class)
                    .setParameter("today", LocalDate.now())
                    .getSingleResult();
        } catch (PersistenceException exception) {
            throw new SQLException("Could not count overdue loans.", exception);
        }
    }

    private long count(String jpql, String error) throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            return entityManager.createQuery(jpql, Long.class).getSingleResult();
        } catch (PersistenceException exception) {
            throw new SQLException(error, exception);
        }
    }

    @FunctionalInterface
    private interface TransactionAction {
        void execute(EntityManager entityManager) throws SQLException;
    }

    private void inTransaction(TransactionAction action, String error) throws SQLException {
        try (EntityManager entityManager = createEntityManager()) {
            EntityTransaction transaction = entityManager.getTransaction();
            transaction.begin();
            try {
                action.execute(entityManager);
                transaction.commit();
            } catch (IllegalArgumentException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            } catch (PersistenceException | SQLException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                if (exception instanceof SQLException sqlException) {
                    throw sqlException;
                }
                throw new SQLException(error, exception);
            }
        }
    }

    @Override
    public void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
