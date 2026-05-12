package org.neonark.cli.service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.neonark.cli.model.Warden;

public class WardenService {

    private static final String CSV_RESOURCE = "wardens.csv";

    private final List<Warden> seedWardens;
    private final List<Warden> sessionWardens = new ArrayList<>();
    private long nextId;

    public WardenService() {
        List<Warden> loaded = loadCsv();
        this.seedWardens = Collections.unmodifiableList(loaded);
        this.nextId = seedWardens.stream().mapToLong(Warden::getId).max().orElse(0L) + 1;
    }

    // -------------------------------------------------------------------------
    // CSV loading
    // -------------------------------------------------------------------------

    private List<Warden> loadCsv() {
        List<Warden> wardens = new ArrayList<>();
        try (BufferedReader reader = openReader()) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (!headerSkipped) { headerSkipped = true; continue; }
                if (line.isBlank()) continue;
                Warden w = parseLine(line);
                if (w != null) wardens.add(w);
            }
        } catch (IOException e) {
            System.err.println("  [WARNING] Unable to load seed data from " + CSV_RESOURCE
                    + ": " + e.getMessage());
            System.err.println("  [WARNING] Ensure wardens.csv is present in the run directory or classpath.");
        }
        return wardens;
    }

    private BufferedReader openReader() throws IOException {
        // 1. Try classpath (works when compiled with resources on classpath)
        InputStream is = getClass().getClassLoader().getResourceAsStream(CSV_RESOURCE);
        if (is != null) {
            return new BufferedReader(new InputStreamReader(is));
        }
        // 2. Try current working directory
        File f = new File(CSV_RESOURCE);
        if (f.exists()) {
            return new BufferedReader(new FileReader(f));
        }
        // 3. Try one level up (running from bin/)
        File parent = new File("../" + CSV_RESOURCE);
        if (parent.exists()) {
            return new BufferedReader(new FileReader(parent));
        }
        throw new IOException("wardens.csv not found on classpath or filesystem.");
    }

    private Warden parseLine(String line) {
        // Simple CSV split — our seed data has no commas inside fields
        String[] p = line.split(",", -1);
        if (p.length < 12) return null;
        try {
            return new Warden(
                Long.parseLong(p[0].trim()),
                p[1].trim(), p[2].trim(), p[3].trim(),
                p[4].trim(), p[5].trim(), p[6].trim(),
                p[7].trim(), p[8].trim(), p[9].trim(),
                p[10].trim(), p[11].trim()
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // Query methods
    // -------------------------------------------------------------------------

    public List<Warden> getAllWardens() {
        List<Warden> all = new ArrayList<>(seedWardens);
        all.addAll(sessionWardens);
        return Collections.unmodifiableList(all);
    }

    public int getSeedCount()    { return seedWardens.size(); }
    public int getSessionCount() { return sessionWardens.size(); }

    public boolean isEmailDuplicate(String email) {
        return getAllWardens().stream()
                .anyMatch(w -> w.getEmail().equalsIgnoreCase(email.trim()));
    }

    public boolean isIdentifierDuplicate(String type, String value) {
        return getAllWardens().stream()
                .anyMatch(w -> w.getIdentifierType().equalsIgnoreCase(type)
                            && w.getIdentifierValue().equalsIgnoreCase(value));
    }

    public Optional<Warden> findById(long id) {
        return getAllWardens().stream().filter(w -> w.getId() == id).findFirst();
    }

    // -------------------------------------------------------------------------
    // Mutation — session only, never touches the CSV
    // -------------------------------------------------------------------------

    public Warden addWarden(String firstName, String lastName, String email,
                            String identifierType, String identifierValue,
                            String role, String employmentStatus, String clearanceLevel,
                            String startDate, String endDate) {
        String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
        Warden w = new Warden(nextId++, firstName, lastName, email,
                identifierType, identifierValue, role, employmentStatus,
                clearanceLevel, startDate, endDate, createdAt);
        sessionWardens.add(w);
        return w;
    }
}
