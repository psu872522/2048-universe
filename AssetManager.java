import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.io.InputStream;
public class AssetManager {
    public static final long[] VALUES={2,4,8,16,32,64,128,256,512,1024,2048};
    public static final String[] FILES={"moon","mercury","mars","venus","earth","neptune","uranus","saturn","jupiter","sun","blackhole"};
    public static final String[] NAMES={"달","수성","화성","금성","지구","해왕성","천왕성","토성","목성","태양","블랙홀"};
    public static final String[] FACTS={"지구의 자연위성으로 표면에 충돌구가 많습니다.","태양에 가장 가까운 행성입니다.","산화철 때문에 붉게 보이는 암석 행성입니다.","두꺼운 이산화탄소 대기로 매우 뜨겁습니다.","액체 상태의 바다가 있는 우리의 행성입니다.","태양계의 가장 바깥쪽 행성입니다.","자전축이 크게 기울어진 얼음 거대 행성입니다.","얼음과 암석 입자로 이루어진 고리가 특징입니다.","태양계에서 가장 큰 행성이며 대적점이 있습니다.","핵융합으로 에너지를 방출하는 태양계의 별입니다.","사건의 지평선 내부에서는 빛도 탈출할 수 없습니다."};
    // 이미지 경로와 실제 이미지를 같은 번호의 배열 칸에 저장한다.
    private final String[] paths = new String[64];
    private final BufferedImage[] images = new BufferedImage[64];
    private int count = 0;

    public BufferedImage image(String path) {
        for (int i = 0; i < count; i++) {
            if (paths[i].equals(path)) return images[i];
        }
        InputStream in = getClass().getResourceAsStream("/assets/" + path);
        if (in == null) throw new IllegalStateException("Missing asset: " + path);
        try {
            BufferedImage image = ImageIO.read(in);
            if (image == null) throw new IOException(path);
            if (count < paths.length) {
                paths[count] = path;
                images[count] = image;
                count++;
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Missing asset: " + path, e);
        } finally {
            try { in.close(); } catch (IOException e) { System.err.println(e); }
        }
    }
    public BufferedImage planet(long value) {
        int i = 0;
        while (i < 10 && VALUES[i] < value) i++;
        return image("planets/" + VALUES[i] + "_" + FILES[i] + ".png");
    }
}
