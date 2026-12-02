import javax.swing.SwingUtilities;

/** 프로그램의 시작점. Swing 화면은 전용 이벤트 스레드에서 생성한다. */
public class C2048Player {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                GameFrame frame = new GameFrame();
                frame.setVisible(true);
            }
        });
    }
}
