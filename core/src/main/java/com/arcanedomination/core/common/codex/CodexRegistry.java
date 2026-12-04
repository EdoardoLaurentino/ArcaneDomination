package com.arcanedomination.core.common.codex;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;

public final class CodexRegistry {
    public record Icon(String item, String count) {}
    public record Page(String title, List<String> paragraphs, List<Icon> icons) {}
    public record Chapter(String title, List<Page> pages) {}
    public record Entry(String id, Class<?> owner, String resource, Supplier<Map<String,String>> values) {}
    private static final Map<String,Entry> ENTRIES = new TreeMap<>();
    private static final Gson GSON = new Gson();
    private CodexRegistry() {}
    public static synchronized void register(String id, Class<?> owner, String resource, Supplier<Map<String,String>> values) {
        if (ENTRIES.putIfAbsent(id,new Entry(id,owner,resource,values)) != null) throw new IllegalArgumentException("Duplicate codex chapter: "+id);
    }
    public static synchronized List<Entry> entries() { return List.copyOf(ENTRIES.values()); }
    public static Chapter load(Entry entry) {
        try (var stream = entry.owner().getResourceAsStream(entry.resource())) {
            if (stream == null) throw new IllegalStateException("Missing codex resource: "+entry.resource());
            try (var reader = new InputStreamReader(stream,StandardCharsets.UTF_8)) {
                Chapter chapter = GSON.fromJson(reader,Chapter.class);
                if (chapter == null || chapter.title()==null || chapter.pages()==null || chapter.pages().isEmpty()) throw new IllegalArgumentException("Empty chapter");
                return chapter;
            }
        } catch (Exception e) {
            return new Chapter(entry.id(),List.of(new Page("Chapter unavailable",List.of("Could not load "+entry.resource()),List.of())));
        }
    }
    public static String resolve(String text, Map<String,String> values) {
        if (text==null) return "";
        for (var entry : values.entrySet()) text=text.replace("${"+entry.getKey()+"}",entry.getValue());
        return text;
    }
}
