import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** 점수, 설정, 게임판을 key=value 텍스트로 보관한다. */
public class SaveManager {
    private final File path = new File(new File(System.getProperty("user.home"), ".2048-universe"), "save.properties");
    public final Challenge challenge = new Challenge();
    public final long[] modeBest = new long[4];
    public long best = 0, discovered = 0;
    public int games = 0;
    public boolean numbers = true, active = false;

    /** 이전 버전의 저장 파일도 읽을 수 있도록 같은 키 이름을 유지한다. */
    public void load(C2048 game) throws IOException {
        if (!path.exists()) return;
        String boardText = "";
        long score = 0;
        int mode = 0;
        int remaining = -1;
        BufferedReader reader = new BufferedReader(new FileReader(path));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                int split = line.indexOf('=');
                if (split < 0 || line.startsWith("#") || line.startsWith("!")) continue;
                String key = line.substring(0, split).trim();
                String text = line.substring(split + 1).trim();
                switch (key) {
                    case "best": best = Long.parseLong(text); break;
                    case "max": discovered = Long.parseLong(text); break;
                    case "games": games = Integer.parseInt(text); break;
                    case "numbers": numbers = Boolean.parseBoolean(text); break;
                    case "active": active = Boolean.parseBoolean(text); break;
                    case "mode": mode = Integer.parseInt(text); break;
                    case "remaining": remaining = Integer.parseInt(text); break;
                    case "score": score = Long.parseLong(text); break;
                    case "board": boardText = text; break;
                    case "best.1": modeBest[1] = Long.parseLong(text); break;
                    case "best.2": modeBest[2] = Long.parseLong(text); break;
                    case "best.3": modeBest[3] = Long.parseLong(text); break;
                    default: break; // 이전 버전의 불필요한 설정은 읽지 않는다.
                }
            }
            modeBest[0] = best;
            challenge.restore(mode, remaining);
            if (active) {
                String[] parts = boardText.split(",");
                if (parts.length != 16) throw new IllegalArgumentException();
                long[][] board = new long[4][4];
                for (int i = 0; i < 16; i++) board[i / 4][i % 4] = Long.parseLong(parts[i]);
                game.restore(board, score);
            }
        } catch (RuntimeException e) {
            active = false;
            throw new IOException("Invalid saved game", e);
        } finally {
            reader.close();
        }
    }

    private void writeLine(BufferedWriter writer, String key, Object value) throws IOException {
        writer.write(key + "=" + value);
        writer.newLine();
    }

    public void save(C2048 game) throws IOException {
        File folder = path.getParentFile();
        if (!folder.exists() && !folder.mkdirs()) throw new IOException("Cannot create save folder");
        File temp = File.createTempFile("save-", ".tmp", folder);
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(temp));
            try {
                writeLine(writer, "mode", challenge.mode());
                writeLine(writer, "remaining", challenge.remaining());
                for (int i = 1; i < 4; i++) writeLine(writer, "best." + i, modeBest[i]);
                writeLine(writer, "best", best);
                writeLine(writer, "max", discovered);
                writeLine(writer, "games", games);
                writeLine(writer, "numbers", numbers);
                writeLine(writer, "active", active);
                writeLine(writer, "score", game.getScore());
                StringBuilder board = new StringBuilder();
                for (int r = 0; r < 4; r++) {
                    for (int c = 0; c < 4; c++) {
                        if (board.length() > 0) board.append(',');
                        board.append(game.get(r, c));
                    }
                }
                writeLine(writer, "board", board);
            } finally {
                writer.close();
            }
            // 기존 저장 파일은 새 파일 작성에 성공한 다음에만 교체한다.
            // 이 한 줄은 파일 교체 안전성을 위해 기존 NIO API를 유지한다.
            Files.move(temp.toPath(), path.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            if (temp.exists()) temp.delete();
        }
    }
}
