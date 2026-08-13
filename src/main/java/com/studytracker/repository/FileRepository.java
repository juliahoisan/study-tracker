package com.studytracker.repository;

import java.io.*;
import java.nio.file.*;
import java.util.*;


public abstract class FileRepository<T> {

    protected final String filePath;
    protected final List<T> items = new ArrayList<>();

    protected FileRepository(String filePath) {
        this.filePath = filePath;
        ensureFileExists();
        load();
    }

    protected abstract String toLine(T item);

    protected abstract T fromLine(String line);

    protected abstract int getId(T item);

    protected abstract void setId(T item, int id);

    private void ensureFileExists() {
        try {
            Path path = Paths.get(filePath);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                Files.createFile(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create data file: " + filePath, e);
        }
    }

    protected void load() {
        items.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                try {
                    items.add(fromLine(line));
                } catch (Exception e) {
                    System.out.println("Skipped damaged line " + filePath + ": " + line);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Reading file error: " + filePath, e);
        }
    }

    public void save() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (T item : items) {
                writer.write(toLine(item));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Writing file error: " + filePath, e);
        }
    }

    public List<T> findAll() {
        return new ArrayList<>(items);
    }

    public Optional<T> findById(int id) {
        return items.stream().filter(i -> getId(i) == id).findFirst();
    }

    public boolean existsById(int id) {
        return findById(id).isPresent();
    }

    public T add(T item) {
        int newId = items.stream().mapToInt(this::getId).max().orElse(0) + 1;
        setId(item, newId);
        items.add(item);
        save();
        return item;
    }

    public boolean update(T item) {
        int id = getId(item);
        for (int i = 0; i < items.size(); i++) {
            if (getId(items.get(i)) == id) {
                items.set(i, item);
                save();
                return true;
            }
        }
        return false;
    }

    public boolean deleteById(int id) {
        boolean removed = items.removeIf(i -> getId(i) == id);
        if (removed) {
            save();
        }
        return removed;
    }

    public int count() {
        return items.size();
    }
}