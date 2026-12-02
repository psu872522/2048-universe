import java.util.Random;

/** 교수님 C2048 예제의 구조를 확장한 게임 모델. 0은 빈칸이다. */
public class C2048 {
    public static final int SIZE = 4;
    // 무한 모드를 위해 int보다 큰 값을 저장하는 long을 사용한다.
    private final long[][] value = new long[SIZE][SIZE];
    private final boolean[][] merged = new boolean[SIZE][SIZE];
    private final Random random;
    private long score;
    private int combo;

    public C2048() {
        this(new Random());
    }

    // 테스트에서는 같은 난수를 재현할 수 있도록 생성자를 하나 더 둔다.
    C2048(Random random) {
        this.random = random;
        init();
    }

    /** 모든 칸을 비우고 서로 다른 빈칸에 타일 두 개를 생성한다. */
    public void init() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                value[r][c] = 0;
            }
        }
        score = 0;
        combo = 0;
        clearMerged();
        update();
        update();
    }

    private void clearMerged() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                merged[r][c] = false;
            }
        }
    }

    /** 빈칸 번호를 배열에 모은 뒤 한 칸을 무작위로 선택한다. */
    public void update() {
        int[] free = new int[SIZE * SIZE];
        int count = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (value[r][c] == 0) {
                    free[count] = r * SIZE + c;
                    count++;
                }
            }
        }
        if (count > 0) {
            int position = free[random.nextInt(count)];
            int number = 2;
            if (random.nextDouble() >= 0.9) {
                number = 4;
            }
            value[position / SIZE][position % SIZE] = number;
        }
    }

    public boolean left() { return move(0); }
    public boolean right() { return move(1); }
    public boolean up() { return move(2); }
    public boolean down() { return move(3); }

    /** 이동 방향의 끝 칸부터 한 줄씩 읽고, 합친 결과를 다시 저장한다. */
    private boolean move(int direction) {
        boolean changed = false;
        combo = 0;
        clearMerged();
        for (int line = 0; line < SIZE; line++) {
            long[] old = new long[SIZE];
            long[] compact = new long[SIZE];
            long[] result = new long[SIZE];
            int count = 0;
            int output = 0;
            // 1. 빈칸을 제외한 숫자들을 차례로 모은다.
            for (int i = 0; i < SIZE; i++) {
                old[i] = value[row(direction, line, i)][col(direction, line, i)];
                if (old[i] != 0) {
                    compact[count] = old[i];
                    count++;
                }
            }
            // 2. 같은 숫자 두 개를 합친다. 합친 다음 칸은 건너뛴다.
            for (int i = 0; i < count; i++) {
                long number = compact[i];
                if (i + 1 < count && number == compact[i + 1] && number <= Long.MAX_VALUE / 2) {
                    number *= 2;
                    i++;
                    score += number;
                    combo++;
                    merged[row(direction, line, output)][col(direction, line, output)] = true;
                }
                result[output] = number;
                output++;
            }
            // 3. 결과를 원래 게임판에 기록하고 변경 여부를 확인한다.
            for (int i = 0; i < SIZE; i++) {
                if (old[i] != result[i]) {
                    changed = true;
                }
                value[row(direction, line, i)][col(direction, line, i)] = result[i];
            }
        }
        // 유효한 이동에만 새로운 타일을 생성한다.
        if (changed) {
            update();
        }
        return changed;
    }

    // 왼쪽/오른쪽은 행 고정, 위/아래는 열 고정.
    private int row(int direction, int line, int index) {
        if (direction == 0 || direction == 1) return line;
        if (direction == 2) return index;
        return SIZE - 1 - index;
    }
    private int col(int direction, int line, int index) {
        if (direction == 0) return index;
        if (direction == 1) return SIZE - 1 - index;
        return line;
    }

    /** 빈칸 또는 같은 인접 숫자가 있으면 아직 게임을 계속할 수 있다. */
    public boolean isGameOver() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                long number = value[r][c];
                if (number == 0) return false;
                if (r + 1 < SIZE && number == value[r + 1][c]) return false;
                if (c + 1 < SIZE && number == value[r][c + 1]) return false;
            }
        }
        return true;
    }
    public long get(int r, int c) { return value[r][c]; }
    public long getScore() { return score; }
    public int getCombo() { return combo; }
    public boolean wasMerged(int r, int c) { return merged[r][c]; }
    public long max() {
        long largest = 0;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (value[r][c] > largest) largest = value[r][c];
            }
        }
        return largest;
    }
    // 저장용 복사본: 원본 배열이 외부에서 바뀌지 않게 한다.
    public long[][] snapshot() {
        long[][] copy = new long[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) copy[r][c] = value[r][c];
        }
        return copy;
    }
    private boolean validTile(long number) {
        if (number == 0) return true;
        if (number < 2) return false;
        while (number > 2) {
            if (number % 2 != 0) return false;
            number /= 2;
        }
        return true;
    }
    public void restore(long[][] board, long score) {
        if (board.length != SIZE || score < 0) throw new IllegalArgumentException();
        for (int r = 0; r < SIZE; r++) {
            if (board[r].length != SIZE) throw new IllegalArgumentException();
            for (int c = 0; c < SIZE; c++) {
                if (!validTile(board[r][c])) throw new IllegalArgumentException();
            }
        }
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) value[r][c] = board[r][c];
        }
        this.score = score;
        combo = 0;
        clearMerged();
    }
    /** 교수님 예제와 같은 콘솔 출력: 알고리즘 확인용. */
    public void display() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) System.out.printf("%6d", value[r][c]);
            System.out.println();
        }
    }
}
