package ua.itsupport;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.repository.DuplicateIdentityException;
import ua.itsupport.repository.GenericRepository;
import ua.itsupport.repository.IdentityExtractor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GenericRepositoryTest {

    private GenericRepository<ITUser> newUsersRepo() {
        return new GenericRepository<>("Users", ITUser::toString);
    }

    private ITUser newUser() {
        return ITUser.of("test.user@corp.ua", "Тест Користувач", "IT");
    }

    @Test
    @DisplayName("Add and find an existing identity")
    void addAndFind() {
        GenericRepository<ITUser> repo = newUsersRepo();
        ITUser user = newUser();
        repo.add(user);

        assertEquals(Optional.of(user), repo.findByIdentity(user.toString()));
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("Return empty Optional when identity is missing")
    void missingIdentity() {
        assertTrue(newUsersRepo().findByIdentity("missing-key").isEmpty());
    }

    @Test
    @DisplayName("Throw DuplicateIdentityException on duplicate add")
    void duplicateAdd() {
        GenericRepository<ITUser> repo = new GenericRepository<>("Users", u -> "fixed-user-id");
        ITUser first = newUser();
        repo.add(first);

        DuplicateIdentityException error = assertThrows(
                DuplicateIdentityException.class,
                () -> repo.add(newUser())
        );
        assertTrue(error.getMessage().contains("Users"));
        assertInstanceOf(IllegalStateException.class, error);
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("addIfAbsent returns false without replacing existing value")
    void addIfAbsentDoesNotReplace() {
        GenericRepository<ITUser> repo = new GenericRepository<>("Users", u -> "fixed-user-id");
        ITUser first = newUser();
        repo.add(first);

        assertFalse(repo.addIfAbsent(first));
        assertFalse(repo.addIfAbsent(newUser()));
        assertEquals(1, repo.size());
        assertEquals(first, repo.findByIdentity("fixed-user-id").orElseThrow());
    }

    @Test
    @DisplayName("Remove existing and missing identities")
    void removeByIdentity() {
        GenericRepository<ITUser> repo = new GenericRepository<>("Users", u -> "fixed-user-id");
        ITUser user = newUser();
        repo.add(user);

        assertTrue(repo.removeByIdentity("fixed-user-id"));
        assertFalse(repo.removeByIdentity("fixed-user-id"));
        assertEquals(0, repo.size());
    }

    @Test
    @DisplayName("findAll returns an immutable list")
    void findAllIsImmutable() {
        GenericRepository<ITUser> repo = newUsersRepo();
        repo.add(newUser());

        List<ITUser> snapshot = repo.findAll();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(newUser()));
    }

    @Test
    @DisplayName("Repository supports multiple domain types via lambda extractor")
    void multipleDomainTypes() {
        GenericRepository<ITUser> users = newUsersRepo();
        GenericRepository<Technician> techs = new GenericRepository<>("Techs", Object::toString);

        ITUser user = newUser();
        Technician tech = new Technician("TECH-2", "Петро Сидоренко", 3);
        users.add(user);
        techs.add(tech);

        assertEquals(1, users.size());
        assertEquals(1, techs.size());
    }

    @Test
    @DisplayName("Reject null items, blank identities, null collection, and invalid constructor args")
    void invalidInputs() {
        GenericRepository<ITUser> repo = newUsersRepo();
        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
        assertThrows(IllegalArgumentException.class, () -> repo.addIfAbsent(null));
        assertThrows(IllegalArgumentException.class, () -> repo.addAll(null));

        IdentityExtractor<ITUser> blankExtractor = u -> "  ";
        GenericRepository<ITUser> badRepo = new GenericRepository<>("Bad", blankExtractor);
        assertThrows(IllegalArgumentException.class, () -> badRepo.add(newUser()));
        assertEquals(0, badRepo.size());

        assertThrows(IllegalArgumentException.class,
                () -> new GenericRepository<ITUser>(" ", ITUser::toString));
        assertThrows(IllegalArgumentException.class,
                () -> new GenericRepository<ITUser>("Users", null));
    }
}