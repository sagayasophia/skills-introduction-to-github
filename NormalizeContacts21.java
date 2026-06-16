package com.example.partd;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.;
import java.util.;
import java.util.stream.Collectors;
public class NormalizeContacts21 {
    record Contact(String name, String email, String domain) {}
    public static void main(String[] args) throws Exception {
        Path dir = Paths.get("out");
        Files.createDirectories(dir);
        Path input = dir.resolve("contacts.txt");
        Path csvOut = dir.resolve("contactsnormalized.csv");
        Path mdOut  = dir.resolve("contactsreport.md");
        seedIfMissing(input);
        List<String> lines = Files.readAllLines(input, StandardCharsets.UTF8);
        // Immutable transforms for normalization
        List<Contact> contacts = lines.stream()
                .map(String::strip)                         // trim whitespace
                .filter(s -> !s.isBlank())                  // drop blank lines
                .map(s -> s.replaceAll("\s+", " "))        // collapse internal spaces
                .map(NormalizeContacts21::toContact)
                .flatMap(Optional::stream)
                .collect(Collectors.toList());
        // Write CSV via StringBuilder (mutable builder)
        writeCsv(csvOut, contacts);
        // Write a simple Markdown report using text block + join
        writeMarkdown(mdOut, contacts);
        System.out.println("Normalized " + contacts.size() + " contacts.");
        System.out.println("CSV : " + csvOut.toAbsolutePath());
        System.out.println("MD  : " + mdOut.toAbsolutePath());
    }
    static Optional<Contact> toContact(String line) {
        // Expect "Name, Email"
        String[] parts = line.split(",", 2);
        if (parts.length < 2) return Optional.empty();
        String name  = parts[0].strip();
        String email = parts[1].strip().toLowerCase(Locale.ROOT);
        // Basic validation
        if (!email.contains("@")) return Optional.empty();
        String domain = email.substring(email.indexOf('@') + 1);
        return Optional.of(new Contact(name, email, domain));
    }
    static void writeCsv(Path file, List<Contact> contacts) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("name,email,domain\n");
        for (Contact c : contacts) {
            // Escape commas minimally (keeping it simple here)
            sb.append(escape(c.name())).append(',')
              .append(escape(c.email())).append(',')
              .append(escape(c.domain())).append('\n');
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATEEXISTING);
    }
    static void writeMarkdown(Path file, List<Contact> contacts) throws IOException {
        String tableHeader = """
                # Contacts Report
                | Name | Email | Domain |
                |------|-------|--------|
                """;
        String rows = contacts.stream()
                .map(c -> "| %s | %s | %s |".formatted(c.name(), c.email(), c.domain()))
                .collect(Collectors.joining("\n"));
        String md = tableHeader + rows + "\n";
        try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATEEXISTING)) {
            bw.write(md);
        }
    }
    static String escape(String s) {
        // Minimal CSV escaping example
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
    static void seedIfMissing(Path input) throws IOException {
        if (Files.exists(input)) return;
        List<String> sample = List.of(
                "  Asha   K   ,  asha.k@example.com   ",
                "Bala Sundar, bala@example.org",
                "Charan   , charan@retail.company",
                "  , invalid@example.com",                 // invalid (name empty)
                "Diana Prince, diana.finance@bank.com "
        );
        Files.write(input, sample, StandardCharsets.UTF8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        System.out.println("Seeded sample input: " + input.toAbsolutePath());
    }
}
