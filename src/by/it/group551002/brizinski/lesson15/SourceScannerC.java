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
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {

    private static final int MAX_DIST = 9;

    private static class FileData {
        String path;
        String text;
        List<String> copies = new ArrayList<>();

        FileData(String path, String text) {
            this.path = path;
            this.text = text;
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

        StringBuilder withoutHeaders = new StringBuilder(noComments.length());
        int len = noComments.length();
        int i = 0;

        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            int next = (lineEnd == -1) ? len : lineEnd + 1;

            int lineStart = i;
            while (lineStart < next && (noComments.charAt(lineStart) == ' ' || noComments.charAt(lineStart) == '\t')) {
                lineStart++;
            }

            boolean isPackage = noComments.startsWith("package ", lineStart);
            boolean isImport = noComments.startsWith("import ", lineStart);

            if (!isPackage && !isImport) {
                withoutHeaders.append(noComments, i, next);
            }

            i = next;
        }

        StringBuilder result = new StringBuilder(withoutHeaders.length());
        boolean inSpace = false;

        for (int k = 0; k < withoutHeaders.length(); k++) {
            char c = withoutHeaders.charAt(k);
            if (c < 33) {
                if (!inSpace && result.length() > 0) {
                    result.append(' ');
                    inSpace = true;
                }
            } else {
                result.append(c);
                inSpace = false;
            }
        }

        if (result.length() > 0 && result.charAt(result.length() - 1) == ' ') {
            result.setLength(result.length() - 1);
        }

        return result.toString();
    }

    private static boolean isCopy(String a, String b, int maxDist) {
        int lenA = a.length();
        int lenB = b.length();

        if (Math.abs(lenA - lenB) > maxDist) {
            return false;
        }
        if (a.equals(b)) {
            return true;
        }

        int prefix = 0;
        int minLen = Math.min(lenA, lenB);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) {
            prefix++;
        }

        int endA = lenA - 1;
        int endB = lenB - 1;
        while (endA >= prefix && endB >= prefix && a.charAt(endA) == b.charAt(endB)) {
            endA--;
            endB--;
        }

        int n = endA - prefix + 1;
        int m = endB - prefix + 1;

        if (n == 0) {
            return m <= maxDist;
        }
        if (m == 0) {
            return n <= maxDist;
        }

        int inf = maxDist + 1;
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= m; j++) {
            prev[j] = (j <= maxDist) ? j : inf;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - maxDist);
            int to = Math.min(m, i + maxDist);

            curr[0] = (i <= maxDist) ? i : inf;
            if (from > 1) {
                curr[from - 1] = inf;
            }

            int minRow = inf;
            char charA = a.charAt(prefix + i - 1);

            for (int j = from; j <= to; j++) {
                int cost = (charA == b.charAt(prefix + j - 1)) ? 0 : 1;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;

                int val = Math.min(Math.min(del, ins), sub);
                curr[j] = val;

                if (val < minRow) {
                    minRow = val;
                }
            }

            if (to < m) {
                curr[to + 1] = inf;
            }

            if (minRow > maxDist) {
                return false;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m] <= maxDist;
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

        List<FileData> files = new ArrayList<>();

        try {
            Files.walkFileTree(srcPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                        try {
                            String text = readFile(file, decoder);
                            if (!text.contains("@Test") && !text.contains("org.junit.Test")) {
                                String processed = processText(text);
                                String relativePath = srcPath.relativize(file).toString();
                                files.add(new FileData(relativePath, processed));
                            }
                        } catch (IOException ignored) {
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException ignored) {
        }

        files.sort(Comparator.comparingInt(f -> f.text.length()));

        for (int i = 0; i < files.size(); i++) {
            FileData first = files.get(i);
            for (int j = i + 1; j < files.size(); j++) {
                FileData second = files.get(j);
                if (second.text.length() - first.text.length() > MAX_DIST) {
                    break;
                }

                if (isCopy(first.text, second.text, MAX_DIST)) {
                    first.copies.add(second.path);
                    second.copies.add(first.path);
                }
            }
        }

        files.sort(Comparator.comparing(f -> f.path));

        StringBuilder out = new StringBuilder();
        for (FileData file : files) {
            if (!file.copies.isEmpty()) {
                file.copies.sort(String::compareTo);
                out.append(file.path).append('\n');
                for (String copyPath : file.copies) {
                    out.append(copyPath).append('\n');
                }
            }
        }
        System.out.print(out);
    }
}