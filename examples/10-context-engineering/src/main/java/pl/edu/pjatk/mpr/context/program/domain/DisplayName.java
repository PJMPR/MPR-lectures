package pl.edu.pjatk.mpr.context.program.domain;

public record DisplayName(String value) {
    // Celowo niepełna implementacja: napraw ją zgodnie z testem i promptem.
    public static DisplayName of(String value) {
        return new DisplayName(value);
    }
}
