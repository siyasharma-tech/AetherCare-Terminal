import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Small helper around Scanner so every menu reads input the same way. */
class ConsoleInput {
    private final Scanner scanner = new Scanner(System.in);

    String ask(String label) {
        System.out.print(label + ": ");
        return scanner.nextLine().trim();
    }

    /** Like ask(), but shows * for every character typed. */
    String askPassword(String label) {
        System.out.print(label + ": ");
        System.out.flush();
        if (System.console() != null) {
            boolean windows = System.getProperty("os.name").startsWith("Windows");
            String typed = windows ? readMaskedWindows() : readMaskedUnix();
            if (typed != null) {
                return typed.trim();
            }
        }
        return scanner.nextLine().trim();       // no real terminal (e.g. some IDE consoles)
    }

    /** Windows: PowerShell reads one key at a time and prints * for each. */
    private String readMaskedWindows() {
        String script = "$p = '';"
                + "while ($true) {"
                + " $k = [Console]::ReadKey($true);"
                + " if ($k.Key -eq 'Enter') { break }"
                + " if ($k.Key -eq 'Backspace') {"
                + "  if ($p.Length -gt 0) { $p = $p.Substring(0, $p.Length - 1);"
                + "   [Console]::Error.Write([string][char]8 + ' ' + [char]8) } }"
                + " elseif ([int]$k.KeyChar -ge 32) { $p += $k.KeyChar; [Console]::Error.Write('*') }"
                + "}"
                + "[Console]::Error.WriteLine();"
                + "[Console]::Out.Write([Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($p)))";
        try {
            Process process = new ProcessBuilder("powershell", "-NoProfile", "-Command", script)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT)
                    .redirectError(ProcessBuilder.Redirect.INHERIT)
                    .start();
            byte[] output = process.getInputStream().readAllBytes();
            if (process.waitFor() != 0) {
                return null;
            }
            byte[] decoded = Base64.getDecoder().decode(new String(output, StandardCharsets.US_ASCII).trim());
            return new String(decoded, StandardCharsets.UTF_8);
        } catch (IOException error) {
            return null;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /** macOS / Linux: turn off the terminal's echo, then print * ourselves. */
    private String readMaskedUnix() {
        String saved = stty("-g");
        if (saved == null) {
            return null;
        }
        Thread restore = new Thread(() -> stty(saved));      // also restores after Ctrl+C
        Runtime.getRuntime().addShutdownHook(restore);
        try {
            if (stty("-echo", "-icanon", "min", "1") == null) {
                return null;
            }
            ByteArrayOutputStream typed = new ByteArrayOutputStream();
            while (true) {
                int b = System.in.read();
                if (b == '\n' || b == '\r') {
                    break;
                }
                if (b == -1 || b == 4) {                      // input closed / Ctrl+D
                    throw new NoSuchElementException();
                }
                if (b == 127 || b == 8) {                     // Backspace
                    String text = typed.toString(StandardCharsets.UTF_8);
                    if (!text.isEmpty()) {
                        text = text.substring(0, text.offsetByCodePoints(text.length(), -1));
                        typed.reset();
                        typed.writeBytes(text.getBytes(StandardCharsets.UTF_8));
                        System.out.print("\b \b");
                    }
                } else if (b >= 32) {
                    typed.write(b);
                    if ((b & 0xC0) != 0x80) {                 // one * per character, not per byte
                        System.out.print('*');
                    }
                }
                System.out.flush();
            }
            System.out.println();
            return typed.toString(StandardCharsets.UTF_8);
        } catch (IOException error) {
            return null;
        } finally {
            stty(saved);
            Runtime.getRuntime().removeShutdownHook(restore);
        }
    }

    /** Runs the stty command on this terminal; returns its output, or null if it failed. */
    private static String stty(String... args) {
        String[] command = new String[args.length + 1];
        command[0] = "stty";
        System.arraycopy(args, 0, command, 1, args.length);
        try {
            Process process = new ProcessBuilder(command)
                    .redirectInput(new File("/dev/tty"))
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            return process.waitFor() == 0 ? output : null;
        } catch (IOException error) {
            return null;
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    String askRequired(String label, int max) throws InvalidInputException {
        String value = ask(label);
        Validator.requireText(value, label, max);
        return value;
    }

    int askNumber(String label, int min, int max) throws InvalidInputException {
        return Validator.parseInt(ask(label), label, min, max);
    }

    void close() {
        scanner.close();
    }
}
