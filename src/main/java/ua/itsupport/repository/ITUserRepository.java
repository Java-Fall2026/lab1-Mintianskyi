package ua.itsupport.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.model.ITUser;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ITUserRepository extends GenericRepository<ITUser> {

    private static final Logger log = LoggerFactory.getLogger(ITUserRepository.class);

    public ITUserRepository() {
        super("users", ITUser::getEmail);
    }

    public List<ITUser> sortByDepartmentAndNameDesc() {
        Comparator<ITUser> comparator = Comparator
                .comparing(ITUser::getDepartment, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                .thenComparing(
                        Comparator.comparing(ITUser::getFullName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                                .reversed()
                );
        List<ITUser> result = findAllSorted(comparator);
        log.info("Sort by department ASC then fullName DESC returned {} users", result.size());
        return result;
    }

    public List<ITUser> sortByEmail() {
        List<ITUser> result = findAllSorted(
                Comparator.comparing(ITUser::getEmail, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        );
        log.info("Sort by email returned {} users", result.size());
        return result;
    }

    public List<ITUser> findByNameFragment(String fragment) {
        String normalized = fragment == null ? "" : fragment.trim().toLowerCase();
        List<ITUser> matches = stream()
                .filter(u -> u.getFullName() != null && u.getFullName().toLowerCase().contains(normalized))
                .sorted(Comparator.comparing(ITUser::getFullName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .distinct()
                .toList();
        logSearchResult("name contains '" + fragment + "'", matches.size());
        return matches;
    }

    public List<ITUser> findByNameLengthRange(int minLength, int maxLength) {
        List<ITUser> matches = stream()
                .filter(u -> u.getFullName() != null)
                .filter(u -> {
                    int len = u.getFullName().trim().length();
                    return len >= minLength && len <= maxLength;
                })
                .sorted(Comparator.comparingInt(u -> u.getFullName().trim().length()))
                .toList();
        logSearchResult("name length in [" + minLength + ".." + maxLength + "]", matches.size());
        return matches;
    }

    public List<ITUser> findByDepartmentAndDomain(String department, String domainSuffix) {
        String deptNorm = department == null ? "" : department.trim().toLowerCase();
        String suffixNorm = domainSuffix == null ? "" : domainSuffix.trim().toLowerCase();
        List<ITUser> matches = stream()
                .filter(u -> u.getDepartment() != null && u.getDepartment().trim().toLowerCase().equals(deptNorm))
                .filter(u -> u.getEmail() != null && u.getEmail().trim().toLowerCase().endsWith(suffixNorm))
                .map(u -> u)
                .distinct()
                .toList();
        logSearchResult("department='" + department + "' AND email endsWith '" + domainSuffix + "'", matches.size());
        return matches;
    }

    public Optional<ITUser> findFirstByDepartment(String department) {
        String deptNorm = department == null ? "" : department.trim().toLowerCase();
        Optional<ITUser> found = stream()
                .filter(u -> u.getDepartment() != null && u.getDepartment().trim().toLowerCase().equals(deptNorm))
                .findFirst();
        if (found.isPresent()) {
            log.info("Single search for department '{}' found user '{}'", department, found.get().getEmail());
        } else {
            log.warn("Single search for department '{}' returned empty Optional", department);
        }
        return found;
    }

    public Map<String, List<ITUser>> groupByDepartment() {
        Map<String, List<ITUser>> grouped = stream()
                .collect(Collectors.groupingBy(
                        u -> u.getDepartment() == null ? "UNKNOWN" : u.getDepartment().trim()
                ));
        log.info("Grouped users into {} departments", grouped.size());
        return grouped;
    }

    public Map<String, Long> countByDepartment() {
        Map<String, Long> counts = stream()
                .collect(Collectors.groupingBy(
                        u -> u.getDepartment() == null ? "UNKNOWN" : u.getDepartment().trim(),
                        Collectors.counting()
                ));
        log.info("Counted users across {} departments", counts.size());
        return counts;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search by [{}] found 0 users", criteria);
        } else {
            log.info("Search by [{}] found {} users", criteria, count);
        }
    }
}