import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class RunVSAS {
    public static void main(String[] args) {
        try {
            System.out.println("Starting VSAS with Java 21...");
            
            // Build command
            String[] command = {
                "java", 
                "-jar", 
                "build/libs/vsas-1.0-SNAPSHOT.jar"
            };
            
            // Create process
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO(); // This ensures input/output is properly connected
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            System.out.println("\nVSAS exited with code: " + exitCode);
            
        } catch (IOException | InterruptedException e) {
            System.err.println("Error running VSAS: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


