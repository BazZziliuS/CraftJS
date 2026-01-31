package org.cloudea.craftjs.export;

public record ExportResult(boolean success, String code, String errorMessage) {
    public static ExportResult success(String code) {
        return new ExportResult(true, code, "");
    }

    public static ExportResult error(String errorMessage) {
        return new ExportResult(false, "", errorMessage);
    }
}
