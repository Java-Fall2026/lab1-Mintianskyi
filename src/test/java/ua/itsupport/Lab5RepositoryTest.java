package ua.itsupport;

import org.junit.jupiter.api.Test;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.repository.ITUserRepository;
import ua.itsupport.repository.SortOrder;
import ua.itsupport.repository.TechnicianRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class Lab5RepositoryTest {

    @Test
    void naturalOrderSortingWorksWithCollectionsSort() {
        Technician tHigh = new Technician("T-3", "Олег", 5);
        Technician tLow = new Technician("T-1", "Андрій", 1);
        Technician tMid = new Technician("T-2", "Богдан", 3);

        List<Technician> list = new ArrayList<>(List.of(tHigh, tLow, tMid));
        Collections.sort(list);

        assertEquals(List.of(tLow, tMid, tHigh), list);
    }

    @Test
    void multiLevelComparatorOrdersBySecondaryKeyWhenPrimaryEqual() {
        TechnicianRepository repo = new TechnicianRepository();
        Technician zUser = new Technician("T-2", "Зенон", 4);
        Technician aUser = new Technician("T-1", "Андрій", 4);
        repo.addAll(List.of(zUser, aUser));

        List<Technician> sorted = repo.sortBySkillDescThenName();
        assertEquals(List.of(aUser, zUser), sorted);
    }

    @Test
    void findAllSortedByIdentityAscAndDescAreReversed() {
        ITUserRepository repo = new ITUserRepository();
        repo.addAll(List.of(
                ITUser.of("c@corp.ua", "User C", "IT"),
                ITUser.of("a@corp.ua", "User A", "IT"),
                ITUser.of("b@corp.ua", "User B", "IT")
        ));

        List<ITUser> asc = repo.findAllSortedByIdentity(SortOrder.ASC);
        List<ITUser> desc = repo.findAllSortedByIdentity(SortOrder.DESC);

        assertEquals(asc.reversed(), desc);
    }

    @Test
    void comparatorHandlesSubUnitDifferencesWithoutOverflowOrRoundingLoss() {
        Comparator<Double> priceComparator = Double::compare;
        double a = 19.99;
        double b = 20.49;

        assertTrue(priceComparator.compare(a, b) < 0);
        assertTrue(priceComparator.compare(b, a) > 0);
        assertEquals(0, priceComparator.compare(19.99, 19.99));
    }

    @Test
    void treeSetWithInconsistentComparatorDropsSecondEqualElement() {
        Set<Technician> set = new TreeSet<>(Comparator.comparingInt(Technician::getSkillLevel));
        Technician first = new Technician("T-1", "Перший", 3);
        Technician second = new Technician("T-2", "Другий", 3);

        assertNotEquals(first, second);
        set.add(first);
        set.add(second);

        assertEquals(1, set.size());
    }

    @Test
    void rangeSearchExcludesOutOfBoundsValues() {
        TechnicianRepository repo = new TechnicianRepository();
        repo.addAll(List.of(
                new Technician("T-1", "One", 1),
                new Technician("T-2", "Two", 2),
                new Technician("T-3", "Three", 3),
                new Technician("T-4", "Four", 4)
        ));

        List<Technician> range = repo.findBySkillRange(2, 3);
        assertEquals(2, range.size());
        assertTrue(range.stream().noneMatch(t -> t.getSkillLevel() == 1 || t.getSkillLevel() == 4));
    }

    @Test
    void twoConditionSearchExcludesPartialMatches() {
        ITUserRepository repo = new ITUserRepository();
        ITUser bothMatch = ITUser.of("dev@corp.ua", "Dev One", "Engineering");
        ITUser onlyDept = ITUser.of("dev@other.org", "Dev Two", "Engineering");
        ITUser onlyDomain = ITUser.of("hr@corp.ua", "HR One", "HR");
        repo.addAll(List.of(bothMatch, onlyDept, onlyDomain));

        List<ITUser> result = repo.findByDepartmentAndDomain("Engineering", "@corp.ua");
        assertEquals(List.of(bothMatch), result);
    }

    @Test
    void singleSearchReturnsEmptyOptionalWhenNoMatches() {
        TechnicianRepository repo = new TechnicianRepository();
        repo.add(new Technician("T-1", "Тест", 2));

        Optional<Technician> missing = repo.findFirstByTechCode("T-999");
        assertTrue(missing.isEmpty());
    }

    @Test
    void groupingByReturnsExpectedGroupCountAndGroupSize() {
        ITUserRepository repo = new ITUserRepository();
        repo.addAll(List.of(
                ITUser.of("u1@corp.ua", "U1", "IT"),
                ITUser.of("u2@corp.ua", "U2", "IT"),
                ITUser.of("u3@corp.ua", "U3", "HR")
        ));

        Map<String, List<ITUser>> groups = repo.groupByDepartment();
        assertEquals(2, groups.size());
        assertEquals(2, groups.get("IT").size());
    }

    @Test
    void aggregationOnEmptyRepositoryDoesNotFail() {
        TechnicianRepository emptyRepo = new TechnicianRepository();
        assertEquals(0, emptyRepo.totalSkillLevel());
    }

    @Test
    void reusingConsumedStreamThrowsIllegalStateException() {
        ITUserRepository repo = new ITUserRepository();
        repo.add(ITUser.of("u1@corp.ua", "U1", "IT"));

        Stream<ITUser> stream = repo.stream();
        assertEquals(1L, stream.count());
        assertThrows(IllegalStateException.class, stream::count);
    }
}