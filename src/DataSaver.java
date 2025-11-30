import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class DataSaver {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        ArrayList<String> records = new ArrayList<>();

        // Ask filename first so we can read existing IDs (if file exists) and continue numbering
        String fileName = SafeInput.getNonZeroLenString(in, "Enter filename to save (without extension): ") + ".csv";
        File outFile = new File("src/" + fileName);

        int idCounter = 1;
        if (outFile.exists()) {
            // Read existing file and determine the highest ID used
            try (BufferedReader br = new BufferedReader(new FileReader(outFile))) {
                String line;
                int maxId = 0;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 3) {
                        String idStr = parts[2].trim();
                        // Remove non-digits just in case and parse
                        idStr = idStr.replaceAll("\\D", "");
                        if (!idStr.isEmpty()) {
                            try {
                                int idVal = Integer.parseInt(idStr);
                                if (idVal > maxId) {
                                    maxId = idVal;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                }
                idCounter = maxId + 1;
            } catch (IOException e) {
                System.out.println("Warning: could not read existing file to determine next ID: " + e.getMessage());
            }
        }

        boolean more;
        do {
            String firstName = SafeInput.getNonZeroLenString(in, "Enter First Name: ");
            String lastName = SafeInput.getNonZeroLenString(in, "Enter Last Name: ");
            String id = String.format("%06d", idCounter++);
            String email = SafeInput.getNonZeroLenString(in, "Enter Email: ");
            int year = SafeInput.getRangedInt(in, "Enter Year of Birth: ", 1900, 2025);

            String record = String.format("%s, %s, %s, %s, %d", firstName, lastName, id, email, year);
            records.add(record);

            more = SafeInput.getYNConfirm(in, "Add another record?");
        } while (more);

        try (FileWriter writer = new FileWriter(outFile, true)) { // append to preserve existing records
            for (String rec : records) {
                writer.write(rec + System.lineSeparator());
            }
            System.out.println("Data saved to src/" + fileName);
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
        }
    }
}
