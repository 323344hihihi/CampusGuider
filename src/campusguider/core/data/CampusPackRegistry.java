package campusguider.core.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

/** 数据包注册表：扫描 packs/ 目录，按 id 加载不同学校的定制数据包。 */
public final class CampusPackRegistry {

    public static final String DEFAULT_PACK_ID = "upc-tangguwan";

    private final Path packsDir;

    public CampusPackRegistry() {
        this(Path.of("packs"));
    }

    public CampusPackRegistry(Path packsDir) {
        this.packsDir = packsDir;
    }

    public List<String> availablePackIds() {
        if (!Files.isDirectory(packsDir)) {
            return List.of();
        }
        List<String> ids = new ArrayList<>();
        try (Stream<Path> stream = Files.list(packsDir)) {
            stream.filter(Files::isDirectory)
                    .filter(dir -> Files.isRegularFile(dir.resolve("pack.json")))
                    .forEach(dir -> ids.add(dir.getFileName().toString()));
        } catch (IOException e) {
            return List.of();
        }
        Collections.sort(ids);
        return ids;
    }

    public CampusPack load(String id) throws IOException {
        Path file = packsDir.resolve(id).resolve("pack.json");
        if (Files.isRegularFile(file)) {
            return PackLoader.load(file);
        }
        return PackLoader.loadFromClasspath("/packs/" + id + "/pack.json");
    }

    public CampusPack loadDefault() throws IOException {
        List<String> ids = availablePackIds();
        if (ids.contains(DEFAULT_PACK_ID)) {
            return load(DEFAULT_PACK_ID);
        }
        if (!ids.isEmpty()) {
            return load(ids.get(0));
        }
        return PackLoader.loadFromClasspath("/packs/" + DEFAULT_PACK_ID + "/pack.json");
    }
}
