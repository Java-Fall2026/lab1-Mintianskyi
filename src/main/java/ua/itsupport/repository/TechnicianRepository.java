package ua.itsupport.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.model.Technician;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class TechnicianRepository extends GenericRepository<Technician> {

    private static final Logger log = LoggerFactory.getLogger(TechnicianRepository.class);

    public TechnicianRepository() {
        super("technicians", Technician::getTechCode);
    }

    public List<Technician> sortBySkillDescThenName() {
        Comparator<Technician> comparator = Comparator
                .comparingInt(Technician::getSkillLevel)
                .reversed()
                .thenComparing(Technician::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        List<Technician> result = findAllSorted(comparator);
        log.info("Sort by skillLevel DESC then name returned {} technicians", result.size());
        return result;
    }

    public List<Technician> sortByCode() {
        List<Technician> result = findAllSorted(
                Comparator.comparing(Technician::getTechCode, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        );
        log.info("Sort by techCode returned {} technicians", result.size());
        return result;
    }

    public List<Technician> findByNamePrefix(String prefix, int maxResults) {
        String prefixNorm = prefix == null ? "" : prefix.trim().toLowerCase();
        int limitValue = Math.max(0, maxResults);
        List<Technician> matches = stream()
                .filter(t -> t.getName() != null && t.getName().trim().toLowerCase().startsWith(prefixNorm))
                .sorted(Comparator.comparing(Technician::getName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .distinct()
                .limit(limitValue)
                .toList();
        logSearchResult("name startsWith '" + prefix + "' (limit " + limitValue + ")", matches.size());
        return matches;
    }

    public List<Technician> findBySkillRange(int minSkill, int maxSkill) {
        List<Technician> matches = stream()
                .filter(t -> t.getSkillLevel() >= minSkill && t.getSkillLevel() <= maxSkill)
                .sorted(Comparator.comparingInt(Technician::getSkillLevel))
                .toList();
        logSearchResult("skillLevel in [" + minSkill + ".." + maxSkill + "]", matches.size());
        return matches;
    }

    public List<Technician> findByMinSkillAndCodePrefix(int minSkill, String codePrefix) {
        String codeNorm = codePrefix == null ? "" : codePrefix.trim().toLowerCase();
        List<Technician> matches = stream()
                .filter(t -> t.getSkillLevel() >= minSkill)
                .filter(t -> t.getTechCode() != null && t.getTechCode().trim().toLowerCase().startsWith(codeNorm))
                .map(t -> t)
                .toList();
        logSearchResult("skillLevel >= " + minSkill + " AND code startsWith '" + codePrefix + "'", matches.size());
        return matches;
    }

    public Optional<Technician> findFirstByTechCode(String techCode) {
        String codeNorm = techCode == null ? "" : techCode.trim();
        Optional<Technician> found = stream()
                .filter(t -> codeNorm.equals(t.getTechCode()))
                .findFirst();
        if (found.isPresent()) {
            log.info("Single search for techCode '{}' found technician", techCode);
        } else {
            log.warn("Single search for techCode '{}' returned empty Optional", techCode);
        }
        return found;
    }

    public int totalSkillLevel() {
        int total = stream()
                .mapToInt(Technician::getSkillLevel)
                .reduce(0, Integer::sum);
        log.info("Aggregated total skillLevel across technicians: {}", total);
        return total;
    }

    private void logSearchResult(String criteria, int count) {
        if (count == 0) {
            log.warn("Search by [{}] found 0 technicians", criteria);
        } else {
            log.info("Search by [{}] found {} technicians", criteria, count);
        }
    }
}