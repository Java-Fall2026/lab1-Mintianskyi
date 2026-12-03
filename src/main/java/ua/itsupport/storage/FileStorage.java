package ua.itsupport.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FileStorage<T> {

    private final Class<T> type;
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileStorage(Class<T> type) {
        this.type = Objects.requireNonNull(type, "Тип сутності не може бути null");
        this.jsonMapper = configureMapper(JsonMapper.builder().addModule(new JavaTimeModule()).build());
        this.yamlMapper = configureMapper(YAMLMapper.builder().addModule(new JavaTimeModule()).build());
    }

    private ObjectMapper configureMapper(ObjectMapper mapper) {
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        return mapper;
    }

    private ObjectMapper mapperFor(Path file) {
        return switch (DataFormat.fromPath(file)) {
            case JSON -> jsonMapper;
            case YAML -> yamlMapper;
        };
    }

    public List<T> load(Path file) throws IOException {
        Objects.requireNonNull(file, "Шлях до файлу не може бути null");
        ObjectMapper mapper = mapperFor(file);
        var collectionType = mapper.getTypeFactory().constructCollectionType(List.class, type);
        return mapper.readValue(file.toFile(), collectionType);
    }

    public void save(Path file, List<T> items) throws IOException {
        Objects.requireNonNull(file, "Шлях до файлу не може бути null");
        Objects.requireNonNull(items, "Список елементів не може бути null");
        ObjectMapper mapper = mapperFor(file);
        mapper.writeValue(file.toFile(), items);
    }
}