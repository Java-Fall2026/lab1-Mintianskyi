package ua.itsupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.model.ITUser;
import ua.itsupport.model.Technician;
import ua.itsupport.repository.ITUserRepository;
import ua.itsupport.repository.SortOrder;
import ua.itsupport.repository.TechnicianRepository;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        ITUserRepository userRepo = new ITUserRepository();
        userRepo.addAll(List.of(
                ITUser.of("ivan@corp.ua", "Іван Петренко", "Engineering"),
                ITUser.of("olena@corp.ua", "Олена Коваленко", "Engineering"),
                ITUser.of("taras@corp.ua", "Тарас Шевченко", "Support"),
                ITUser.of("anna@corp.ua", "Анна Бондар", "HR")
        ));

        TechnicianRepository techRepo = new TechnicianRepository();
        techRepo.addAll(List.of(
                new Technician("TECH-03", "Олександр Мельник", 5),
                new Technician("TECH-01", "Богдан Коваль", 2),
                new Technician("TECH-04", "Дмитро Ткаченко", 5),
                new Technician("TECH-02", "Віктор Савченко", 3)
        ));

        List<Technician> naturalSortedTechs = new ArrayList<>(techRepo.findAll());
        Collections.sort(naturalSortedTechs);
        System.out.println("Природний порядок техніків: " + naturalSortedTechs);

        System.out.println("Техніки (skill DESC, name ASC): " + techRepo.sortBySkillDescThenName());
        System.out.println("Користувачі (dept ASC, name DESC): " + userRepo.sortByDepartmentAndNameDesc());

        System.out.println("ID ASC: " + userRepo.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println("ID DESC: " + userRepo.findAllSortedByIdentity(SortOrder.DESC));

        Set<Technician> skillTreeSet = new TreeSet<>(Comparator.comparingInt(Technician::getSkillLevel));
        skillTreeSet.add(new Technician("T-10", "Перший з рівнем 4", 4));
        skillTreeSet.add(new Technician("T-20", "Другий з рівнем 4", 4));
        System.out.println("TreeSet з компаратором по skillLevel (розмір = " + skillTreeSet.size() + "): " + skillTreeSet);

        System.out.println("Пошук за фрагментом імені 'енк': " + userRepo.findByNameFragment("енк"));
        System.out.println("Пошук за довжиною імені [10..15]: " + userRepo.findByNameLengthRange(10, 15));
        System.out.println("Пошук за відділом і доменом: " + userRepo.findByDepartmentAndDomain("Engineering", "@corp.ua"));
        System.out.println("Пошук техніків за рівнем [2..4]: " + techRepo.findBySkillRange(2, 4));
        System.out.println("Пошук техніків за рівнем >= 3 і кодом 'TECH-': " + techRepo.findByMinSkillAndCodePrefix(3, "TECH-"));
        System.out.println("Пошук техніків за префіксом імені з лімітом 1: " + techRepo.findByNamePrefix("О", 1));

        Optional<ITUser> missingUser = userRepo.findFirstByDepartment("Finance");
        String missingLabel = missingUser
                .map(ITUser::getEmail)
                .orElse("Користувача у відділі Finance не знайдено");
        System.out.println("Результат відсутнього пошуку: " + missingLabel);

        Map<String, List<ITUser>> groupedUsers = userRepo.groupByDepartment();
        Map<String, Long> countByDept = userRepo.countByDepartment();
        int totalSkill = techRepo.totalSkillLevel();
        System.out.println("Групування за відділами: " + groupedUsers);
        System.out.println("Кількість по відділах: " + countByDept);
        System.out.println("Сумарний skillLevel техніків: " + totalSkill);

        Stream<ITUser> userStream = userRepo.stream();
        long firstPassCount = userStream.count();
        System.out.println("Перший прохід по стріму: " + firstPassCount);
        try {
            long secondPassCount = userStream.count();
            System.out.println("Другий прохід: " + secondPassCount);
        } catch (IllegalStateException ex) {
            log.error("Attempted to reuse an already consumed stream: {}", ex.getMessage());
            System.out.println("Повторне використання стріму перехоплено: " + ex.getMessage());
        }
    }
}