package com.laki.keyboard.ai.tools;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utility to merge tester dictionaries and generate Java classes into a ZIP file.
 */
public class DictionaryBuilder {
    private static final int MAX_WORDS_PER_CLASS = 700;
    // Relaxed pattern: Allow any character that isn't a space or newline for extraction
    private static final Pattern VALID_EXTRACTION_WORD = Pattern.compile("^[^\\s]+$");
    private static final String PACKAGE_NAME = "com.laki.keyboard.ai.dictionaries";

    public static void buildAndZipFromMap(Map<String, Integer> wordMap, File zipOutputFile) throws Exception {
        if (wordMap == null || wordMap.isEmpty()) {
            throw new Exception("Word map is null or empty");
        }
        
        Map<String, Long> masterMap = new HashMap<>();
        for (Map.Entry<String, Integer> entry : wordMap.entrySet()) {
            String word = entry.getKey().toLowerCase().trim();
            // Using relaxed pattern for extraction to catch as many words as possible
            if (VALID_EXTRACTION_WORD.matcher(word).matches()) {
                masterMap.put(word, (long) entry.getValue());
            }
        }
        
        if (masterMap.isEmpty()) {
            throw new Exception("No valid words found in the map after filtering");
        }
        
        generateZip(masterMap, zipOutputFile);
    }

    private static void generateZip(Map<String, Long> masterMap, File zipOutputFile) throws Exception {
        List<Map.Entry<String, Long>> sortedEntries = new ArrayList<>(masterMap.entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        FileOutputStream fos = null;
        ZipOutputStream zos = null;
        try {
            fos = new FileOutputStream(zipOutputFile);
            zos = new ZipOutputStream(fos);
            
            int classIndex = 1;
            for (int i = 0; i < sortedEntries.size(); i += MAX_WORDS_PER_CLASS) {
                int end = Math.min(i + MAX_WORDS_PER_CLASS, sortedEntries.size());
                List<Map.Entry<String, Long>> chunk = sortedEntries.subList(i, end);
                
                String className = "CommunityDictionary" + classIndex++;
                String classContent = generateClassContent(className, chunk);
                
                ZipEntry entry = new ZipEntry(className + ".java");
                zos.putNextEntry(entry);
                zos.write(classContent.getBytes());
                zos.closeEntry();
            }
        } catch (Exception e) {
            throw new Exception("Error during ZIP generation: " + e.getMessage());
        } finally {
            if (zos != null) {
                try { zos.close(); } catch (IOException ignored) {}
            }
            if (fos != null) {
                try { fos.close(); } catch (IOException ignored) {}
            }
        }
    }

    private static String generateClassContent(String className, List<Map.Entry<String, Long>> chunk) {
        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(PACKAGE_NAME).append(";\n\n");
        sb.append("public class ").append(className).append(" {\n");
        sb.append("    public static final String[] WORDS = {\n");
        for (int i = 0; i < chunk.size(); i++) {
            sb.append("        \"").append(chunk.get(i).getKey().replace("\"", "\\\"")).append("\"")
              .append(i == chunk.size() - 1 ? "" : ",").append(i % 5 == 0 ? "\n" : " ");
        }
        sb.append("\n    };\n\n");
        sb.append("    public static final int[] FREQUENCY = {\n");
        for (int i = 0; i < chunk.size(); i++) {
            sb.append("        ").append(chunk.get(i).getValue())
              .append(i == chunk.size() - 1 ? "" : ",").append(i % 10 == 0 ? "\n" : " ");
        }
        sb.append("\n    };\n");
        sb.append("}\n");
        return sb.toString();
    }
}

