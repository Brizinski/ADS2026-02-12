package by.it.group551002.brizinski.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class SourceScannerB {

    private static class FileData {
        int size;
        String path;

        FileData(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    private static String readFile(Path path, CharsetDecoder decoder) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);

            if (c == '"') {
                sb.append(c);
                i++;
                while (i < len) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    if (sc == '\\' && i + 1 < len) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                    } else {
                        i++;
                        if (sc == '"') {
                            break;
                        }
                    }
                }
            } else if (c == '\'') {
                sb.append(c);
                i++;
                while (i < len) {
                    char cc = text.charAt(i);
                    sb.append(cc);
                    if (cc == '\\' && i + 1 < len) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                    } else {
                        i++;
                        if (cc == '\'') {
                            break;
                        }
                    }
                }
            } else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < len && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < len && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i = (i + 1 < len) ? i + 2 : len;
            } else {
                sb.append(c);
                i++;
            }
        }

        return sb.toString();
    }

    private static String processText(String text) {
        String noComments = removeComments(text);

        StringBuilder sb = new StringBuilder(noComments.length());
        int len = noComments.length();
        int i = 0;

        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            int next = (lineEnd == -1) ? len : lineEnd + 1;

            int lineStart = i;
            while (lineStart < next && noComments.charAt(lineStart) < 33) {
                lineStart++;
            }

            if (lineStart < next) {
                boolean isPackage = noComments.startsWith("package ", lineStart);
                boolean isImport = noComments.startsWith("import ", lineStart);

                if (!isPackage && !isImport) {
                    sb.append(noComments, i, next);
                }
            }

            i = next;
        }

        int start = 0;
        int end = sb.length();

        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath)) {
            return;
        }

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

        List<FileData> results = new ArrayList<>();

        try {
            Files.walkFileTree(srcPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                        try {
                            String text = readFile(file, decoder);
                            if (!text.contains("@Test") && !text.contains("org.junit.Test")) {
                                String processed = processText(text);
                                int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                                String relativePath = srcPath.relativize(file).toString();
                                results.add(new FileData(byteSize, relativePath));
                            }
                        } catch (IOException ignored) {
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) {
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            return (cmp != 0) ? cmp : a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (FileData data : results) {
            out.append(data.size).append(' ').append(data.path).append('\n');
        }
        System.out.print(out);
    }
}