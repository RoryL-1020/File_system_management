import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.InputStream;
import com.vsas.view.ConsoleView;

public class debug_test {
    public static void main(String[] args) {
        // Capture output
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        InputStream originalIn = System.in;
        
        System.setOut(new PrintStream(outContent));
        
        // Test input: Browse as Guest -> View Scrolls -> Exit
        String input = "3\n4\n\n5\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));
        
        ConsoleView consoleView = new ConsoleView();
        consoleView.display();
        
        String output = outContent.toString();
        System.out.println("=== ACTUAL OUTPUT ===");
        System.out.println(output);
        System.out.println("=== END OUTPUT ===");
        
        // Restore streams
        System.setOut(originalOut);
        System.setIn(originalIn);
    }
}
