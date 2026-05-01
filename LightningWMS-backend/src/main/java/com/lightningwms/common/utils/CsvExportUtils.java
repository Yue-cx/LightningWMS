package com.lightningwms.common.utils;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class CsvExportUtils {

    private CsvExportUtils() {
    }

    public static void writeCsv(HttpServletResponse response, String fileName, List<String> headers, List<List<String>> rows) throws IOException {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader(
            "Content-Disposition",
            "attachment; filename*=UTF-8''" + URLEncoder.encode(fileName, StandardCharsets.UTF_8)
        );

        StringBuilder builder = new StringBuilder();
        builder.append('\uFEFF');
        builder.append(toCsvLine(headers)).append('\n');
        for (List<String> row : rows) {
            builder.append(toCsvLine(row)).append('\n');
        }

        response.getOutputStream().write(builder.toString().getBytes(StandardCharsets.UTF_8));
        response.getOutputStream().flush();
    }

    private static String toCsvLine(List<String> values) {
        return values.stream()
            .map(CsvExportUtils::escape)
            .reduce((left, right) -> left + "," + right)
            .orElse("");
    }

    private static String escape(String value) {
        String normalized = value == null ? "" : value;
        return "\"" + normalized.replace("\"", "\"\"") + "\"";
    }
}
