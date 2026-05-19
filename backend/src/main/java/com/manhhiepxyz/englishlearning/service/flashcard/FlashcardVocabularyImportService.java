package com.manhhiepxyz.englishlearning.service.flashcard;

import com.manhhiepxyz.englishlearning.dto.flashcard.admin.VocabularyImportResultDto;
import com.manhhiepxyz.englishlearning.entity.flashcard.FlashcardTopic;
import com.manhhiepxyz.englishlearning.entity.flashcard.VocabularyNotebookItem;
import com.manhhiepxyz.englishlearning.repository.flashcard.VocabularyNotebookItemRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FlashcardVocabularyImportService {

    private static final int MAX_ROWS = 500;
    private static final long MAX_FILE_BYTES = 5 * 1024 * 1024;

    private final FlashcardAdminService flashcardAdminService;
    private final VocabularyNotebookItemRepository notebookItemRepository;

    @Transactional
    public VocabularyImportResultDto importVocabulary(Long topicId, MultipartFile file) throws IOException {
        validateFile(file);
        FlashcardTopic topic = flashcardAdminService.getSystemTopicEntity(topicId);

        Set<String> existingWords = new HashSet<>();
        for (String word : notebookItemRepository.findActiveEnglishWordsByTopicIdAndUserIsNull(topicId)) {
            existingWords.add(word.toLowerCase(Locale.ROOT));
        }

        Set<String> batchWords = new HashSet<>();
        List<ParsedRow> rows = parseFile(file);

        int imported = 0;
        int skippedDuplicates = 0;
        int failed = 0;
        List<VocabularyImportResultDto.VocabularyImportErrorDto> errors = new ArrayList<>();

        int rowIndex = 0;
        for (ParsedRow row : rows) {
            rowIndex++;
            if (rowIndex > MAX_ROWS) {
                errors.add(VocabularyImportResultDto.VocabularyImportErrorDto.builder()
                        .row(rowIndex)
                        .message("Vuot gioi han " + MAX_ROWS + " dong moi lan import")
                        .build());
                failed++;
                break;
            }

            if (row.englishWord == null || row.englishWord.isBlank()) {
                errors.add(VocabularyImportResultDto.VocabularyImportErrorDto.builder()
                        .row(row.sourceRow)
                        .message("Thieu tu tieng Anh")
                        .build());
                failed++;
                continue;
            }
            if (row.vietnameseMeaning == null || row.vietnameseMeaning.isBlank()) {
                errors.add(VocabularyImportResultDto.VocabularyImportErrorDto.builder()
                        .row(row.sourceRow)
                        .message("Thieu nghia tieng Viet")
                        .build());
                failed++;
                continue;
            }

            String normalizedWord = row.englishWord.trim().toLowerCase(Locale.ROOT);
            if (existingWords.contains(normalizedWord) || batchWords.contains(normalizedWord)) {
                skippedDuplicates++;
                continue;
            }

            notebookItemRepository.save(VocabularyNotebookItem.builder()
                    .user(null)
                    .topic(topic)
                    .englishWord(row.englishWord.trim())
                    .vietnameseMeaning(row.vietnameseMeaning.trim())
                    .pronunciation(trimOrNull(row.pronunciation))
                    .exampleSentence(trimOrNull(row.exampleSentence))
                    .isActive(true)
                    .build());

            existingWords.add(normalizedWord);
            batchWords.add(normalizedWord);
            imported++;
        }

        return VocabularyImportResultDto.builder()
                .imported(imported)
                .skippedDuplicates(skippedDuplicates)
                .failed(failed)
                .errors(errors)
                .build();
    }

    public ByteArrayInputStream generateImportTemplate() throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Vocabulary");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("englishWord");
            header.createCell(1).setCellValue("vietnameseMeaning");
            header.createCell(2).setCellValue("pronunciation");
            header.createCell(3).setCellValue("exampleSentence");

            Row example = sheet.createRow(1);
            example.createCell(0).setCellValue("hello");
            example.createCell(1).setCellValue("xin chao");
            example.createCell(2).setCellValue("/həˈloʊ/");
            example.createCell(3).setCellValue("Hello, how are you?");

            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return new ByteArrayInputStream(out.toByteArray());
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File import khong duoc de trong");
        }
        if (file.getSize() > MAX_FILE_BYTES) {
            throw new IllegalArgumentException("File vuot qua 5MB");
        }
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase(Locale.ROOT) : "";
        if (!filename.endsWith(".xlsx") && !filename.endsWith(".xls") && !filename.endsWith(".csv")) {
            throw new IllegalArgumentException("Chi ho tro file .xlsx, .xls hoac .csv");
        }
    }

    private List<ParsedRow> parseFile(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase(Locale.ROOT) : "";
        if (filename.endsWith(".csv")) {
            return parseCsv(file);
        }
        return parseExcel(file);
    }

    private List<ParsedRow> parseExcel(MultipartFile file) throws IOException {
        List<ParsedRow> rows = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                return rows;
            }

            int startRow = 0;
            Row firstRow = sheet.getRow(0);
            if (firstRow != null && isHeaderRow(firstRow, formatter)) {
                startRow = 1;
            }

            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null || isEmptyRow(row, formatter)) {
                    continue;
                }
                rows.add(new ParsedRow(
                        i + 1,
                        cellValue(row.getCell(0), formatter),
                        cellValue(row.getCell(1), formatter),
                        cellValue(row.getCell(2), formatter),
                        cellValue(row.getCell(3), formatter)));
            }
        }
        return rows;
    }

    private List<ParsedRow> parseCsv(MultipartFile file) throws IOException {
        List<ParsedRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            int lineNum = 0;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (!headerSkipped && parts.length > 0
                        && "englishword".equalsIgnoreCase(parts[0].trim().replace("\"", ""))) {
                    headerSkipped = true;
                    continue;
                }
                rows.add(new ParsedRow(
                        lineNum,
                        getPart(parts, 0),
                        getPart(parts, 1),
                        getPart(parts, 2),
                        getPart(parts, 3)));
            }
        }
        return rows;
    }

    private boolean isHeaderRow(Row row, DataFormatter formatter) {
        String first = cellValue(row.getCell(0), formatter);
        return first != null && first.toLowerCase(Locale.ROOT).contains("english");
    }

    private boolean isEmptyRow(Row row, DataFormatter formatter) {
        return (cellValue(row.getCell(0), formatter) == null || cellValue(row.getCell(0), formatter).isBlank())
                && (cellValue(row.getCell(1), formatter) == null || cellValue(row.getCell(1), formatter).isBlank());
    }

    private String cellValue(Cell cell, DataFormatter formatter) {
        if (cell == null) {
            return null;
        }
        String value = formatter.formatCellValue(cell);
        return value != null ? value.trim() : null;
    }

    private String getPart(String[] parts, int index) {
        if (index >= parts.length) {
            return null;
        }
        String value = parts[index].trim();
        if (value.startsWith("\"") && value.endsWith("\"") && value.length() >= 2) {
            value = value.substring(1, value.length() - 1);
        }
        return value.isEmpty() ? null : value;
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private record ParsedRow(int sourceRow, String englishWord, String vietnameseMeaning,
            String pronunciation, String exampleSentence) {
    }
}
