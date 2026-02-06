import model.User;
import service.UserRegistrationService;
import exception.FileReadException;

public class UserRegistrationApp {

    public static void main(String[] args) {
        // File name to read users from (working directory)
        String fileName = "users.txt";

        // Create service that contains logic.
        UserRegistrationService service = new UserRegistrationService();

        try {
            // Start registration process.
            UserRegistrationService.RegistrationResult result =
                    service.registerFromFile(fileName);

            // Print valid users.
            System.out.println("VALID USERS:");
            for (User u : result.getValidUsers()) {
                System.out.println(u);
            }

            System.out.println();
            System.out.println("ERRORS:");
            if (result.getErrors().isEmpty()) {
                System.out.println("(none)");
            } else {
                for (String error : result.getErrors()) {
                    System.out.println(error);
                }
            }

        } catch (FileReadException e) {
            System.out.println("Cannot read file: " + e.getMessage());
        }
    }
}
