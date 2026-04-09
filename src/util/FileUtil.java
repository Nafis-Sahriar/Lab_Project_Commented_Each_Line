package util; // Places this helper class in the util package.

import java.io.IOException; // Imports IOException so file operation failures can be caught.
import java.nio.charset.StandardCharsets; // Imports UTF-8 support for reading and writing text safely.
import java.nio.file.Files; // Imports the Files utility class for file operations.
import java.nio.file.Path; // Imports Path so file locations can be passed around cleanly.
import java.util.List; // Imports List so methods can work with multiple lines of text.

public final class FileUtil { // Declares a utility class for common file operations.
    private FileUtil() { // Creates a private constructor to stop anyone from making FileUtil objects.
    } // Ends the private constructor.

    public static void ensureFileExists(Path path) { // Declares a helper method that guarantees a file is present.
        try { // Starts a try block to handle checked file exceptions.
            if (path.getParent() != null) { // Checks whether the file has a parent directory.
                Files.createDirectories(path.getParent()); // Creates the parent folders if they do not already exist.
            } // Ends the parent-directory check.
            if (!Files.exists(path)) { // Checks whether the target file is missing.
                Files.createFile(path); // Creates the file when it does not yet exist.
            } // Ends the file-existence check.
        } catch (IOException exception) { // Catches file-related problems thrown by Java.
            throw new RuntimeException("Failed to ensure file exists: " + path, exception); // Wraps the checked exception in a runtime exception with context.
        } // Ends the catch block.
    } // Ends the ensureFileExists method.

    public static List<String> readAllLines(Path path) { // Declares a helper method that reads every line from a file.
        try { // Starts a try block to handle checked file exceptions.
            ensureFileExists(path); // Makes sure the file exists before reading from it.
            return Files.readAllLines(path, StandardCharsets.UTF_8); // Reads all lines using UTF-8 and returns them as a list.
        } catch (IOException exception) { // Catches file-related problems thrown by Java.
            throw new RuntimeException("Failed to read file: " + path, exception); // Wraps the checked exception in a runtime exception with context.
        } // Ends the catch block.
    } // Ends the readAllLines method.

    public static void writeAllLines(Path path, List<String> lines) { // Declares a helper method that overwrites a file with a list of lines.
        try { // Starts a try block to handle checked file exceptions.
            ensureFileExists(path); // Makes sure the file exists before writing to it.
            Files.write(path, lines, StandardCharsets.UTF_8); // Writes all provided lines to the file using UTF-8.
        } catch (IOException exception) { // Catches file-related problems thrown by Java.
            throw new RuntimeException("Failed to write file: " + path, exception); // Wraps the checked exception in a runtime exception with context.
        } // Ends the catch block.
    } // Ends the writeAllLines method.

    public static void appendLine(Path path, String line) { // Declares a helper method that adds one line to the end of a file.
        try { // Starts a try block to handle checked file exceptions.
            ensureFileExists(path); // Makes sure the file exists before appending to it.
            Files.writeString( // Calls Java's writeString method to append text.
                path, // Passes the file path to write into.
                line + System.lineSeparator(), // Adds the new text plus a line break.
                StandardCharsets.UTF_8, // Uses UTF-8 encoding while writing.
                java.nio.file.StandardOpenOption.APPEND // Tells Java to append instead of overwrite.
            ); // Ends the writeString call.
        } catch (IOException exception) { // Catches file-related problems thrown by Java.
            throw new RuntimeException("Failed to append to file: " + path, exception); // Wraps the checked exception in a runtime exception with context.
        } // Ends the catch block.
    } // Ends the appendLine method.
} // Ends the FileUtil class.
