import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {

    }
}

interface Cabinet {
    // zwraca dowolny element o podanej nazwie
    Optional<Folder>
    findFolderByName(String name);
    // zwraca wszystkie foldery podanego rozmiaru SMALL/MEDIUM/LARGE
    List<Folder> findFoldersBySize(String size);
    //zwraca liczbę wszystkich obiektów tworzących strukturę
    int count();
}

interface Folder {
    String getName();
    String getSize();
}

interface MultiFolder extends Folder {
    List<Folder> getFolders();
}

class FileCabinet implements Cabinet {
    private final List<Folder> folders;

    public FileCabinet(List<Folder> folders) {
        this.folders = (folders == null) ? Collections.emptyList() : new ArrayList<>(folders);
    }

    @Override
    public Optional<Folder> findFolderByName(String name) {
        if (name == null) return Optional.empty();
        final String match = name.trim();
        if (match.isEmpty()) return Optional.empty();

        return streamAll()
                .filter(f -> {
                    String n = f.getName();
                    return n != null && n.equals(match);
                })
                .findFirst();
    }

    @Override
    public List<Folder> findFoldersBySize(String size) {
        if (size == null) return Collections.emptyList();
        final String match = size.trim();
        if (match.isEmpty()) return Collections.emptyList();

        return streamAll()
                .filter(f -> {
                    String s = f.getSize();
                    return s != null && s.equalsIgnoreCase(match);
                })
                .collect(Collectors.toList());
    }

    @Override
    public int count() {
        return (int) streamAll().count();
    }

    private Stream<Folder> streamAll() {
        List<Folder> all = new ArrayList<>();
        Deque<Folder> stack = new ArrayDeque<>(folders);
        while (!stack.isEmpty()) {
            Folder current = stack.pop();
            if (current == null) continue;
            all.add(current);
            if (current instanceof MultiFolder mf) {
                List<Folder> children = mf.getFolders();
                if (children != null) {
                    for (Folder child : children) if (child != null) stack.push(child);
                }
            }
        }
        return all.stream();
    }
}
