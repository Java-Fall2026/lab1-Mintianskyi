package ua.itsupport.storage;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.itsupport.repository.DuplicateIdentityException;
import ua.itsupport.repository.GenericRepository;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class DataLoader<T> {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final FileStorage<T> storage;
    private final Validator validator;

    public DataLoader(FileStorage<T> storage, Validator validator) {
        this.storage = Objects.requireNonNull(storage, "FileStorage не може бути null");
        this.validator = Objects.requireNonNull(validator, "Validator не може бути null");
    }

    public LoadResult<T> loadInto(Path file, GenericRepository<T> repository) {
        Objects.requireNonNull(file, "Шлях до файлу не може бути null");
        Objects.requireNonNull(repository, "Репозиторій не може бути null");

        List<LoadResult.RejectedRecord> rejected = new ArrayList<>();
        List<T> loadedItems;

        try {
            loadedItems = storage.load(file);
        } catch (IOException | RuntimeException ex) {
            log.error("Не вдалося прочитати файл '{}': {}", file, ex.getMessage());
            rejected.add(new LoadResult.RejectedRecord(0, "file", "Помилка читання файлу: " + ex.getMessage()));
            return new LoadResult<>(0, 0, List.copyOf(rejected));
        }

        int readCount = loadedItems.size();
        int addedCount = 0;

        for (int i = 0; i < loadedItems.size(); i++) {
            int recordNumber = i + 1;
            T item = loadedItems.get(i);

            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                for (ConstraintViolation<T> v : violations) {
                    String field = v.getPropertyPath().toString().isBlank()
                            ? item.getClass().getSimpleName()
                            : v.getPropertyPath().toString();
                    LoadResult.RejectedRecord rec = new LoadResult.RejectedRecord(recordNumber, field, v.getMessage());
                    rejected.add(rec);
                    log.warn("Відкинуто запис #{} у файлі '{}': поле='{}', причина='{}'",
                            recordNumber, file.getFileName(), rec.field(), rec.message());
                }
                continue;
            }

            try {
                repository.add(item);
                addedCount++;
            } catch (DuplicateIdentityException ex) {
                LoadResult.RejectedRecord rec = new LoadResult.RejectedRecord(
                        recordNumber, "identity", "Дублікат ідентичності: " + ex.getMessage()
                );
                rejected.add(rec);
                log.warn("Відкинуто дублікат #{} у файлі '{}': {}", recordNumber, file.getFileName(), rec.message());
            }
        }

        log.info("Файл '{}': прочитано={}, додано={}, відкинуто={}",
                file.getFileName(), readCount, addedCount, rejected.size());

        return new LoadResult<>(readCount, addedCount, List.copyOf(rejected));
    }
}