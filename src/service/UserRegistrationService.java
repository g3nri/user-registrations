package service;

import java.io.*;
import java.util.*;

import model.User;
import exception.FileReadException;

public class UserRegistrationService {

    public static class RegistrationResult {
        private final List<User> validUsers;
        private final List<String> errors;

        public RegistrationResult(List<User> validUsers, List<String> errors) {
            this.validUsers = validUsers;
            this.errors = errors;
        }

        public List<User> getValidUsers() {
            return validUsers;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
     //Reads users from file.
    public RegistrationResult registerFromFile(String fileName) throws FileReadException {
        // List for successfully validated users.
        List<User> validUsers = new ArrayList<User>();
        // List for error messages.
        List<String> errors = new ArrayList<String>();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                // If line is empty.
                if (line.trim().isEmpty()) {
                    errors.add("Line " + lineNumber + ": empty line");
                    continue;
                }

                // Collect all errors.
                List<String> lineErrors = new ArrayList<String>();

                User user = validateLineAndCreateUser(line, lineErrors);

                // Line has errors
                if (user != null) {
                    validUsers.add(user);
                } else {
                    //Save all error messages
                    for (String msg : lineErrors) {
                        errors.add("Line " + lineNumber + ": " + msg);
                    }
                }
            }

        } catch (IOException e) {
            throw new FileReadException("I/O error while reading file: " + fileName, e);
        }

        // Return both valid users and errors
        return new RegistrationResult(validUsers, errors);
    }

    private User validateLineAndCreateUser(String line, List<String> lineErrors) {
        String[] parts = line.split(",", -1);

        // Format check
        if (parts.length != 3) {
            lineErrors.add("Invalid format! Expected: id,email,age");
            return null; // cannot continue validation safely
        }

        String idStr = parts[0].trim();
        String email = parts[1].trim();
        String ageStr = parts[2].trim();

        // Parse numbers, but do not stop on first error
        Integer id = parseIntOrNull(idStr, "id", lineErrors);
        Integer age = parseIntOrNull(ageStr, "age", lineErrors);

        // Email validations
        if (email.isEmpty()) {
            lineErrors.add("Email is empty");
        } else if (!email.contains("@")) {
            lineErrors.add("Email must contain '@': " + email);
        }

        // Age rule only if age was parsed successfully
        if (age != null && age < 18) {
            lineErrors.add("Age must be >= 18: " + age);
        }

        // If there are any errors -> do not create user -> user = null
        if (!lineErrors.isEmpty()) {
            return null;
        }


        return new User(id, email, age);
    }


    private Integer parseIntOrNull(String value, String fieldName, List<String> lineErrors) {
        if (value.isEmpty()) {
            lineErrors.add("Field '" + fieldName + "' is empty");
            return null;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            lineErrors.add("Field '" + fieldName + "' is not a number: " + value);
            return null;
        }
    }
}
